package br.com.cubesoftware.cubelist

import androidx.compose.runtime.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build

@Composable fun Option(text:String,on:Boolean,update:(Boolean)->Unit){
    val app=LocalSounds.current
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Row(Modifier.weight(1f).heightIn(min=52.dp).clickable{app?.sound("click");update(!on)}.padding(vertical=2.dp),
            horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.CenterVertically){
            UiText(text,Modifier.weight(1f),fontSize=16.sp)
            Switch(checked=on,onCheckedChange={app?.sound("click");update(it)},colors=SwitchDefaults.colors(uncheckedBorderColor=muted.copy(alpha=.4f),uncheckedTrackColor=soft))
        }
        InfoButton(text)
    }
}
@Composable fun App.SettingsPage(){
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){
        if(it){updatePrefs(p.copy(off=p.off-"Notificações"));alertJob(ctx,true)}
        else message="Notificações não autorizadas."
    }
    Header("Ajustes")
    Scrolling{
        LanguageSetting()
        Entry("Ajuda",Icons.Outlined.HelpOutline,"Guia de boas-vindas"){open("Ajuda")}
        Line()
        TopicHeading("Aparência")
        Choose(p.theme,themes){updatePrefs(p.copy(theme=it))}
        Entry("Barra inferior",Icons.Outlined.Tune,info="Barra inferior"){panel="Barra"}
        settingGroups.forEach{(name,features)->
            Line()
            Heading(name)
            features.forEach{f->
                Option(f,p.on(f)){enabled->
                    if(f=="Notificações" && enabled && Build.VERSION.SDK_INT>=33)permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    else {
                        updatePrefs(p.toggled(f))
                        if(f in listOf("Despensa","Notificações"))alertJob(ctx,p.on("Notificações") && p.on("Despensa"))
                        if(f=="Consultas online"){temperature=null;forecast="";rain=false}
                    }
                }
                if(f=="ListAssistant" && p.on(f))AssistantSettings()
            }
        }
        if(p.on("Física"))Param("Balanço",p.intensity,10..100){updatePrefs(p.copy(intensity=it))}
        Line()
        TopicHeading("Sobre")
        Text("CubeList · ${BuildConfig.VERSION_NAME}",fontSize=18.sp,fontWeight=FontWeight.SemiBold)
        Text("CubeSoftware inc.",fontSize=14.sp,color=muted)
        UiText("Uma lista pensada para facilitar sua vida!\nDesenvolvido por um brasileiro 🇧🇷\n\nCoded by Lucas Nunes :P",
            fontSize=16.sp,lineHeight=23.sp)
    }
}
@Composable fun App.BarEditor(){
    sheet("Barra inferior"){
        Option("Mostrar barra",p.on("Barra inferior")){updatePrefs(p.toggled("Barra inferior"))}
        Option("Nomes dos botões",p.on("Rótulos")){updatePrefs(p.toggled("Rótulos"))}
        TopicHeading("Estilo da barra")
        Choose(p.style,listOf("Flutuante","Arredondada","Minimalista")){updatePrefs(p.copy(style=it))}
        Heading("Ordem dos botões")
        val bar=p.bar
        bar.forEachIndexed{i,v->
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                Icon(icons.getValue(v),null,tint=muted)
                UiText("  $v",Modifier.weight(1f))
                InfoButton(shortcutTopics[v]?:v)
                if(i>0)Action(Icons.Outlined.KeyboardArrowUp,"Mover para cima"){updatePrefs(p.copy(bar=bar.toMutableList().apply{removeAt(i);add(i-1,v)}))}
                if(i<bar.lastIndex)Action(Icons.Outlined.KeyboardArrowDown,"Mover para baixo"){updatePrefs(p.copy(bar=bar.toMutableList().apply{removeAt(i);add(i+1,v)}))}
                Action(Icons.Outlined.Close,"Tirar $v"){updatePrefs(p.copy(bar=bar-v))}
            }
        }
        Line()
        if(bar.size<6)allBar.filterNot{it in bar}.forEach{v->Entry(v,icons.getValue(v),info=shortcutTopics[v]?:v){updatePrefs(p.copy(bar=bar+v))}}
        else Label("Remova um botão para adicionar outro.")
        Row(verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.weight(1f)){
                ButtonMain("Restaurar padrão"){updatePrefs(p.copy(bar=defaultBar,style="Flutuante",off=p.off-"Barra inferior"-"Rótulos"))}
            }
            InfoButton("Restaurar padrão")
        }
    }
}
@Composable
private fun App.AssistantSettings(){
    Option("Dicas automáticas",p.on("Dicas automáticas")){updatePrefs(p.toggled("Dicas automáticas"))}
    AssistantSlider("Tamanho do mascote",p.assistantSize,48..112," dp"){updatePrefs(p.copy(assistantSize=it))}
    AssistantSlider("Volume da fala",p.assistantVolume,0..100,"%"){updatePrefs(p.copy(assistantVolume=it))}
    if(!p.on("Sons"))Label("Ative Sons para ouvir o assistente.")
    else if(p.assistantVolume>0)SoundTextButton({sayTip()}){UiText("Testar voz")}
}

@Composable
private fun AssistantSlider(label:String,value:Int,range:IntRange,suffix:String,onCommit:(Int)->Unit){
    var choice by remember(value){mutableIntStateOf(value)}
    Column(Modifier.fillMaxWidth().padding(start=8.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Label(label,Modifier.weight(1f))
            UiText("$choice$suffix",fontSize=14.sp)
            InfoButton(label)
        }
        Slider(choice.toFloat(),{choice=kotlin.math.round(it).toInt()},
            valueRange=range.first.toFloat()..range.last.toFloat(),
            onValueChangeFinished={if(choice!=value)onCommit(choice)})
    }
}
