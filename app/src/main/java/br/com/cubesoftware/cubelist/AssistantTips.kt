package br.com.cubesoftware.cubelist

fun Preferences.showAssistantIntro() = on("ListAssistant") && !assistantSeen
fun Preferences.afterAssistantIntro(disable:Boolean) =
    copy(assistantSeen=true, off=if(disable)off+"ListAssistant" else off)
fun Preferences.showAssistant(shopping:Boolean) = on("ListAssistant") && !shopping
fun Preferences.assistantAudible(shopping:Boolean) =
    showAssistant(shopping) && on("Sons") && assistantVolume>0

/** Uma fala dura uma passada pelo atlas, sem áudio em loop. */
const val ASSISTANT_FRAMES=20
const val ASSISTANT_FRAME_MS=110L
const val ASSISTANT_DURATION=ASSISTANT_FRAME_MS*ASSISTANT_FRAMES

data class AssistantTip(val title:String,val text:String)

fun assistantTips(data:StateData,temperature:Int?,rain:Boolean,screen:String="Lista"):List<AssistantTip>{
    val p=data.preferences
    val list=data.current
    val pending=list.items.filterNot{it.checked}
    val tips=mutableListOf<AssistantTip>()
    fun add(title:String,text:String){tips.add(AssistantTip(title,text))}
    val guide=when(screen){
        "Voz" -> "Diga “dois litros de leite e um pacote de arroz”. Você pode revisar antes de salvar."
        "Scanner" -> "Se o código não for reconhecido, toque em Digitar código e informe o nome do produto."
        "Despensa" -> "Defina um estoque mínimo para lembrar de repor o que está acabando."
        "Receitas" -> "Revise as quantidades antes de adicionar os ingredientes à lista."
        "Listas" -> "Você pode separar as compras do mês das compras da semana."
        "Mural","Post-it" -> "Anote a marca ou o sabor que você prefere no post-it do produto."
        "Ajustes" -> "Quer me deixar menor ou mudar minha voz? Procure ListAssistant nos ajustes."
        "Ajuda" -> "Busque uma função pelo nome ou toque no ⓘ ao lado dela."
        "Histórico" -> "Reaproveite uma compra anterior e revise o que ainda precisa."
        "Importar" -> "Cole a lista de uma mensagem. Separe os produtos com vírgulas ou quebras de linha."
        "Revisar" -> "Toque em um item para corrigir a quantidade antes de confirmar."
        "Item" -> "Preencha o preço por unidade para calcular o total da compra."
        "Estoque" -> "Informe a validade para acompanhar o que vence primeiro."
        "Buscar" -> "Você também pode buscar por marca ou pela observação de um post-it."
        "Código" -> "Confira o nome da embalagem antes de salvar o produto."
        "Concluir" -> "Os produtos não marcados continuam na sua lista."
        "Renomear","Lista nova" -> "Defina um orçamento para acompanhar quanto ainda pode gastar."
        "Barra" -> "Você pode colocar seus atalhos mais usados na barra inferior."
        else -> null
    }
    if(guide!=null)add("Dica rápida",guide)
    if(p.on("CubeSmart") && (temperature!=null || rain || pending.any(::cold))){
        val hint=suggestion(temperature,rain,pending)
        val weather=when{
            hint.isEmpty() -> "Agora faz $temperature °C. Confira o clima antes de sair."
            temperature!=null && !hint.contains("°C") -> "$temperature °C agora. $hint"
            else -> hint
        }
        add(if(temperature!=null || rain)"Clima" else "Compras",weather)
    }
    if(list.items.isEmpty())add("Dica rápida","Toque em “Adicionar à lista” para começar!")
    else if(pending.isEmpty() && p.on("Checklist"))add("Compras","Tudo marcado! Use Finalizar compra para guardar o que você comprou.")
    if(p.on("Preços") && list.budget>0){
        val total=list.items.sumOf{it.price*it.qty}
        if(total>list.budget) add("Orçamento","Sua lista passou do limite em ${money(total-list.budget)}. Revise os itens antes de sair.")
        else if(list.items.any{it.price<=0})add("Orçamento","Há produtos sem preço. Preencha os valores para comparar com seu orçamento.")
        else add("Orçamento","Restam ${money(list.budget-total)} do orçamento que você definiu.")
    }
    if(p.on("Despensa")){
        val stock=data.pantry.firstOrNull{s->s.item.qty>0 && (s.daysLeft()?:0)>=0 && pending.any{it.same(s.item)}}
        if(stock!=null) add("Economia","Você já tem ${amount(stock.item.qty,stock.item.unit)} de ${stock.item.name.take(26)} na despensa. Confira se precisa de mais.")
    }
    val products = pending.map{key(it.name).split(Regex("[^a-z0-9]+")).firstOrNull().orEmpty()}.toSet()
    val inStock=if(p.on("Despensa")) data.pantry.filter{it.item.qty>0 && (it.daysLeft()?:0)>=0}
        .map{key(it.item.name).substringBefore(" ")}.toSet() else emptySet()
    val present=products+inStock
    fun suggest(names:Set<String>,missing:Set<String>,tip:String){
        if(products.any{it in names} && present.none{it in missing})add("Combina com a lista",tip)
    }
    suggest(setOf("macarrao","espaguete","talharim","nhoque"),setOf("molho","tomate","extrato"),
        "Vai fazer macarrão? Confira se já tem molho de tomate em casa.")
    suggest(setOf("cafe"),setOf("filtro","coador"),"Se você coa o café, confira se ainda tem filtro.")
    suggest(setOf("detergente","detergentes"),setOf("esponja","esponjas","bucha"),"Vai lavar louça? Confira se a esponja ainda está boa.")
    suggest(setOf("pao","paes"),setOf("queijo","manteiga","requeijao"),"Para o pão, veja se já tem manteiga ou requeijão.")
    suggest(setOf("arroz"),setOf("feijao","feijoes"),"Vai fazer arroz com feijão? Confira o feijão na despensa.")
    suggest(setOf("escova"),setOf("creme","pasta"),"Confira se ainda tem creme dental.")
    suggest(setOf("frango","carne","peixe"),setOf("alho","cebola","tempero"),"Confira o alho e a cebola para temperar o prato.")
    if("banana" in products)add("Hortifruti","Escolha bananas em pontos de maturação diferentes para a semana.")
    if(pending.any{it.cat=="Hortifruti"})add("Economia","Compare o preço por quilo das frutas da estação.")
    if(pending.any{it.cat=="Limpeza"})add("Economia","Compare o preço por litro e o rendimento na embalagem.")
    if(pending.any{it.cat=="Congelados"})add("Compras","Veja se há espaço no freezer antes de comprar congelados.")
    add("Economia","Compare o preço por quilo ou litro. A embalagem maior nem sempre sai mais barata.")
    add("Economia","Confira o que sobrou da última compra antes de decidir as quantidades.")
    return tips.distinct()
}
