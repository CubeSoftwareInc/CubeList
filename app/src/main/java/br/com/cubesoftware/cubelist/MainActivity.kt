package br.com.cubesoftware.cubelist

import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.util.AtomicFile
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import android.app.Application
import java.io.File

class MainActivity:ComponentActivity(){
    private val app by viewModels<App>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if(savedInstanceState==null)receive(intent)
        setContent {
            val dark=app.displayPreferences.theme!="Papel"
            SideEffect{
                val style=if(dark) SystemBarStyle.dark(0) else SystemBarStyle.light(0,0)
                enableEdgeToEdge(style,style)
            }
            app.Root()
        }
    }
    override fun onPause(){
        app.stopAssistant()
        super.onPause()
    }
    override fun onNewIntent(intent:Intent){
        super.onNewIntent(intent)
        receive(intent)
    }
    private fun receive(i:Intent){
        if(i.getBooleanExtra("pantry",false))app.open("Despensa")
        if(i.action==Intent.ACTION_SEND)i.getStringExtra(Intent.EXTRA_TEXT)?.take(32000)?.let{app.receiveText(it)}
    }
}
class App(application:Application):AndroidViewModel(application) {
    val ctx:Context=application
    private val sounds=Sounds(application)
    fun sound(name:String){if(displayPreferences.on("Sons"))sounds.play(name)}
    override fun onCleared(){sounds.release();super.onCleared()}
    fun clearItems(){
        if(list.items.isEmpty())return
        val before=data
        save(data.edit(list.copy(items=emptyList())),"Lista limpa",true)
        if(data!=before){panel="";query="";filter="Todos"}
    }
    val file=AtomicFile(File(ctx.filesDir,"cubelist.json"))
    var error by mutableStateOf("")
    var data by mutableStateOf(if(file.baseFile.exists())runCatching{decode(file.readFully().decodeToString())}
        .getOrElse{error="Não foi possível abrir os dados. O arquivo foi preservado.";StateData()} else StateData())
        private set
    val p get()=data.preferences
    val list get()=data.current
    var welcome by mutableStateOf(if(error.isEmpty()) p.initialWelcome() else null)
    val displayPreferences get()=welcome?.options ?: p
    var assistantIntro by mutableStateOf(error.isEmpty() && p.showAssistantIntro())
        private set
    fun finishAssistantIntro(disable:Boolean){
        val next=p.afterAssistantIntro(disable)
        updatePrefs(next)
        assistantIntro=false
        welcome=welcome?.copy(options=next)
    }
    var assistantSpeech by mutableIntStateOf(0)
    private var spokenEvent=0
    fun sayTip(){assistantSpeech++}
    fun consumeSpeech():Boolean {
        if(spokenEvent==assistantSpeech)return false
        spokenEvent=assistantSpeech
        return true
    }
    fun speakAssistant(){
        if(displayPreferences.assistantAudible(shopping))
            sounds.speak(displayPreferences.assistantVolume)
    }
    fun stopAssistant(){sounds.stopAssistant()}
    var assistantCue by mutableStateOf<AssistantCue?>(null)
        private set
    var cueNumber by mutableIntStateOf(0)
        private set
    private var lastChime=-30000L
    fun announce(cue:AssistantCue?){
        if(cue==null || !p.showAssistant(shopping) || !p.on("Dicas automáticas"))return
        assistantCue=cue
        cueNumber++
    }
    fun clearCue(){assistantCue=null}
    fun autoSpeak(){
        val now=android.os.SystemClock.elapsedRealtime()
        if(now-lastChime>=24000L && p.showAssistant(shopping) && p.on("Dicas automáticas")){
            lastChime=now
            sayTip()
        }
    }
    fun doAssistantAction(action:AssistantAction){
        if(!p.showAssistant(shopping) || panel.isNotEmpty())return
        stopAssistant()
        clearCue()
        when(action.type){
            TipAction.ADD->{
                val lang=ctx.loadLanguage(languageCode(p.language,ctx.resources.configuration.locales[0].language))
                val suggested=identify(action.target).copy(name=lang.text(action.target))
                if(list.items.none{it.same(suggested)})review(listOf(suggested))
            }
            TipAction.EDIT->list.items.find{it.id==action.target}?.let{editItem(it)}
            TipAction.STOCK->data.pantry.find{it.id==action.target}?.let{stockEdit=it;panel="Estoque"}
            TipAction.FINISH->if(list.items.any{it.checked})panel="Concluir"
            TipAction.COLD->if(list.items.any(::cold))changeOrder()
            TipAction.NEW_ITEM->importText("")
            TipAction.PANTRY->open("Despensa")
            TipAction.BUDGET->panel="Renomear"
        }
    }
    fun confirmWelcomeLanguage(code:String){
        val guide=welcome?.takeIf{it.askLanguage} ?: return
        val confirmed=guide.confirmLanguage(code)
        updatePrefs(confirmed.options)
        if(p==confirmed.options)welcome=confirmed
    }
    fun updateWelcome(options:Preferences){
        welcome=welcome?.copy(options=options)
        if(!options.on("Sons")) sounds.stop()
        if(!options.on("ListAssistant"))stopAssistant()
    }
    fun finishWelcome(apply:Boolean){
        val guide=welcome ?: return
        val next=guide.finish(p,apply)
        if(next!=p) updatePrefs(next)
        welcome=null
    }
    var screen by mutableStateOf("Lista")
    var panel by mutableStateOf("")
    var message by mutableStateOf("")
    var celebration by mutableIntStateOf(0)
    var undo:StateData?=null
    var chefCommands by mutableStateOf(emptyList<Pair<String,Int>>())
    var draft by mutableStateOf("")
    var voiceDraft by mutableStateOf(Dictation())
    var preview by mutableStateOf(emptyList<Item>())
    var stockEdit by mutableStateOf<Stock?>(null)
    var itemEdit by mutableStateOf<Item?>(null)
    var noteEdit by mutableStateOf<Note?>(null)
    var noteOwner by mutableStateOf<Item?>(null)
    var noteCreated by mutableStateOf("")
    var editPreview=false
    var query by mutableStateOf("")
    var shopping by mutableStateOf(false)
    var filter by mutableStateOf("Todos")
    var temperature by mutableStateOf<Int?>(null)
    var rain by mutableStateOf(false)
    var forecast by mutableStateOf("")
    var scanStock by mutableStateOf(false)
    var scanCode by mutableStateOf("")
    var shake by mutableIntStateOf(0)
    var focusList by mutableStateOf<Shopping?>(null)
    fun save(new:StateData,msg:String="",revert:Boolean=false){
        if(error.isNotBlank())return
        val output=runCatching{file.startWrite()}.getOrElse{message="Não foi possível salvar.";return}
        try {
            output.write(new.encode().toByteArray())
            file.finishWrite(output)
            val before=data
            undo=if(revert)before else null
            data=new
            message=msg
            if(before.current!=new.current || before.pantry!=new.pantry || before.preferences!=new.preferences)clearCue()
            if(!shopping && new.preferences.showAssistant(false) && new.preferences.on("Dicas automáticas")){
                val reaction=when {
                    screen=="Despensa" && before.pantry!=new.pantry -> pantryCue(new)
                    else -> assistantReaction(before,new,shopping)
                }
                announce(reaction)
            }
        }catch(e:Exception){
            file.failWrite(output)
            message="Não foi possível salvar."
        }
    }
    fun updatePrefs(new:Preferences){
        save(data.copy(preferences=new))
        if(!p.on("Sons"))sounds.stop()
        if(!p.on("ListAssistant") || !p.on("Dicas automáticas"))stopAssistant()
        else sounds.volume(p.assistantVolume)
    }
    private val navigation=Navigation()
    private var parentPanel=""
    private fun place()=Place(screen,panel,query,shopping,filter)
    fun back(){
        when {
            panel=="Item" && editPreview -> panel="Revisar"
            panel=="Post-it" && parentPanel=="Item" -> {itemEdit=list.items.find{it.id==noteOwner?.id};panel="Item";parentPanel=""}
            panel=="Estoque" && parentPanel=="Código" -> {panel="Código";parentPanel=""}
            panel=="Renomear" -> panel="Menu"
            panel=="Clima" -> {
                panel=""
                if(temperature!=null && p.on("CubeSmart")){
                    val weather=assistantTips(data,temperature,rain).firstOrNull{it.title=="Clima"}
                    if(weather!=null)announce(AssistantCue(weather,assistantAction(weather,data,"Lista")))
                }
            }
            panel=="Item" && parentPanel in listOf("Importar","Menu") -> {panel=parentPanel;parentPanel=""}
            panel=="Revisar" && parentPanel=="Importar" -> {panel="Importar";parentPanel=""}
            panel!="" -> {panel="";parentPanel="";shared=null}
            screen!="Lista" -> {
                val prev=navigation.previous()
                screen=prev.screen;panel=prev.panel;query=prev.query;shopping=prev.shopping;filter=prev.filter
                message="";undo=null
            }
            query!="" -> query=""
            shopping -> setShoppingMode(false)
        }
    }
    fun setShoppingMode(value:Boolean){
        if(value){stopAssistant();clearCue()}
        panel="";query="";filter="Todos";shopping=value
    }
    fun open(which:String){
        if(assistantCue?.page!=which)clearCue()
        if(which=="Despensa" && !shopping)announce(pantryCue(data))
        if(which=="Voz" && screen!="Voz")voiceDraft=Dictation()
        navigation.move(place(),which)
        if(which!=screen){message="";undo=null}
        parentPanel=""
        panel=""
        query=""
        screen=which
        filter="Todos"
        shopping=false
    }
    fun choose(id:String){
        save(data.copy(active=id))
        open("Lista")
    }
    var shared by mutableStateOf<Shopping?>(null)
    fun receiveText(text:String){
        val imported=parseSharedList(text)
        if(imported==null)importText(text)
        else{
            shared=imported
            parentPanel=""
            preview=imported.items
            panel="Revisar"
        }
    }
    fun importText(s:String){
        shared=null
        parentPanel=""
        draft=s
        panel="Importar"
    }
    fun review(items:List<Item>){
        shared=null
        parentPanel=panel
        preview=colorizeNotes(list.items+items,list.items).drop(list.items.size)
        panel="Revisar"
    }
    fun editItem(item:Item?,pre:Boolean=false){
        if(!pre)parentPanel=panel
        itemEdit=item
        editPreview=pre
        panel="Item"
    }
    fun putItem(item:Item){
        if(editPreview){
            val changed=preview.map{if(it.id==item.id)item else it}
            val previous=if(shared==null)list.items else emptyList()
            preview=colorizeNotes(previous+changed,previous+preview).drop(previous.size)
            panel="Revisar"
            return
        }
        val found=list.items.any{it.id==item.id}
        val updated=if(found) list.items.map{if(it.id==item.id)item else it} else list.items+item
        val catalog=if(item.code.isEmpty())data.catalog else data.catalog+(item.code to item)
        save(data.edit(list.copy(items=updated)).copy(catalog=catalog),if(found)"Item atualizado" else "Item adicionado",true)
        if(screen=="Lista"){panel="";parentPanel=""}else open("Lista")
    }
    fun changeItem(item:Item,msg:String="")=save(data.edit(list.copy(items=list.items.map{if(it.id==item.id)item else it})),msg,msg.isNotEmpty())
    fun newStock(item:Item?=null){
        parentPanel=panel
        stockEdit=item?.let{Stock(it.copy(id=uid(),checked=false),minimum=0.0,place=if(cold(it))"Geladeira" else "Despensa")}
        panel="Estoque"
    }
    fun note(item:Item,n:Note?=null){
        parentPanel=panel
        noteEdit=n
        noteOwner=item
        panel="Post-it"
    }
}
