package br.com.cubesoftware.cubelist

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.activity.compose.BackHandler
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.text.style.TextDecoration

@Composable fun App.ListPage(){
    val items=list.items
    val checked=items.count{it.checked}
    val language=LocalLanguage.current
    val current=items.filter{item->(filter=="Todos"||!item.checked) &&
        (query.isBlank() || key(item.name+" "+item.cat+" "+item.sub+" "+language.text(item.cat)+" "+language.text(item.sub)+" "+item.notes.joinToString{it.text}).contains(key(query)))}
    val collapse=remember(list.id){mutableStateMapOf<String,Boolean>()}
    val progress by animateFloatAsState(if(items.isEmpty())0f else checked.toFloat()/items.size,
        animationSpec=if(p.on("Animações"))tween(340) else snap(),label="Compras")
    val showCheck=p.showChecklist(shopping)
    val total=items.sumOf{it.price*it.qty}
    val showBudget=p.on("Preços")&&(total>0 || list.budget>0)
    BoxWithConstraints(Modifier.fillMaxSize()){
    val compact=maxHeight<420.dp
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth().padding(start=12.dp,end=10.dp,top=if(compact)0.dp else 6.dp),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically){
            if(shopping){
                Action(Icons.AutoMirrored.Outlined.ArrowBack,"Sair do modo supermercado"){setShoppingMode(false)}
                UiText("Supermercado",Modifier.weight(1f),fontSize=16.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
            }
            else Action(Icons.Outlined.Menu,"Minhas listas"){open("Listas")}
            if(!shopping)Spacer(Modifier.weight(1f))
            InfoButton(if(shopping)"Modo supermercado" else "Lista")
            Action(Icons.Outlined.Search,"Buscar"){panel="Buscar"}
            if(items.isNotEmpty() && !shopping)Action(Icons.Outlined.Delete,"Limpar lista"){panel="Limpar lista"}
            Action(Icons.Outlined.MoreHoriz,"Opções da lista"){panel="Menu"}
        }
        Column(Modifier.padding(horizontal=22.dp)){
            if(!compact)Text(language.listName(list),fontSize=if(shopping)25.sp else 32.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-1.3).sp,lineHeight=if(shopping)31.sp else 38.sp,maxLines=if(shopping)1 else 2,overflow=TextOverflow.Ellipsis)
            if(!compact)Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                Label(if(showCheck)"$checked de ${items.size} comprados" else "${items.size} itens",Modifier.weight(1f))
                if(showBudget)Label(money(total)+(if(list.budget>0)" / ${money(list.budget)}" else ""),color=if(list.budget in 0.01..<total)MaterialTheme.colorScheme.error else accent)
            }
            if(!compact && showCheck && items.isNotEmpty()){
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(soft)){
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent))
                }
            }
            if(query.isNotEmpty())Row(verticalAlignment=Alignment.CenterVertically){
                UiText("Busca: $query",Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis);Action(Icons.Outlined.Close,"Limpar busca"){query=""}
            }
            if(!shopping){
                Row(Modifier.padding(top=if(compact)0.dp else 12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    Row(Modifier.weight(1f).heightIn(min=50.dp).clip(narrow).background(soft).clickable{sound("click");importText("")}.padding(horizontal=14.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                        Icon(Icons.Outlined.Add,null,tint=muted,modifier=Modifier.size(20.dp))
                        UiText("  Adicionar à lista",fontSize=15.sp,color=ink)
                    }
                    if(p.on("Voz") && (!p.on("Barra inferior") || "Voz" !in p.bar))Action(Icons.Outlined.Mic,"Ditar lista"){open("Voz")}
                    if(compact)Action(Icons.Outlined.ShoppingCart,"Modo supermercado",accent){setShoppingMode(true)}
                }
                if(!compact)SoundTextButton({setShoppingMode(true)},modifier=Modifier.padding(top=4.dp),contentPadding=PaddingValues(horizontal=5.dp,vertical=6.dp)){
                    Icon(Icons.Outlined.ShoppingCart,null,Modifier.size(20.dp))
                    Spacer(Modifier.width(9.dp))
                    UiText("Modo supermercado",fontSize=15.sp)
                }
            }else Row(Modifier.fillMaxWidth().padding(top=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                Box(Modifier.weight(1f)){Choose(filter,listOf("Todos","Pendentes")){filter=it}}
                SoundTextButton({setShoppingMode(false)}){UiText("Sair")}
            }
        }
        if(items.isEmpty()){
            Column(Modifier.weight(1f).fillMaxWidth().padding(30.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                Icon(Icons.Outlined.ShoppingBasket,null,Modifier.size(41.dp),tint=muted.copy(alpha=.7f))
                Spacer(Modifier.height(14.dp))
                UiText("Sua lista está vazia.",fontWeight=FontWeight.Medium,fontSize=18.sp)
                if(shopping)SoundTextButton({importText("")}){UiText("Adicionar produtos")}
            }
        }else{
            LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(horizontal=22.dp,vertical=10.dp)){
                if(current.isEmpty())item{Label(if(query.isBlank())"Nada pendente." else "Nenhum item encontrado.")}
                val groups=current.groupBy{if(!p.on("Categorias"))"" else it.cat}
                for((group,entries) in groups){
                    if(group.isNotEmpty())item("group$group"){
                        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).clickable(enabled=!shopping){sound("click");collapse[group]=collapse[group]!=true}.padding(top=10.dp,bottom=6.dp),verticalAlignment=Alignment.CenterVertically){
                            UiText(group,Modifier.weight(1f),fontSize=19.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-.4).sp)
                            Label(entries.size.toString())
                            Spacer(Modifier.width(8.dp))
                            if(!shopping)Icon(if(collapse[group]==true)Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,ui("Recolher ${ui(group)}"),tint=muted)
                        }
                    }
                    if(shopping || collapse[group]!=true)for((sub,parts) in entries.groupBy{if(group.isNotEmpty() && p.on("Subcategorias"))it.sub else ""}){
                        if(sub.isNotEmpty())item("sub$group/$sub"){Label(sub,Modifier.padding(top=8.dp,bottom=4.dp))}
                        items(parts,key={it.id}){entry->
                            Column(if(p.on("Animações"))Modifier.animateItem() else Modifier){
                                ItemRow(entry)
                                Line()
                            }
                        }
                    }
                }
            }
            if(showCheck && checked>0)Box(Modifier.padding(horizontal=22.dp,vertical=5.dp)){ButtonMain("Finalizar compra · $checked"){panel="Concluir"}}
        }
    }
}
}
@Composable fun App.ItemRow(i:Item){
    val haptic=LocalHapticFeedback.current
    val showCheck=p.showChecklist(shopping)
    val done=i.checked && showCheck
    fun toggle(){
        changeItem(i.copy(checked=!i.checked))
        if(!i.checked && list.items.any{it.id==i.id && it.checked}){
            sound("strike")

        }else if(i.checked)sound("click")
        if(p.on("Vibração"))haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    val progress by animateFloatAsState(if(done)1f else 0f,animationSpec=if(p.on("Animações"))tween(280)else snap(),label="Marcar")
    Row(Modifier.fillMaxWidth().heightIn(min=if(shopping)72.dp else 52.dp).clickable{if(shopping && showCheck)toggle()else {sound("click");editItem(i)}},verticalAlignment=Alignment.CenterVertically){
        if(showCheck)Box(Modifier.size(48.dp).then(if(shopping)Modifier else Modifier.clickable{toggle()}),contentAlignment=Alignment.CenterStart){
            Box(Modifier.size(if(shopping)27.dp else 21.dp).clip(RoundedCornerShape(6.dp)).background(if(done)accent else Color.Transparent)
                .border(1.4.dp,if(done)accent else muted.copy(alpha=.6f),RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center){
                if(done)Icon(Icons.Outlined.Check,ui("Comprado"),Modifier.size(17.dp),tint=MaterialTheme.colorScheme.onPrimary)
            }
        }
        Column(Modifier.weight(1f).padding(vertical=10.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Text(i.name,fontSize=if(shopping)20.sp else 17.sp,color=if(done)muted else ink,modifier=Modifier.weight(1f,false)
                    .drawWithContent{drawContent();if(progress>0)drawLine(Color.Gray,androidx.compose.ui.geometry.Offset(0f,size.height*.54f),
                        androidx.compose.ui.geometry.Offset(size.width*progress,size.height*.54f),1.35.dp.toPx())})
                Spacer(Modifier.width(10.dp))
                Label(LocalLanguage.current.amount(i.qty,i.unit),raw=true)
            }
            if(i.price>0 && p.on("Preços"))Label(money(i.price*i.qty))
            if(i.recipe.isNotBlank())Label(i.recipe,raw=true)
            if(i.googleTranslated)GoogleTranslationBadge()
            if(p.on("Post-its") && shopping && i.notes.isNotEmpty()){
                Label(i.notes.joinToString(" · "){it.text},Modifier.padding(top=4.dp),raw=true)
            }else if(p.on("Post-its"))i.notes.forEach{ n->Paper(i,n) }
        }
        if(!shopping)Action(if(i.notes.isEmpty() && p.on("Post-its"))Icons.Outlined.StickyNote2 else Icons.Outlined.Edit,
            if(i.notes.isEmpty() && p.on("Post-its"))"Novo post-it" else "Editar",muted){if(i.notes.isEmpty() && p.on("Post-its"))note(i)else editItem(i)}
    }
}
@Composable fun App.ListsPage(){
    Header("Minhas listas"){
        Action(Icons.Outlined.Settings,"Ajustes"){open("Ajustes")}
        Action(Icons.Outlined.Add,"Nova lista"){panel="Lista nova"}
    }
    Scrolling{
        data.lists.forEach{l->
            Entry(LocalLanguage.current.listName(l),Icons.Outlined.List,raw=true,detail=ui("${l.items.size} itens")+if(data.next==l.id)" · "+ui("Próxima compra") else ""){choose(l.id)}
            Line()
        }
        Entry("Nova lista",Icons.Outlined.Add,info="Nova lista"){panel="Lista nova"}
        if(p.on("Despensa"))Entry("Despensa",Icons.Outlined.Inventory2,info="Despensa"){open("Despensa")}
        if(p.on("Histórico"))Entry("Compras anteriores",Icons.Outlined.History,info="Compras anteriores"){open("Histórico")}
    }
}
@Composable fun App.HistoryPage(){
    Header("Compras anteriores")
    Scrolling{
        if(data.history.isEmpty())Label("Nenhuma compra finalizada.")
        data.history.forEach{old->
            Heading(LocalLanguage.current.listName(old),raw=true)
            old.items.forEach{Label(it.name+" · "+LocalLanguage.current.amount(it.qty,it.unit),raw=true)}
            SoundTextButton({review(old.items.map{it.copy(id=uid(),checked=false)})}){UiText("Reutilizar na lista atual")}
            Line()
        }
    }
}
@Composable fun App.ListEditor(){
    val create=panel=="Lista nova"
    val language=LocalLanguage.current
    var name by remember{mutableStateOf(if(create)"" else language.listName(list))}
    var budget by remember{mutableStateOf(if(create || list.budget==0.0)"" else num(list.budget))}
    var next by remember{mutableStateOf(!create && data.next==list.id)}
    var remove by remember{mutableStateOf(false)}
    sheet(if(create)"Nova lista" else "Editar lista e orçamento",if(create)"Nova lista" else "Editar lista e orçamento"){
        Field(name,"Nome"){name=it.take(70)}
        if(p.on("Preços"))Field(budget,"Orçamento (R$)",number=true){budget=it}
        Option("Usar para reposição da despensa",next){next=it}
        ButtonMain("Salvar",name.isNotBlank() && (budget.isBlank()||readQty(budget)!=null)){
            val initial=if(create)Shopping(name.trim())else list
            val unchanged=initial.defaultTitle && name.trim()==language.listName(initial)
            val new=initial.copy(name=if(unchanged)initial.name else name.trim(),defaultTitle=unchanged,budget=readQty(budget)?:0.0)
            val all=if(create)data.lists+new else data.edit(new).lists
            save(data.copy(lists=all,active=new.id,next=if(next)new.id else if(data.next==new.id)all.firstOrNull{it.id!=new.id}?.id?:new.id else data.next))
            open("Lista")
        }
        if(!create && data.lists.size>1)SoundTextButton({
            if(!remove)remove=true else {
                val left=data.lists.filterNot{it.id==list.id}
                save(data.copy(lists=left,active=left.first().id,next=if(data.next==list.id)left.first().id else data.next),"Lista excluída",true)
                open("Listas")
            }
        }){UiText(if(remove)"Confirmar exclusão da lista" else "Excluir lista",color=MaterialTheme.colorScheme.error)}
    }
}
@Composable fun App.Search(){
    var needle by remember{mutableStateOf(query)}
    sheet("Buscar"){
        Field(needle,"Produto, marca ou categoria"){needle=it}
        ButtonMain("Filtrar esta lista",needle.isNotBlank()){if(screen!="Lista")open("Lista");panel="";query=needle.trim();filter="Todos"}
        if(needle.isNotBlank())data.lists.forEach{l->
            val lang=LocalLanguage.current
            l.items.filter{key(it.name+" "+lang.text(it.cat)+" "+lang.text(it.sub)+" "+it.notes.joinToString{n->n.text}).contains(key(needle))}.forEach{i->
                Entry(i.name,detail=LocalLanguage.current.listName(l),raw=true){choose(l.id);query=needle.trim()}
            }
        }
    }
}
@Composable fun App.Menu(){
    val ctx=LocalContext.current
    sheet("Opções da lista"){
        Entry("Editar lista e orçamento",Icons.Outlined.Edit,info="Editar lista e orçamento"){panel="Renomear"}
        Entry(if(shopping)"Sair do modo supermercado" else "Modo supermercado",Icons.Outlined.ShoppingCart,info="Modo supermercado"){setShoppingMode(!shopping)}
        Entry("Adicionar produto",Icons.Outlined.Add,info="Novo produto"){editItem(null)}
        if(list.items.isNotEmpty())Entry("Limpar todos os itens",Icons.Outlined.Delete,info="Limpar lista"){panel="Limpar lista"}
        if(!shopping && p.on("CubeSmart"))Entry("Clima e compras",Icons.Outlined.WbSunny,info="Clima e compras"){panel="Clima"}
        if(p.on("CubeSmart") && list.items.any(::cold))Entry("Refrigerados por último",Icons.Outlined.AcUnit,info="Refrigerados por último"){
            changeOrder();panel=""
        }
        listOf("Mural","Receitas","Despensa","Scanner","Voz","Ajustes").filter{enabled(it)}.forEach{v-> Entry(v,icons.getValue(v),info=v){go(v)} }
        val shareTitle=ui("Enviar lista")
        val sharedName=LocalLanguage.current.listName(list)
        Entry("Compartilhar",Icons.Outlined.Share,info="Compartilhar"){
            panel=""
            ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,asText(list.copy(name=sharedName)))},shareTitle))
        }
    }
}
fun App.changeOrder(){
    save(data.edit(list.copy(items=list.items.sortedBy{if(it.cat=="Congelados")2 else if(cold(it))1 else 0})),"Ordem atualizada",true)
}
@Composable fun App.EndPage(){
    var stock by remember{mutableStateOf(false)}
    sheet("Finalizar compra"){
        val purchased=list.items.filter{it.checked}
        Label("${purchased.size} itens marcados. Os demais ficam na lista.")
        if(p.on("Despensa"))Option("Adicionar à despensa",stock){stock=it}
        if(p.on("Preços") && purchased.any{it.price>0})Label("Total registrado: "+money(purchased.sumOf{it.qty*it.price}))
        ButtonMain("Confirmar",playClick=false){
            val d=data.finish(stock)
            val target=if(!p.on("Histórico"))d.copy(history=data.history)else d
            save(target,"Compra finalizada",true)
            if(data==target){
                open("Lista")
                sound("finish")
                celebration++
            }
        }
    }
}
@Composable fun App.ImportPage(){
    var mode by remember{mutableStateOf(if(p.on("Organização"))InputMode.SMART else InputMode.SIMPLE)}
    val ctx=LocalContext.current
    val keyboard=LocalSoftwareKeyboardController.current
    val focus=remember{androidx.compose.ui.focus.FocusRequester()}
    LaunchedEffect(Unit){if(draft.isBlank()){focus.requestFocus();keyboard?.show()}}
    sheet("Adicionar à lista"){
        Field(draft,"Digite ou cole aqui",Modifier.fillMaxWidth().focusRequester(focus),multi=true){draft=it.take(32000)}
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            SoundTextButton({
                val clip=ctx.getSystemService(android.content.ClipboardManager::class.java).primaryClip
                if(clip!=null && clip.itemCount>0)draft=clip.getItemAt(0).coerceToText(ctx).toString().take(32000)
            }){UiText("Colar texto")}
            InfoButton("Colar texto")
            Spacer(Modifier.weight(1f))
            if(p.on("Voz"))Action(Icons.Outlined.Mic,"Ditar"){open("Voz")}
            if(p.on("Scanner"))Action(Icons.Outlined.QrCodeScanner,"Ler código"){go("Scanner")}
        }
        if(p.on("Organização"))Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.weight(1f)){
                Choose(mode.label,InputMode.entries.map{it.label}){s->mode=InputMode.entries.first{it.label==s}}
            }
            InfoButton(mode.label)
        }
        if(mode==InputMode.SIMPLE)Label("Uma linha por produto, sem categorias.")
        val commands=if(p.on("Receitas") && LocalLanguage.current.code=="pt")parseRecipeCommand(draft)else emptyList()
        val language=LocalLanguage.current
        val items=remember(draft,mode,language){language.parseProducts(draft,mode)}
        ButtonMain(if(commands.isNotEmpty())"Ver ingredientes" else if(items.size==1)"Adicionar" else "Revisar ${items.size} itens",commands.isNotEmpty()||items.isNotEmpty()){
            if(commands.isNotEmpty()){
                chefCommands=commands
                open("Receitas")
            }else if(items.size==1)putItem(items.first())else{
                review(items)
            }
        }
        if(p.on("Receitas"))Entry("Buscar receita",Icons.Outlined.RestaurantMenu,info="Receitas"){chefCommands=emptyList();open("Receitas")}
        Entry("Cadastrar manualmente",Icons.Outlined.Edit,info="Novo produto"){editItem(null)}
    }
}
@Composable fun App.Review(){
    sheet("Revisar · ${preview.size} itens",info="Revisar itens"){
        val incoming=shared
        if(incoming!=null)Label("Nova lista: ${incoming.name}. Confira os produtos e as marcações antes de importar.")
        else Label("Destino: ${LocalLanguage.current.listName(list)}. Toque em um item para editar.")
        preview.forEach{item->
            Row(verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f).clickable{sound("click");editItem(item,true)}.padding(vertical=7.dp)){
                    Text((if(item.checked)"✓ " else "")+"${item.name} · ${LocalLanguage.current.amount(item.qty,item.unit)}",fontWeight=FontWeight.Medium)
                    if(item.googleTranslated)GoogleTranslationBadge()
                    val language=LocalLanguage.current
                    Label(listOf(item.cat,item.sub).filter{it.isNotBlank()}.joinToString(" · "){language.text(it)})
                    if(p.on("Post-its"))item.notes.forEach{n->
                        Text(n.text,color=Color(0xFF37332D),fontSize=14.sp,modifier=Modifier.padding(top=6.dp).background(Color(paperColors[n.color]),RoundedCornerShape(6.dp)).padding(horizontal=10.dp,vertical=5.dp))
                    }
                    if((incoming==null && list.items.any{it.same(item)}) || preview.any{it.id!=item.id && it.same(item)})Label("Possível repetição",color=accent)
                }
                Action(Icons.Outlined.Close,"Remover ${item.name}",muted){preview=preview.filterNot{it.id==item.id}}
            }
            Line()
        }
        ButtonMain(if(incoming!=null)"Importar como nova lista" else "Adicionar à lista",preview.isNotEmpty()){
            if(incoming!=null){
                val new=incoming.copy(items=colorizeNotes(preview))
                save(data.copy(lists=data.lists+new,active=new.id),"Lista importada",true)
                shared=null
                open("Lista")
                return@ButtonMain
            }
            save(data.add(preview),"${preview.size} itens adicionados",true)
            if(screen!="Lista")open("Lista")else{panel="";query="";filter="Todos"}
        }
    }
}
@Composable fun App.EditItem(){
    val i=itemEdit?:Item("")
    val language=LocalLanguage.current
    var name by remember{mutableStateOf(i.name)}
    var qty by remember{mutableStateOf(num(i.qty))}
    var unit by remember{mutableStateOf(i.unit)}
    var price by remember{mutableStateOf(if(i.price>0)num(i.price) else "")}
    var cat by remember{mutableStateOf(if(i.cat=="Outros")"" else language.text(i.cat))}
    var sub by remember{mutableStateOf(language.text(i.sub))}
    var notes by remember{mutableStateOf(i.notes)}
    var obs by remember{mutableStateOf("")}
    val auto=LocalLanguage.current.identifyLocalized(name)
    val valid=name.isNotBlank() && (readQty(qty)?:0.0)>0 && (price.isBlank()||readQty(price)!=null)
    sheet(if(itemEdit==null)"Novo produto" else "Editar produto"){
        Field(name,"Produto"){name=it.take(100)}
        Field(qty,"Quantidade",number=true){qty=it}
        Choose(unit,units){unit=it}
        if(p.on("Categorias")){
            Field(cat,"Categoria · "+ui(auto.cat)){cat=it}
            Choose(cat,categories){cat=it;sub=""}
            if(p.on("Subcategorias"))Field(sub,"Subcategoria"){sub=it}
        }
        if(p.on("Preços"))Field(price,"Preço por ${LocalLanguage.current.unit(unit)} (R$)",number=true){price=it}
        if(p.on("Post-its")){
            notes.forEach{n->
                Row(verticalAlignment=Alignment.CenterVertically){
                    Text(n.text,modifier=Modifier.weight(1f).background(Color(paperColors[n.color]),narrow).padding(11.dp),color=Color.DarkGray)
                    Action(Icons.Outlined.Close,"Remover nota"){notes=notes-n}
                }
            }
            Field(obs,"Nova observação ou marca"){obs=it.take(700)}
        }
        ButtonMain("Salvar",valid){
            val category=(categories.firstOrNull{language.text(it)==cat.trim()} ?: cat.trim()).ifBlank{if(p.on("Organização"))auto.cat else "Outros"}
            val value=i.copy(name=if(language.code=="pt")name.title() else name.trim(),qty=readQty(qty)!!,unit=unit,price=readQty(price)?:0.0,
                cat=category,sub=(subcategories[category]?.firstOrNull{language.text(it)==sub.trim()} ?: sub.trim()).ifBlank{if(category==auto.cat)auto.sub else ""},notes=notes)
            putItem(if(obs.isBlank())value else value.copy(notes=notes+Note(obs.trim(),list.nextPaperColor(),p.paperWidth,p.paperHeight)))
        }
        if(itemEdit!=null && !editPreview){
            if(p.on("Post-its"))Entry("Novo post-it",Icons.Outlined.StickyNote2,info="Post-it"){note(i)}
            SoundTextButton({save(data.edit(list.copy(items=list.items-i)),"Item excluído",true);panel=""}){
                UiText("Excluir produto",color=MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable fun App.ClearListDialog(){
    AlertDialog(onDismissRequest={panel=""},title={UiText("Limpar toda a lista?")},
        text={UiText("Os ${list.items.size} itens de ${LocalLanguage.current.listName(list)}, incluindo os post-its, serão removidos. As outras listas e a despensa não serão alteradas.")},
        confirmButton={SoundTextButton({clearItems()}){UiText("Excluir todos",color=MaterialTheme.colorScheme.error)}},
        dismissButton={SoundTextButton({panel=""}){UiText("Cancelar")}})
}
