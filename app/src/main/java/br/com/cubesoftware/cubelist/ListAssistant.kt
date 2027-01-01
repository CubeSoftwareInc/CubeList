package br.com.cubesoftware.cubelist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
private fun App.Mascot(size:Dp, talking:Boolean, description:String="ListAssistant. Toque para ver uma dica.",onTap:()->Unit){
    val motion=displayPreferences.on("Animações")
    val idle=remember{androidx.compose.animation.core.Animatable(0f)}
    LaunchedEffect(motion,talking){
        if(motion && !talking){
            while(true){
                delay(7200)
                idle.animateTo(-.045f,androidx.compose.animation.core.tween(270))
                idle.animateTo(.02f,androidx.compose.animation.core.tween(260))
                idle.animateTo(0f,androidx.compose.animation.core.tween(260))
            }
        }else idle.snapTo(0f)
    }
    val accessibility=ui(description)
    val mod=Modifier.size(size).graphicsLayer{translationY=idle.value*this.size.height}.clip(narrow).clickable(onClick=onTap)
        .semantics { contentDescription=accessibility }
    if(!talking || !motion){
        Image(painterResource(R.drawable.assistant_idle),null,mod)
        return
    }
    val resources=LocalContext.current.resources
    val atlas=remember(resources){ImageBitmap.imageResource(resources,R.drawable.assistant_talk)}
    val w=atlas.width/5
    val h=atlas.height/4
    val frame=remember{mutableIntStateOf(0)}
    LaunchedEffect(assistantSpeech){
        repeat(ASSISTANT_FRAMES){i->frame.intValue=i;delay(ASSISTANT_FRAME_MS)}
    }
    Canvas(mod){
        val n=frame.intValue
        val side=(this.size.minDimension*.98f).roundToInt()
        val tall=side*h/w
        drawImage(atlas,srcOffset=IntOffset(n%5*w,n/5*h),srcSize=IntSize(w,h),
            dstOffset=IntOffset(((this.size.width-side)/2).roundToInt(),((this.size.height-tall)/2).roundToInt()),
            dstSize=IntSize(side,tall),filterQuality=FilterQuality.Medium)
    }
}

@Composable
private fun App.Talking():Boolean {
    val event=assistantSpeech
    var speaking by remember{mutableStateOf(false)}
    LaunchedEffect(event){
        if(consumeSpeech()){
            speaking=true
            speakAssistant()
            delay(ASSISTANT_DURATION)
            speaking=false
        }else speaking=false
    }
    DisposableEffect(Unit){onDispose{stopAssistant()}}
    return speaking
}

@Composable
fun App.AssistantIntro(){
    BackHandler{finishAssistantIntro(false)}
    LaunchedEffect(Unit){if(assistantSpeech==0)sayTip()}
    val talking=Talking()
    Surface(Modifier.fillMaxSize(),color=bg,contentColor=ink){
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=Alignment.Center){
            val illustration=(maxHeight*.33f).coerceIn(102.dp,216.dp)
            Column(Modifier.widthIn(max=440.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal=26.dp,vertical=16.dp),horizontalAlignment=Alignment.CenterHorizontally){
                Mascot(illustration,talking,"ListAssistant. Repetir apresentação"){sayTip()}
                Spacer(Modifier.height(14.dp))
                UiText("Oi! Eu sou o ListAssistant.",fontSize=24.sp,lineHeight=30.sp,
                    fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                UiText("Ajudo com sua lista, economia e clima.",
                    textAlign=TextAlign.Center,fontSize=16.sp,lineHeight=23.sp)
                Spacer(Modifier.height(8.dp))
                Label("Toque em mim para uma dica. No modo supermercado, eu desapareço.",
                    Modifier.padding(horizontal=8.dp))
                Spacer(Modifier.height(20.dp))
                ButtonMain(if(welcome==null)"Abrir minha lista" else "Conhecer o CubeList"){finishAssistantIntro(false)}
                SoundTextButton({finishAssistantIntro(true)}){UiText("Continuar sem o assistente")}
            }
        }
    }
}

/** A faixa usa espaço próprio. Não cobre a lista, o teclado ou os botões de confirmação. */
@Composable
fun App.AssistantDock(compact:Boolean=false, inSheet:Boolean=false){
    if(!p.showAssistant(shopping))return
    val where=if(inSheet)panel else screen
    val dataNow=data
    val tips=remember(dataNow,temperature,rain,where){assistantTips(dataNow,temperature,rain,where)}
    var index by rememberSaveable(where,list.id,tips.first().text){mutableIntStateOf(0)}
    var open by rememberSaveable(where,list.id,tips.first().text){
        mutableStateOf(where=="Lista" && !inSheet)
    }
    val automatic=!inSheet && p.on("Dicas automáticas")
    val cue=if(automatic)assistantCue?.takeIf{it.page==where} else null
    val event=cueNumber
    val rawTip=cue?.tip?:tips[index.mod(tips.size)]
    val tip=LocalLanguage.current.tip(rawTip,where)
    val action=if(inSheet)null else cue?.action?:assistantAction(rawTip,dataNow,where)
    val talking=Talking()
    val showBubble=open && !compact
    val canCheckWeather=!inSheet && p.on("CubeSmart")
    val mascotSize=if(compact)48.dp else p.assistantSize.dp
    var pinned by rememberSaveable(where,list.id){mutableStateOf(false)}
    LaunchedEffect(cue,event){
        if(cue!=null){
            open=true
            pinned=false
            delay(180)
            if(assistantCue==cue && !shopping && panel.isEmpty())autoSpeak()
            delay(11000)
            if(!pinned && cueNumber==event && assistantCue==cue){
                open=false
                clearCue()
            }
        }
    }
    fun next(){
        if(cue!=null)clearCue()
        else if(open)index=(index+1).mod(tips.size)
        open=true
        pinned=true
        sayTip()
    }
    fun dismiss(){
        stopAssistant()
        if(cue!=null)clearCue()
        open=false
        pinned=false
    }
    fun act(){
        if(action==null)return
        sound("click")
        dismiss()
        doAssistantAction(action)
    }
    Row(Modifier.fillMaxWidth().padding(horizontal=if(compact)10.dp else 16.dp,vertical=2.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.End){
        if(showBubble){
            TipBubble(tip,canCheckWeather,Modifier.weight(1f),action,{act()},{next()},{dismiss()})
            Spacer(Modifier.width(6.dp))
        }
        if(compact && open){
            Column(Modifier.weight(1f).heightIn(max=90.dp).verticalScroll(rememberScrollState())){
                Text(tip.text,fontSize=13.sp,lineHeight=17.sp)
                if(action!=null)SoundTextButton({act()}){UiText(action.label,fontSize=13.sp)}
            }
            Action(Icons.Outlined.Close,"Fechar dica"){dismiss()}
        }
        Mascot(mascotSize,talking){next()}
    }
}

@Composable
private fun App.TipBubble(tip:AssistantTip,climate:Boolean,modifier:Modifier,action:AssistantAction?,act:()->Unit,next:()->Unit,close:()->Unit){
    val shape=RoundedCornerShape(18.dp,18.dp,5.dp,18.dp)
    val body=if(p.theme=="Papel")Color(0xFFFFFCF0) else soft
    Surface(modifier,shape=shape,color=body,contentColor=ink,
        border=BorderStroke(1.dp,accent.copy(alpha=.7f)),shadowElevation=2.dp){
        Column(Modifier.padding(start=12.dp,end=3.dp,bottom=10.dp)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                UiText(if(tip.title=="Dica rápida")"ListAssistant" else tip.title,
                    Modifier.weight(1f),fontWeight=FontWeight.Bold,fontSize=13.sp,color=accent,
                    maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                if(climate)TextButton({sound("click");stopAssistant();panel="Clima"},
                    contentPadding=PaddingValues(horizontal=5.dp)){
                    Icon(if(rain)Icons.Outlined.Cloud else Icons.Outlined.WbSunny,null,Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    UiText(temperature?.let{"$it °C"}?:"Clima",fontSize=13.sp,maxLines=1)
                }
                IconButton(close,Modifier.size(40.dp)){Icon(Icons.Outlined.Close,ui("Fechar dica"),Modifier.size(18.dp),tint=accent)}
            }
            key(tip.text){Text(tip.text,Modifier.fillMaxWidth().padding(end=8.dp).heightIn(max=88.dp)
                .verticalScroll(rememberScrollState()).clickable(onClick=next),
                fontSize=14.sp,lineHeight=19.sp)}
            if(action!=null)TextButton(onClick=act,contentPadding=PaddingValues(horizontal=4.dp,vertical=3.dp)){
                UiText(action.label,fontSize=14.sp,fontWeight=FontWeight.SemiBold,color=accent)
                Icon(Icons.Outlined.ChevronRight,null,Modifier.size(19.dp).rotate(if(LocalLanguage.current.rtl)180f else 0f))
            }
        }
    }
}

@Composable
fun App.GuideMascot(){
    if(!displayPreferences.showAssistant(shopping))return
    var hint by rememberSaveable{mutableStateOf(false)}
    val speaking=Talking()
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.End){
        if(hint)Label("Reveja o guia em Ajustes → Ajuda.",Modifier.weight(1f))
        Mascot(displayPreferences.assistantSize.dp.coerceAtMost(64.dp),speaking){hint=!hint;if(hint)sayTip()else stopAssistant()}
    }
}
