package br.com.cubesoftware.cubelist

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler

val LocalLanguage=staticCompositionLocalOf { Language("pt") }
fun Context.loadLanguage(code:String):Language {
    if(code=="pt")return Language("pt")
    return assets.open("i18n/$code.tsv").bufferedReader().use{Language(code,it.readLines())}
}
@Composable fun ui(key:String)=LocalLanguage.current.text(key)
@Composable fun UiText(text:String,modifier:Modifier=Modifier,color:Color=Color.Unspecified,
    fontSize:TextUnit=TextUnit.Unspecified,fontWeight:FontWeight?=null,
    letterSpacing:TextUnit=TextUnit.Unspecified,lineHeight:TextUnit=TextUnit.Unspecified,
    textAlign:TextAlign?=null,overflow:TextOverflow=TextOverflow.Clip,
    maxLines:Int=Int.MAX_VALUE,style:TextStyle=LocalTextStyle.current){
    Text(ui(text),modifier,color=color,fontSize=fontSize,fontWeight=fontWeight,
        letterSpacing=letterSpacing,lineHeight=lineHeight,textAlign=textAlign,
        overflow=overflow,maxLines=maxLines,style=style)
}
@Composable private fun LanguageOptions(selected:String,modifier:Modifier=Modifier,onSelect:(String)->Unit){
    val current=LocalLanguage.current
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).selectableGroup()){
        languages.forEach{(code,name)->
            val active=selected==code
            Row(Modifier.fillMaxWidth().selectable(selected=active,role=Role.RadioButton,
                onClick={onSelect(code)}).heightIn(min=48.dp).padding(vertical=4.dp),
                verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
                RadioButton(selected=active,onClick=null,modifier=Modifier.padding(horizontal=12.dp))
                Column(Modifier.weight(1f)){
                    Text(if(code=="auto")ui(name) else name,fontSize=16.sp,
                        fontWeight=if(active)FontWeight.SemiBold else FontWeight.Normal)
                    if(code=="auto")Text(languages.getValue(current.code),fontSize=14.sp,color=muted)
                }
            }
        }
    }
}

@Composable fun App.WelcomeLanguagePage(guide:Welcome){
    var selection by rememberSaveable(guide.options.language){mutableStateOf(guide.options.language)}
    if(guide.options.welcomeSeen)BackHandler{welcome=null}
    Surface(Modifier.fillMaxSize(),color=bg,contentColor=ink){
        Box(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=androidx.compose.ui.Alignment.Center){
            Column(Modifier.widthIn(max=480.dp).fillMaxSize().padding(horizontal=24.dp,vertical=12.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
                    Text("CubeList",Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=20.sp,color=accent)
                    if(guide.options.welcomeSeen)SoundTextButton({welcome=null}){UiText("Cancelar")}
                }
                UiText("Qual idioma você quer usar?",Modifier.padding(top=12.dp,bottom=12.dp),
                    fontSize=24.sp,lineHeight=30.sp,fontWeight=FontWeight.SemiBold)
                LanguageOptions(selection,Modifier.weight(1f)){selection=it}
                if(message.isNotBlank())Label(message,color=MaterialTheme.colorScheme.error)
                ButtonMain("Continuar"){confirmWelcomeLanguage(selection)}
            }
        }
    }
}

@Composable fun App.LanguageSetting(){
    var visible by remember{mutableStateOf(false)}
    val language=LocalLanguage.current
    val current=languages.getValue(language.code)
    Entry("Idioma",Icons.Outlined.Language,if(p.language=="auto")ui("Idioma do sistema")+" · "+current else current){visible=true}
    if(visible)AlertDialog(onDismissRequest={visible=false},
        title={UiText("Idioma")},text={
            LanguageOptions(p.language){code->updatePrefs(p.copy(language=code));visible=false}
        },confirmButton={SoundTextButton({visible=false}){UiText("Cancelar")}})
}
