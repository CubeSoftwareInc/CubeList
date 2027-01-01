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
import android.hardware.*
import android.content.Context
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@Composable fun App.Paper(i:Item,n:Note,test:Boolean=false){
    val angle=remember{Animatable(0f)}
    val attach=remember{Animatable(if((test || noteCreated==n.id) && p.on("Animações") && p.on("Colagem"))0f else 1f)}
    val motion=p.on("Animações") && p.on("Física")
    val ctx=LocalContext.current
    val owner=LocalLifecycleOwner.current
    LaunchedEffect(n.id){
        if(test || n.id==noteCreated){
            attach.animateTo(1f,spring(dampingRatio=.68f,stiffness=320f))
            noteCreated=""
        }
    }
    LaunchedEffect(shake,motion){
        if(motion && shake>0){angle.snapTo(10f);angle.animateTo(0f,spring(.25f,100f))}
        else angle.snapTo(0f)
    }
    if(motion && !test){
        val scope=rememberCoroutineScope()
        DisposableEffect(owner,p.intensity){
            val m=ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val sensor=m.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var prev=0f
            var time=0L
            val listener=object:SensorEventListener{
                override fun onAccuracyChanged(s:Sensor?,a:Int){}
                override fun onSensorChanged(e:SensorEvent){
                    val x=e.values[0]
                    val delta=x-prev
                    prev=x
                    if(kotlin.math.abs(delta)>1.3 && e.timestamp-time>160000000L){
                        time=e.timestamp
                        scope.launch {
                            angle.snapTo((delta*p.intensity/50).coerceIn(-13f,13f))
                            angle.animateTo(0f,spring(.31f,126f))
                        }
                    }
                }
            }
            val observer=LifecycleEventObserver{_,ev->
                if(ev==Lifecycle.Event.ON_RESUME && sensor!=null)m.registerListener(listener,sensor,SensorManager.SENSOR_DELAY_UI)
                if(ev==Lifecycle.Event.ON_PAUSE)m.unregisterListener(listener)
            }
            owner.lifecycle.addObserver(observer)
            onDispose{owner.lifecycle.removeObserver(observer);m.unregisterListener(listener)}
        }
    }
    Box(Modifier.padding(horizontal=5.dp,vertical=10.dp).width(n.w.dp).heightIn(min=n.h.dp)
        .graphicsLayer {
            transformOrigin=TransformOrigin(.5f,.05f)
            rotationZ=n.tilt+angle.value-(1-attach.value)*12f
            scaleX=1.18f-.18f*attach.value
            scaleY=scaleX
            translationY=(attach.value-1)*64.dp.toPx()
            alpha=attach.value.coerceIn(0f,1f)
            shadowElevation=(3f+(1f-attach.value)*9f).dp.toPx()
            shape=RoundedCornerShape(2.dp)
        }.background(Color(paperColors[n.color])).clickable(enabled=!test){sound("click");note(i,n)}){
        Text(n.text,fontSize=n.font.sp,lineHeight=(n.font+5).sp,color=Color(0xFF37332D),modifier=Modifier.padding(horizontal=12.dp,vertical=16.dp))
        if(n.pin=="Fita")Box(Modifier.align(Alignment.TopCenter).size(48.dp,9.dp).rotate(-4f).background(Color.White.copy(alpha=.5f)))
        if(n.pin=="Alfinete")Box(Modifier.align(Alignment.TopCenter).padding(top=4.dp).size(10.dp).clip(CircleShape).background(Color(0xFFC44A46)))
        if(n.pin=="Clipe")Box(Modifier.align(Alignment.TopCenter).size(11.dp,17.dp).border(1.5.dp,Color.Gray,CircleShape))
        Box(Modifier.align(Alignment.BottomEnd).size(13.dp).drawBehind{
            val path=Path().apply{moveTo(0f,size.height);lineTo(size.width,0f);lineTo(0f,0f);close()}
            drawPath(path,Color.Black.copy(alpha=.12f))
        })
    }
}
@Composable fun App.NoteEditor(){
    val owner=noteOwner?:return
    var n by remember{mutableStateOf(noteEdit?:Note("",list.nextPaperColor(),p.paperWidth,p.paperHeight))}
    sheet("Post-it"){
        Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){Paper(owner,n,true)}
        Field(n.text,"Observação",multi=true){n=n.copy(text=it.take(700))}
        TopicHeading("Cor do post-it")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            paperColors.forEachIndexed{idx,c->
                Box(Modifier.size(48.dp).clip(CircleShape).clickable{sound("click");n=n.copy(color=idx,manualColor=true)}.padding(5.dp).background(Color(c),CircleShape),contentAlignment=Alignment.Center){
                    if(idx==n.color)Icon(Icons.Outlined.Check,ui("Cor selecionada"),tint=Color.DarkGray)
                }
            }
        }
        Param("Largura",n.w,110..340){n=n.copy(w=it)}
        Param("Altura mínima",n.h,52..250){n=n.copy(h=it)}
        Param("Fonte",n.font,11..22){n=n.copy(font=it)}
        Param("Inclinação",n.tilt,-12..12){n=n.copy(tilt=it)}
        TopicHeading("Fixação")
        Choose(n.pin,listOf("Fita","Alfinete","Clipe","Nenhum")){n=n.copy(pin=it)}
        ButtonMain("Colar post-it",n.text.isNotBlank()){
            val updated=if(noteEdit==null)owner.notes+n else owner.notes.map{if(it.id==n.id)n else it}
            if(noteEdit==null)noteCreated=n.id
            changeItem(owner.copy(notes=updated))
            if(list.items.any{it.id==owner.id && it.notes.any{note->note.id==n.id}})sound("paste")
            back()
        }
        if(noteEdit!=null)SoundTextButton({changeItem(owner.copy(notes=owner.notes.filterNot{it.id==n.id}),"Post-it removido");back()}){
            UiText("Remover post-it",color=MaterialTheme.colorScheme.error)
        }
    }
}
@Composable fun Param(label:String,value:Int,range:IntRange,change:(Int)->Unit){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Label(label,Modifier.weight(1f))
        InfoButton(label)
        Slider(value.toFloat(),{change(it.toInt())},modifier=Modifier.weight(1.25f),valueRange=range.first.toFloat()..range.last.toFloat())
        UiText("$value",modifier=Modifier.width(40.dp),textAlign=TextAlign.End,fontSize=14.sp)
    }
}
@Composable fun App.Wall(){
    Header("Mural"){
        if(p.on("Física") && p.on("Animações"))Action(Icons.Outlined.Vibration,"Balançar"){shake++}
    }
    Scrolling{
        if(list.items.isEmpty())Label("Adicione um produto à lista para criar um post-it.")
        list.items.forEach{item->
            Row(verticalAlignment=Alignment.CenterVertically){
                Text(item.name,fontSize=17.sp,fontWeight=FontWeight.Medium,modifier=Modifier.weight(1f))
                Action(Icons.Outlined.Add,"Novo post-it"){note(item)}
            }
            item.notes.forEach{n->Paper(item,n)}
            Line()
        }
    }
}
