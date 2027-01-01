package br.com.cubesoftware.cubelist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun InfoButton(topic:String){
    var visible by rememberSaveable(topic){mutableStateOf(false)}
    Action(Icons.Outlined.Info,"Informações sobre ${ui(topic)}",muted){visible=true}
    if(visible)TopicDialog(topic){visible=false}
}

@Composable private fun TopicDialog(topic:String,close:()->Unit){
    AlertDialog(
        onDismissRequest=close,
        title={UiText(topic,fontSize=20.sp,fontWeight=FontWeight.SemiBold)},
        text={
            val links=androidx.compose.ui.platform.LocalUriHandler.current
            Column(Modifier.verticalScroll(rememberScrollState())){
                Text(LocalLanguage.current.help(topic),fontSize=16.sp,lineHeight=23.sp,color=ink)
                if(topic=="Receitas"){
                    SoundTextButton({runCatching{links.openUri("https://translate.google.com/")}}){
                        UiText("Google Tradutor")
                    }
                }
            }
        },
        confirmButton={SoundTextButton(close){UiText("Entendi")}},
        containerColor=bg, titleContentColor=ink
    )
}

@Composable fun App.HelpPage(){
    var query by rememberSaveable{mutableStateOf("")}
    var topic by rememberSaveable{mutableStateOf<String?>(null)}
    val language=LocalLanguage.current
    val matches=remember(query,language){language.helpSearch(query)}
    Header("Ajuda",info="")
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=22.dp),
        contentPadding=PaddingValues(top=6.dp,bottom=32.dp)){
        item {
            Field(query,"Buscar na ajuda"){query=it.take(100)}
            if(query.isBlank()){
                Entry("Rever boas-vindas",Icons.Outlined.Home,"Conheça os recursos"){
                    welcome=Welcome(p)
                }
            }
        }
        if(matches.isEmpty())item{Label("Nenhum resultado.",Modifier.padding(vertical=16.dp))}
        matches.forEach{(group,topics)->
            item(key=group){Heading(group)}
            items(topics.keys.toList(),key={it}){name->
                Entry(name,Icons.Outlined.Info){topic=name}
                Line()
            }
        }
    }
    topic?.let{selected->TopicDialog(selected){topic=null}}
}

@Composable private fun GuideItem(topic:String,icon:ImageVector,example:String){
    Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(12.dp)){
        Box(Modifier.size(44.dp).background(accent.copy(alpha=.12f),CircleShape),contentAlignment=Alignment.Center){
            Icon(icon,null,tint=accent,modifier=Modifier.size(23.dp))
        }
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
            UiText(topic,fontWeight=FontWeight.SemiBold,fontSize=16.sp)
            Label(example)
        }
        InfoButton(topic)
    }
}

@Composable fun App.WelcomePage(guide:Welcome){
    val page=guide.page
    val last=page==2
    fun previous(){
        if(page==0)finishWelcome(false) else welcome=guide.copy(page=page-1)
    }
    BackHandler{previous()}
    Surface(Modifier.fillMaxSize(),color=bg,contentColor=ink){
        Box(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=Alignment.Center){
            Column(Modifier.widthIn(max=560.dp).fillMaxSize().padding(horizontal=22.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        repeat(3){index->
                            Box(Modifier.weight(1f).height(5.dp).clip(CircleShape)
                                .background(if(index<=page)accent else soft))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    SoundTextButton({finishWelcome(false)}){UiText("Pular")}
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical=10.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp)){
                    GuideMascot()
                    if(page==0)Image(painterResource(R.drawable.assistant_idle),null,
                        Modifier.size(64.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp)))
                    val heading=when(page){
                        0->"Boas-vindas ao CubeList!"
                        1->"Da receita ao mercado"
                        else->"Deixe o app do seu jeito"
                    }
                    UiText(heading,fontWeight=FontWeight.SemiBold,fontSize=27.sp,lineHeight=33.sp,letterSpacing=(-.7).sp)
                    when(page){
                        0->{
                            UiText("Toque no ⓘ para ver uma dica.",fontSize=16.sp,lineHeight=22.sp)
                            GuideItem("Adicionar à lista",Icons.Outlined.Add,"Digite ou cole: arroz 5 kg, leite 2 L, café.")
                            GuideItem("Voz",Icons.Outlined.Mic,"Diga os produtos da lista")
                            GuideItem("Scanner",Icons.Outlined.QrCodeScanner,"Escaneie ou digite o código.")
                            GuideItem("Minhas listas",Icons.Outlined.List,"Separe as compras por loja ou ocasião.")
                        }
                        1->{
                            GuideItem("Receitas",Icons.Outlined.RestaurantMenu,"Revise os ingredientes antes de adicionar.")
                            GuideItem("Despensa",Icons.Outlined.Inventory2,"Controle o estoque e a validade.")
                            GuideItem("Post-its",Icons.Outlined.StickyNote2,"Anote a marca ou o sabor.")
                            GuideItem("Modo supermercado",Icons.Outlined.ShoppingCart,"Toque no produto para marcar.")
                            GuideItem("Finalizar compra",Icons.Outlined.Check,"Os produtos não marcados continuam na sua lista.")
                        }
                        else->{
                            Label("Salve as mudanças ao concluir.")
                            TopicHeading("Aparência")
                            Choose(guide.options.theme,themes){updateWelcome(guide.options.copy(theme=it))}
                            welcomeOptions.forEach{feature->
                                Option(feature,guide.options.on(feature)){updateWelcome(guide.options.toggled(feature))}
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(vertical=6.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    if(page>0)SoundTextButton({previous()}){UiText("Voltar")}
                    Box(Modifier.weight(1f)){
                        ButtonMain(if(last)"Concluir" else "Continuar"){
                            if(last)finishWelcome(true)else welcome=guide.copy(page=page+1)
                        }
                    }
                }
            }
        }
    }
}
@Composable fun TopicHeading(title:String){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.weight(1f)){Heading(title)}
        InfoButton(title)
    }
}
