package br.com.cubesoftware.cubelist

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.*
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
import android.speech.*
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private fun speechIntent(lang:Language)=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{
    putExtra(RecognizerIntent.EXTRA_LANGUAGE,speechTag(lang.code))
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,5)
    putExtra(RecognizerIntent.EXTRA_PROMPT,lang.text("Diga os produtos da lista"))
}

@Composable fun App.VoicePage(){
    var status by remember{mutableStateOf("Toque no microfone para começar.")}
    var usingSystem by remember{mutableStateOf(false)}
    val current=voiceDraft
    val listening=false
    val language=LocalLanguage.current
    val system=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){result->
        usingSystem=false
        val words=result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
        if(result.resultCode==android.app.Activity.RESULT_OK && words.any{it.isNotBlank()}){
            val previous=voiceDraft
            voiceDraft=runCatching{previous.start().finish(words,language.code=="pt")}.getOrElse{previous.edit(joinSpeech(previous.saved,words.first{it.isNotBlank()}))}
            status="Trecho salvo."
        }else status="Ditado encerrado."
    }
    fun launchSystem(){
        if(usingSystem)return
        usingSystem=true
        runCatching{system.launch(speechIntent(language))}.onFailure{
            usingSystem=false
            status="Ditado indisponível. Digite o texto."
        }
    }
    Header("Voz")
    Scrolling{
        val buttonName=if(current.saved.isNotBlank())"Continuar ditando" else "Falar"
        Box(Modifier.fillMaxWidth().height(126.dp),contentAlignment=Alignment.Center){
            Box(Modifier.size(82.dp).background(accent.copy(alpha=.2f),CircleShape))
            Box(Modifier.size(80.dp).clip(CircleShape).background(ink).clickable(enabled=!usingSystem){
                sound("click")
                launchSystem()
            },contentAlignment=Alignment.Center){
                Icon(Icons.Outlined.Mic,ui(buttonName),tint=bg,modifier=Modifier.size(31.dp))
            }
        }
        UiText(buttonName,Modifier.fillMaxWidth(),textAlign=TextAlign.Center,fontWeight=FontWeight.Medium)
        Label(status,Modifier.fillMaxWidth(),color=muted)
        Field(current.text,"Texto reconhecido",multi=true){if(!listening)voiceDraft=voiceDraft.edit(it)}
        val recipes=remember(current.text,listening,p,language){if(!listening && p.on("Receitas") && language.code=="pt")runCatching{parseRecipeCommand(current.text)}.getOrDefault(emptyList())else emptyList()}
        val items=remember(current.text,listening,p,language){
            if(!listening && recipes.isEmpty() && current.text.isNotBlank())runCatching{if(language.code=="pt")speechProducts(current.text,p.on("Organização")) else language.parseProducts(current.text,if(p.on("Organização"))InputMode.SMART else InputMode.SIMPLE)}.getOrElse{parseList(current.text,InputMode.SIMPLE)}else emptyList()
        }
        ButtonMain(if(recipes.isNotEmpty())"Ver ingredientes" else if(items.isEmpty())"Revisar itens" else "Revisar ${items.size} itens",
            !listening && !usingSystem && (items.isNotEmpty()||recipes.isNotEmpty())){
            if(recipes.isNotEmpty()){
                chefCommands=recipes
                open("Receitas")
            }else review(items)
        }
        if(!listening){
            if(current.choices.size>1){
                Heading("Alternativas")
                current.choices.filterNot{joinSpeech(current.beforeLast,it)==current.saved}.forEach{alt->
                    Entry(alt,Icons.Outlined.Mic,raw=true){voiceDraft=voiceDraft.pick(alt);status="Trecho atualizado."}
                }
            }
            if(current.saved.isNotBlank())SoundTextButton({voiceDraft=Dictation();status="Toque no microfone para começar."}){UiText("Limpar texto")}
        }
        Label("O serviço de voz do aparelho pode usar a internet.")
    }
}
