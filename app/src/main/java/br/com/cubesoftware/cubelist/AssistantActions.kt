package br.com.cubesoftware.cubelist

enum class TipAction { ADD, EDIT, STOCK, FINISH, COLD, NEW_ITEM, PANTRY, BUDGET  }
data class AssistantAction(val type:TipAction,val label:String,val target:String="")
data class AssistantCue(val tip:AssistantTip,val action:AssistantAction?=null,val page:String="Lista")

private fun itemTitle(item:Item)=item.name.take(28)
private fun productWord(item:Item)=key(item.name).substringBefore(" ")
private val pairs=listOf(
    Triple(setOf("cafe"),setOf("filtro","coador"),"Filtro de café"),
    Triple(setOf("macarrao","espaguete","talharim","nhoque"),setOf("molho","tomate","extrato"),"Molho de tomate"),
    Triple(setOf("detergente","detergentes"),setOf("esponja","esponjas","bucha"),"Esponja"),
    Triple(setOf("arroz"),setOf("feijao","feijoes"),"Feijão"),
    Triple(setOf("pao","paes"),setOf("manteiga","requeijao","queijo"),"Manteiga"),
    Triple(setOf("escova"),setOf("creme","pasta"),"Creme dental"),
    Triple(setOf("shampoo","xampu"),setOf("condicionador"),"Condicionador"),
    Triple(setOf("sabonete","sabonetes"),setOf("desodorante"),"Desodorante")
)

fun complement(state:StateData,added:List<Item>):String? {
    val present=state.current.items.map(::productWord).toMutableSet()
    if(state.preferences.on("Despensa"))state.pantry.filter{it.item.qty>0 && (it.daysLeft()?:0)>=0}
        .forEach{present+=productWord(it.item)}
    return pairs.firstOrNull{(names,related,_)->
        added.any{!it.checked && productWord(it) in names} && present.none{it in related}
    }?.third
}

/** Reage somente às mudanças efetivamente salvas. Não altera itens nem dispara em compras. */
fun assistantReaction(before:StateData,after:StateData,shopping:Boolean):AssistantCue? {
    val p=after.preferences
    if(!p.showAssistant(shopping) || !p.on("Dicas automáticas"))return null
    val old=before.current
    val list=after.current
    if(old==list || old.id!=list.id)return null
    val pending=list.items.filterNot{it.checked}
    val prior=old.items.associateBy{it.id}
    val added=pending.filter{it.id !in prior}
    val changed=pending.filter{prior[it.id]?.let{oldItem->!it.same(oldItem) || it.qty!=oldItem.qty}==true}
    val affected=added+changed
    fun cue(title:String,text:String,type:TipAction,label:String,target:String="")=
        AssistantCue(AssistantTip(title,text),AssistantAction(type,label,target))
    val checked=list.items.count{it.checked}
    val previous=old.items.count{it.checked}
    if(checked>previous && p.on("Checklist")){
        if(pending.isEmpty())return cue("Tudo marcado!","Você marcou os $checked itens. Quer finalizar a compra?",TipAction.FINISH,"Finalizar")
        if(pending.size==1)return cue("Falta só um","Ainda falta ${itemTitle(pending.first())}.",TipAction.EDIT,"Ver item",pending.first().id)
        if(checked>=list.items.size/2.0 && previous<list.items.size/2.0)
            return AssistantCue(AssistantTip("Progresso","Você já marcou $checked de ${list.items.size}. Faltam ${pending.size}!"))
    }
    if(p.on("Preços") && list.budget>0){
        val total=list.items.sumOf{it.qty*it.price}
        if(total>list.budget && (old.items.sumOf{it.qty*it.price}<=old.budget || old.budget!=list.budget))
            return cue("Orçamento","A lista passou ${money(total-list.budget)} do limite.",TipAction.BUDGET,"Ver orçamento")
    }
    if(affected.isEmpty())return null
    val repeated=affected.firstOrNull{item->pending.any{it.id!=item.id && it.same(item)}}
    if(repeated!=null)return cue("Possível repetição","Já tem ${itemTitle(repeated)} na lista. Quer conferir?",TipAction.EDIT,"Conferir",repeated.id)
    if(p.on("Despensa")){
        val stock=after.pantry.firstOrNull{s->s.item.qty>0 && (s.daysLeft()?:0)>=0 && affected.any{it.same(s.item) && compatible(it.unit,s.item.unit)}}
        if(stock!=null)return cue("Na despensa","Você tem ${amount(stock.item.qty,stock.item.unit)} de ${itemTitle(stock.item)} em casa.",TipAction.STOCK,"Ver estoque",stock.id)
    }
    if(p.on("CubeSmart") && affected.any(::cold) && pending.any{!cold(it)}){
        val firstCold=list.items.indexOfFirst(::cold)
        if(list.items.drop(firstCold).any{!cold(it)})return cue("Frios e congelados","Quer deixar os produtos refrigerados para o fim?",TipAction.COLD,"Organizar")
    }
    val item=complement(after,affected)
    if(item!=null)return cue("Combina com a lista","Já tem ${item.lowercase()} em casa?",TipAction.ADD,"Revisar",item)
    if(added.isNotEmpty()){
        if(p.on("Preços") && list.budget>0 && added.any{it.price==0.0})
            return cue("Orçamento","Preencha o preço para acompanhar seu limite.",TipAction.EDIT,"Informar preço",added.first{it.price==0.0}.id)
        val tip=assistantTips(after,null,false).firstOrNull{it.title=="Economia" || it.title=="Hortifruti"}
        if(tip!=null)return AssistantCue(tip)
    }
    return null
}

fun assistantAction(tip:AssistantTip,state:StateData,where:String):AssistantAction?{
    val p=state.preferences
    val list=state.current
    if(where=="Lista"){
        if(list.items.isEmpty())return AssistantAction(TipAction.NEW_ITEM,"Adicionar")
        if(tip.title=="Orçamento")return AssistantAction(TipAction.BUDGET,"Ver orçamento")
        if(tip.title=="Combina com a lista")complement(state,list.items)?.let{
            if(tip.text.contains(it.lowercase(),ignoreCase=true))return AssistantAction(TipAction.ADD,"Revisar",it)
        }
        if(tip.title=="Compras" && p.on("Checklist") && list.items.all{it.checked})
            return AssistantAction(TipAction.FINISH,"Finalizar")
        if(tip.title in listOf("Compras","Clima") && list.items.any{!it.checked && cold(it)})
            return AssistantAction(TipAction.COLD,"Organizar")
        if(tip.title=="Economia" && p.on("Despensa"))return AssistantAction(TipAction.PANTRY,"Despensa")
    }
    return null
}

fun pantryCue(state:StateData):AssistantCue? {
    if(!state.preferences.on("Despensa"))return null
    val alert=state.pantry.firstOrNull{it.warning()!=null} ?: state.pantry.firstOrNull{it.low} ?:return null
    val status=alert.warning() ?: "Estoque baixo"
    return AssistantCue(AssistantTip("Despensa","${itemTitle(alert.item)}: ${status.lowercase()}."),AssistantAction(TipAction.STOCK,"Ver estoque",alert.id),"Despensa")
}
