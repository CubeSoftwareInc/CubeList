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

val ink @Composable get()=MaterialTheme.colorScheme.onSurface
val muted @Composable get()=MaterialTheme.colorScheme.onSurfaceVariant
val accent @Composable get()=MaterialTheme.colorScheme.primary
val soft @Composable get()=MaterialTheme.colorScheme.surfaceVariant
val bg @Composable get()=MaterialTheme.colorScheme.surface
val narrow=RoundedCornerShape(14.dp)
@Composable fun App.Root(){
    val theme=displayPreferences.theme
    val dark=theme!="Papel"
    val base=if(!dark)Color(0xFFFAF9F6) else if(theme=="AMOLED")Color.Black else Color(0xFF191B1A)
    val c=if(dark)darkColorScheme(surface=base,background=base,onSurface=Color(0xFFF4F5F0),
        surfaceVariant=Color(0xFF303331),onSurfaceVariant=Color(0xFFBBC0BB),primary=Color(0xFFA9D6B8),onPrimary=Color(0xFF11251A))
    else lightColorScheme(surface=base,background=base,onSurface=Color(0xFF202720),surfaceVariant=Color(0xFFEEEFE9),
        onSurfaceVariant=Color(0xFF626B64),primary=Color(0xFF2F6748),onPrimary=Color.White)
    val code=languageCode(displayPreferences.language,LocalConfiguration.current.locales[0].language)
    val language=remember(code){ctx.loadLanguage(code)}
    CompositionLocalProvider(LocalSounds provides this,LocalLanguage provides language,
        LocalLayoutDirection provides if(language.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr){
    MaterialTheme(colorScheme=c){
        val guide=welcome
        if(guide?.askLanguage==true){
            WelcomeLanguagePage(guide)
            return@MaterialTheme
        }
        if(assistantIntro){
            AssistantIntro()
            return@MaterialTheme
        }
        if(guide!=null){
            WelcomePage(guide)
            return@MaterialTheme
        }
        val top=screen
        BackHandler(panel!="" || top!="Lista" || query!="" || shopping){back()}
        Surface(Modifier.fillMaxSize(),color=bg,contentColor=ink){
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()){
        val tight=maxHeight<540.dp || maxWidth<340.dp
        Column(Modifier.fillMaxSize()){
            if(error.isNotBlank())UiText(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.padding(16.dp))
            Box(Modifier.weight(1f).fillMaxWidth()){
                key(top){
                    Column(Modifier.fillMaxSize()){
                    when(top){
                        "Lista"->ListPage()
                        "Listas"->ListsPage()
                        "Despensa"->PantryPage()
                        "Mural"->Wall()
                        "Ajustes"->SettingsPage()
                        "Ajuda"->HelpPage()
                        "Scanner"->ScanPage()
                        "Receitas"->ChefPage()
                        "Voz"->VoicePage()
                        "Histórico"->HistoryPage()
                    }
                    }
                }
                if(celebration>0 && p.on("Animações"))key(celebration){Confetti()}
                if(message.isNotBlank()) {
                    val msg=message
                    LaunchedEffect(msg){kotlinx.coroutines.delay(4200);if(message==msg)message=""}
                    Surface(Modifier.align(Alignment.BottomCenter).padding(14.dp),shape=narrow,color=ink,contentColor=bg,shadowElevation=4.dp){
                        Row(Modifier.padding(horizontal=16.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically){
                            UiText(msg,Modifier.weight(1f),fontSize=14.sp)
                            if(undo!=null)SoundTextButton({undo?.let{save(it,"Desfeito")}}){UiText("Desfazer",color=bg)}
                            else IconButton({sound("click");message=""}){Icon(Icons.Outlined.Close,ui("Fechar"))}
                        }
                    }
                }
            }
            if(panel.isEmpty())AssistantDock(compact=tight || top=="Scanner" || top=="Voz")
            if(top in listOf("Lista","Listas","Despensa","Mural") && !shopping && p.on("Barra inferior") && p.bar.isNotEmpty())Bar()
        }
        }
        }
        if(panel.isNotEmpty())key(panel){Panels()}
    }
    }
}
@Composable fun Action(icon:ImageVector,desc:String,tint:Color=ink,action:()->Unit){
    val app=LocalSounds.current
    IconButton({app?.sound("click");action()},Modifier.size(48.dp)){Icon(icon,ui(desc),tint=tint,modifier=Modifier.size(23.dp))}
}
@Composable fun App.Header(title:String,info:String=title,actions:@Composable RowScope.()->Unit={}){
    Row(Modifier.fillMaxWidth().padding(start=8.dp,end=10.dp,top=6.dp,bottom=6.dp),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
        Action(Icons.AutoMirrored.Outlined.ArrowBack,"Voltar"){back()}
        UiText(title,modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold,fontSize=22.sp,lineHeight=27.sp,maxLines=2,overflow=TextOverflow.Ellipsis,letterSpacing=(-0.7).sp)
        if(info.isNotEmpty())InfoButton(info)
        actions()
    }
}
@Composable fun Label(s:String,modifier:Modifier=Modifier,color:Color=muted,raw:Boolean=false){
    Text(if(raw)s else ui(s),modifier,color=color,fontSize=13.sp,lineHeight=18.sp)
}
@Composable fun Heading(s:String,raw:Boolean=false){
    Text(if(raw)s else ui(s),fontSize=18.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-0.4).sp,modifier=Modifier.padding(vertical=8.dp))
}
@Composable fun Line(){
    HorizontalDivider(thickness=0.7.dp,color=muted.copy(alpha=.15f))
}
@Composable fun Entry(name:String,icon:ImageVector?=null,detail:String="",info:String?=null,raw:Boolean=false,action:()->Unit){
    val app=LocalSounds.current
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Row(Modifier.weight(1f).heightIn(min=52.dp).clip(narrow).clickable{app?.sound("click");action()}.padding(vertical=12.dp,horizontal=4.dp),verticalAlignment=Alignment.CenterVertically){
        if(icon!=null){Icon(icon,null,tint=accent,modifier=Modifier.size(21.dp));Spacer(Modifier.width(14.dp))}
        Column(Modifier.weight(1f)){
            Text(if(raw)name else ui(name),fontSize=16.sp)
            if(detail.isNotEmpty())Label(detail,raw=raw)
        }
        Icon(Icons.Outlined.ChevronRight,null,tint=muted,modifier=Modifier.size(18.dp).rotate(if(LocalLanguage.current.rtl)180f else 0f))
        }
        if(info!=null)InfoButton(info)
    }
}
@Composable fun ButtonMain(text:String,enabled:Boolean=true,playClick:Boolean=true,onClick:()->Unit){
    val app=LocalSounds.current
    Button({if(playClick)app?.sound("click");onClick()},enabled=enabled,modifier=Modifier.fillMaxWidth().padding(vertical=4.dp).heightIn(min=48.dp),shape=narrow){
        UiText(text,fontSize=15.sp,fontWeight=FontWeight.Medium)
    }
}
@Composable fun Field(value:String,label:String,mod:Modifier=Modifier.fillMaxWidth(),multi:Boolean=false,number:Boolean=false,change:(String)->Unit){
    val app=LocalSounds.current
    OutlinedTextField(value,{if(it!=value)app?.sound("write");change(it)},label={UiText(label,fontSize=14.sp)},modifier=mod,shape=narrow,
        singleLine=!multi,minLines=if(multi)3 else 1,maxLines=if(multi)7 else 1,
        keyboardOptions=KeyboardOptions(keyboardType=if(number)KeyboardType.Decimal else KeyboardType.Text),
        colors=OutlinedTextFieldDefaults.colors(unfocusedBorderColor=muted.copy(alpha=.25f)))
}
@Composable fun Scrolling(content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=22.dp).padding(top=10.dp,bottom=32.dp),
        verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
}
@Composable fun Choose(value:String,choices:List<String>,action:(String)->Unit){
    val app=LocalSounds.current
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){
        choices.forEach{v->
            val active=value==v
            UiText(v,modifier=Modifier.heightIn(min=48.dp).clip(CircleShape).background(if(active)ink else soft).clickable{app?.sound("click");action(v)}
                .padding(horizontal=14.dp,vertical=10.dp),color=if(active)bg else ink,fontSize=14.sp, maxLines=1, style=LocalTextStyle.current.copy(platformStyle=PlatformTextStyle(includeFontPadding=false)))
        }
    }
}
@Composable fun App.sheet(title:String,info:String=title,content:@Composable ColumnScope.()->Unit){
    Dialog(onDismissRequest={back()},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding(),contentAlignment=Alignment.BottomCenter){
            val tight=maxHeight<560.dp || maxWidth<350.dp
            Surface(shape=RoundedCornerShape(topStart=26.dp,topEnd=26.dp),color=bg,contentColor=ink,modifier=Modifier.widthIn(max=580.dp).fillMaxWidth().fillMaxHeight(.91f)){
                Column{
                    Row(Modifier.fillMaxWidth().padding(start=22.dp,end=10.dp,top=10.dp,bottom=4.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){
                        UiText(title,fontWeight=FontWeight.SemiBold,fontSize=22.sp,letterSpacing=(-0.5).sp,modifier=Modifier.weight(1f))
                        InfoButton(info)
                        Action(if(panel=="Item" && editPreview)Icons.AutoMirrored.Outlined.ArrowBack else Icons.Outlined.Close,if(panel=="Item" && editPreview)"Voltar à revisão" else "Cancelar"){back()}
                    }
                    Box(Modifier.weight(1f)){Scrolling(content)}
                    AssistantDock(compact=tight,inSheet=true)
                }
            }
        }
    }
}
val icons=mapOf("Listas" to Icons.Outlined.List,"Voz" to Icons.Outlined.Mic,"Colar" to Icons.Outlined.ContentPaste,
    "Despensa" to Icons.Outlined.Inventory2,"Scanner" to Icons.Outlined.QrCodeScanner,"Ajustes" to Icons.Outlined.Settings,
    "Buscar" to Icons.Outlined.Search,"Novo item" to Icons.Outlined.Add,"Mural" to Icons.Outlined.StickyNote2,
    "Receitas" to Icons.Outlined.RestaurantMenu, "Compras" to Icons.Outlined.ShoppingCart)
fun App.enabled(s:String)=p.on(when(s){"Voz"->"Voz";"Scanner"->"Scanner";"Mural"->"Post-its";"Receitas"->"Receitas";else->s})
fun App.go(s:String){
    when(s){
        "Colar"->importText("")
        "Novo item"->editItem(null)
        "Buscar"->panel="Buscar"
        "Compras"->{open("Lista");setShoppingMode(true)}
        "Scanner"->{scanStock=false;open("Scanner")}
        "Receitas"->{chefCommands=emptyList();open("Receitas")}
        "Listas"->open(if(screen=="Listas")"Lista" else "Listas")
        else->open(if(screen==s)"Lista" else s)
    }
}
@Composable fun App.Bar(){
    val buttons=p.bar.filter{enabled(it)}
    if(buttons.isEmpty())return
    val shape=when(p.style){"Flutuante"->CircleShape;"Arredondada"->RoundedCornerShape(20.dp);else->RectangleShape}
    val plain=p.style=="Minimalista"
    val margin=if(plain)0.dp else if(buttons.size>=6)8.dp else 18.dp
    Surface(Modifier.fillMaxWidth().padding(horizontal=margin,vertical=if(plain)0.dp else 12.dp),
        color=if(plain)bg else if(p.theme=="Papel")Color.White else soft,shape=shape,
        shadowElevation=if(plain)0.dp else 5.dp,border=if(plain)null else BorderStroke(.6.dp,muted.copy(alpha=.12f))){
        Row(Modifier.padding(horizontal=5.dp,vertical=7.dp),horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.CenterVertically){
            buttons.forEach{v->
                val primary=v=="Voz"||v=="Novo item"
                val selected=v==screen
                Column(Modifier.weight(1f).heightIn(min=48.dp).clip(narrow).clickable{sound("click");go(v)},horizontalAlignment=Alignment.CenterHorizontally){
                    Box(Modifier.size(if(buttons.size>=6)40.dp else 44.dp).clip(CircleShape).background(if(primary)ink else if(selected)accent.copy(alpha=.15f) else Color.Transparent),contentAlignment=Alignment.Center){
                        Icon(icons.getValue(v),ui(v),modifier=Modifier.size(23.dp),tint=if(primary)bg else if(selected)accent else muted)
                    }
                    if(p.on("Rótulos"))UiText(v,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                }
            }
        }
    }
}
@Composable fun App.Panels(){
    when(panel){
        "Importar"->ImportPage()
        "Revisar"->Review()
        "Item"->EditItem()
        "Estoque"->StockEditor()
        "Post-it"->NoteEditor()
        "Menu"->Menu()
        "Lista nova","Renomear"->ListEditor()
        "Buscar"->Search()
        "Clima"->WeatherEditor()
        "Concluir"->EndPage()
        "Limpar lista"->ClearListDialog()
        "Código"->BarcodePage()
        "Barra"->BarEditor()
    }
}

@Composable fun SoundTextButton(onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true,contentPadding:PaddingValues=PaddingValues(horizontal=12.dp,vertical=8.dp),content:@Composable RowScope.()->Unit){
    val app=LocalSounds.current
    TextButton(onClick={app?.sound("click");onClick()},modifier=modifier,enabled=enabled,contentPadding=contentPadding,content=content)
}
@Composable fun Confetti(){
    val progress=remember{Animatable(0f)}
    val particles=remember{val r=kotlin.random.Random(42);List(85){FloatArray(4){r.nextFloat()}}}
    val colors=listOf(Color(0xFFFFC107),Color(0xFFEC407A),Color(0xFF42A5F5),Color(0xFF66BB6A),Color(0xFFAB47BC))
    LaunchedEffect(Unit){progress.animateTo(1f,tween(2200,easing=LinearEasing))}
    if(progress.value<1f)Canvas(Modifier.fillMaxSize()){
        val t=progress.value
        particles.forEachIndexed{i,a->
            val x=size.width*(a[0]+0.12f*kotlin.math.sin(t*7f+a[1]*6f))
            val y=size.height*(-0.25f-a[1]*0.5f+t*(1.3f+a[2]*0.6f))
            drawRect(colors[i%colors.size].copy(alpha=(1f-t).coerceIn(0f,1f)),androidx.compose.ui.geometry.Offset(x,y),androidx.compose.ui.geometry.Size(5.dp.toPx(),(5f+a[3]*7f).dp.toPx()))
        }
    }
}
