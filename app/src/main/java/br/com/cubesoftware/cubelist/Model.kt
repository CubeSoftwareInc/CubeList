package br.com.cubesoftware.cubelist

import java.util.UUID
import java.time.LocalDate
import java.math.BigDecimal
import java.math.RoundingMode
import org.json.JSONArray
import org.json.JSONObject

fun uid() = UUID.randomUUID().toString()
fun key(s:String) = java.text.Normalizer.normalize(s.lowercase().trim(), java.text.Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"),"").replace(Regex("\\s+")," ")
fun String.title() = trim().replaceFirstChar { it.titlecase() }
fun num(x: Double) = BigDecimal.valueOf(x).setScale(3,RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.',',')
fun amount(x:Double,unit:String) = "${num(x)} $unit"
fun readQty(s:String):Double? = s.trim().map{if(it.isDigit())it.digitToInt().digitToChar() else it}.joinToString("").replace('٫','.').replace(',','.').toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..9999999.0 }
fun money(x:Double) = "R$ %.2f".format(java.util.Locale.forLanguageTag("pt-BR"),x)
val paperColors = listOf(0xFFFFE395,0xFFF5C2D1,0xFFBFE1BD,0xFFBEDFF9,0xFFD9C9F4,0xFFFFCBA7,0xFFFFFCF1)
val defaultBar = listOf("Listas","Despensa","Voz","Colar","Scanner")
val allBar = defaultBar + listOf("Ajustes","Receitas","Buscar","Novo item","Mural","Compras")
val units = listOf("un.","kg","g","L","ml","pct.","cx.","lata","pote","dente","maço","garrafa","dz.")
data class Note(val text:String, val color:Int=0, val w:Int=184, val h:Int=72, val tilt:Int=-2,
    val font:Int=14, val pin:String="Fita",val id:String=uid(),val manualColor:Boolean=false)
data class Item(val name:String, val qty:Double=1.0, val unit:String="un.",val cat:String="Outros",
    val sub:String="",val notes:List<Note> = emptyList(),val checked:Boolean=false,
    val price:Double=0.0, val code:String="",val recipe:String="",val id:String=uid(),val googleTranslated:Boolean=false) {
    fun same(other:Item) = key(name)==key(other.name) && (code.isEmpty() || other.code.isEmpty() || code==other.code)
    fun addNote(s:String,color:Int=0) = if(s.isBlank())this else copy(notes=notes+Note(s.trim(),color))
}
data class Shopping(val name:String, val items:List<Item> = emptyList(),val budget:Double=0.0, val id:String=uid(),val defaultTitle:Boolean=false)
data class Stock(val item:Item, val minimum:Double=1.0, val target:Double=2.0, val place:String="Despensa",
    val expiry:String="",val days:Int=3,val auto:Boolean=false, val id:String=uid()){
    val low get() = item.qty<=minimum
    fun daysLeft(today: LocalDate = LocalDate.now()) = runCatching { LocalDate.parse(expiry).toEpochDay()-today.toEpochDay() }.getOrNull()
    fun warning(today:LocalDate=LocalDate.now()):String? = daysLeft(today)?.let { when {
        item.qty<=0 -> null
        it<0 -> "Vencido"
        it==0L -> "Vence hoje"
        it<=days -> "Vence em $it dias"
        else -> null
    } }
    fun suggestion() = item.copy(id=uid(),qty=(target-item.qty).coerceAtLeast(0.0),checked=false,price=0.0)
}
data class Preferences(val off: Set<String> = setOf("Notificações","Rótulos"),val bar: List<String> = defaultBar,
    val theme:String="Papel",val style:String="Flutuante",val city:String="",val intensity:Int=60,
    val paper:Int=0, val paperWidth:Int=184,val paperHeight:Int=72, val welcomeSeen:Boolean=false,
    val assistantSeen:Boolean=false,val assistantSize:Int=80,val assistantVolume:Int=60,val language:String="auto",val languageConfirmed:Boolean=false) {
    fun on(feature:String) = feature !in off
    fun showChecklist(shopping:Boolean)=shopping || on("Checklist")
    fun toggled(feature:String) = copy(off=if(on(feature))off+feature else off-feature)
}
data class StateData(val lists:List<Shopping> = listOf(Shopping("Supermercado",defaultTitle=true)), val active:String=lists.first().id,
    val pantry:List<Stock> = emptyList(),val preferences:Preferences=Preferences(),
    val catalog:Map<String,Item> = emptyMap(),val next:String=lists.first().id, val history:List<Shopping> = emptyList()) {
    val current get() = lists.first{it.id==active}
    fun edit(list:Shopping) = copy(lists=lists.map{old->
        if(old.id!=list.id)old else list.copy(items=colorizeNotes(list.items,old.items))
    })
    fun add(items:List<Item>, dest:String=active) = edit(lists.first{it.id==dest}.let{it.copy(items=it.items+items)})
    fun restock(s:Stock):StateData {
        val list=lists.first{it.id==next}
        val item=s.suggestion()
        if(item.qty<=0 || list.items.any{!it.checked && it.same(item)}) return this
        return add(listOf(item), next)
    }
    fun saveStock(s:Stock):StateData {
        val result=copy(pantry=pantry.filterNot{it.id==s.id}+s,
            catalog=if(s.item.code.isBlank())catalog else catalog+(s.item.code to s.item))
        return if(s.auto && s.low)result.restock(s) else result
    }
}
fun factor(u:String) = when(u) { "kg","L"->1000.0; "dz." ->12.0; else->1.0 }
fun compatible(a:String,b:String) = a==b || setOf(a,b) in listOf(setOf("kg","g"),setOf("L","ml"),setOf("dz.","un."))
fun StateData.missing(products:List<Item>,today:LocalDate=LocalDate.now()):List<Item> {
    val avail=pantry.map{if((it.daysLeft(today)?:0)<0)0.0 else it.item.qty*factor(it.item.unit)}.toMutableList()
    return products.mapNotNull{p->
        var need=p.qty*factor(p.unit)
        pantry.forEachIndexed { i, s->
            if(p.same(s.item) && compatible(p.unit,s.item.unit)){
                val used=minOf(need,avail[i]); avail[i]-=used; need-=used
            }
        }
        if(need<0.00001)null else p.copy(qty=need/factor(p.unit))
    }
}
fun StateData.finish(toPantry:Boolean):StateData {
    val completed=current.items.filter{it.checked}
    if(completed.isEmpty())return this
    var d=edit(current.copy(items=current.items.filterNot{it.checked})).copy(history=(listOf(current.copy(items=completed))+history).take(100))
    if(toPantry)completed.forEach{ p->
        val s=d.pantry.find{it.item.same(p) && compatible(it.item.unit,p.unit) && it.expiry.isEmpty()}
        d=d.saveStock(if(s==null)Stock(p.copy(id=uid(),checked=false),target=maxOf(2.0,p.qty),minimum=0.0,
            place=if(cold(p))"Geladeira" else "Despensa") else s.copy(item=s.item.copy(qty=s.item.qty+p.qty*factor(p.unit)/factor(s.item.unit))))
    }
    return d
}
fun cold(p:Item) = p.cat in listOf("Frios e laticínios","Açougue","Congelados","Peixaria") && !key(p.name).contains("leite uht")
fun suggestion(temp:Int?,rain:Boolean,pending:List<Item>) = buildList {
    if(pending.any(::cold))add(if(temp!=null && temp>=28) "Está fazendo $temp °C. Deixe os frios e congelados para o fim das compras." else "Deixe os refrigerados e congelados para o fim das compras.")
    if(rain)add("Há indicação de chuva. Leve um guarda-chuva.")
}.joinToString(" ")
fun asText(list:Shopping) = buildString {
    appendLine(list.name)
    list.items.groupBy{it.cat}.forEach{ (c,items)->
        appendLine("\n$c:")
        items.forEach{ appendLine("${if(it.checked)"✓" else "–"} ${it.name} · ${amount(it.qty,it.unit)}${it.notes.joinToString(""){n->" (${n.text})"}}") }
    }
}
fun JSONObject.list(k:String):List<JSONObject> = optJSONArray(k)?.let{a->List(a.length()){a.getJSONObject(it)}}?:emptyList()
fun JSONObject.strings(k:String) = optJSONArray(k)?.let{a->List(a.length()){a.getString(it)}}?:emptyList()
fun j(vararg args:Pair<String,Any>) = JSONObject().apply{args.forEach{put(it.first,it.second)}}
fun Note.json()=j("text" to text,"c" to color,"w" to w,"h" to h,"rot" to tilt,"font" to font,"pin" to pin,"id" to id,"manualColor" to manualColor)
fun JSONObject.note()=Note(getString("text"),getInt("c"),getInt("w"),getInt("h"),getInt("rot"),getInt("font"),getString("pin"),getString("id"),optBoolean("manualColor",false))
fun Item.json() = j("name" to name,"qty" to qty,"unit" to unit,"cat" to cat,"sub" to sub,"notes" to JSONArray(notes.map{it.json()}),
    "checked" to checked,"price" to price,"code" to code,"recipe" to recipe,"id" to id,"googleTranslated" to googleTranslated)
fun JSONObject.item()=Item(getString("name"),getDouble("qty"),getString("unit"),getString("cat"),getString("sub"),
    list("notes").map{it.note()},getBoolean("checked"),getDouble("price"),getString("code"),getString("recipe"),getString("id"),optBoolean("googleTranslated",false))
fun Shopping.json()=j("defaultTitle" to defaultTitle,"name" to name,"items" to JSONArray(items.map{it.json()}),"budget" to budget,"id" to id)
fun JSONObject.shopping()=Shopping(getString("name"),list("items").map{it.item()},getDouble("budget"),getString("id"),optBoolean("defaultTitle",false))
fun StateData.encode():String {
    val p=preferences
    return j("version" to 1,"active" to active,"next" to next,"lists" to JSONArray(lists.map{it.json()}),
        "history" to JSONArray(history.map{it.json()}),"catalog" to JSONArray(catalog.values.map{it.json()}),
        "pantry" to JSONArray(pantry.map{j("item" to it.item.json(),"min" to it.minimum,"target" to it.target,
            "place" to it.place,"expiry" to it.expiry,"days" to it.days,"auto" to it.auto,"id" to it.id)}),
        "preferences" to j("off" to JSONArray(p.off),"bar" to JSONArray(p.bar),"theme" to p.theme,"style" to p.style,
            "city" to p.city,"intensity" to p.intensity,"paper" to p.paper,"w" to p.paperWidth,"h" to p.paperHeight,"welcomeSeen" to p.welcomeSeen,
            "assistantSeen" to p.assistantSeen,"assistantSize" to p.assistantSize,"assistantVolume" to p.assistantVolume,"language" to p.language,"languageConfirmed" to p.languageConfirmed)).toString()
}
fun decode(text:String):StateData {
    val o=JSONObject(text)
    require(o.getInt("version")==1)
    val p=o.getJSONObject("preferences")
    val result=StateData(o.list("lists").map{it.shopping()},o.getString("active"),o.list("pantry").map {
        Stock(it.getJSONObject("item").item(),it.getDouble("min"),it.getDouble("target"),it.getString("place"),
            it.getString("expiry"),it.getInt("days"),it.getBoolean("auto"),it.getString("id"))
    },Preferences(p.strings("off").toSet(),p.strings("bar"),p.getString("theme"),p.getString("style"),p.getString("city"),
        p.getInt("intensity"),p.getInt("paper"),p.getInt("w"),p.getInt("h"),p.optBoolean("welcomeSeen",false),
        p.optBoolean("assistantSeen",false),p.optInt("assistantSize",80).coerceIn(48,112),
        p.optInt("assistantVolume",60).coerceIn(0,100),p.optString("language","auto").takeIf{it in languages}?:"auto",
        p.optBoolean("languageConfirmed",p.optBoolean("welcomeSeen",false))),o.list("catalog").map{it.item()}.associateBy{it.code},
        o.getString("next"),o.list("history").map{it.shopping()})
    require(result.lists.any{it.id==result.active} && result.lists.any{it.id==result.next})
    return result
}

// Formato compartilhado pela alpha 1. Não tratar um texto genérico como lista salva.
fun parseSharedList(text:String):Shopping?{
    val lines=text.lines().map{it.trim()}.filter{it.isNotEmpty()}
    if(lines.size<3 || !lines[1].endsWith(":"))return null
    val row=Regex("""^([✓–])\s+(.+?)\s+·\s+(\d+(?:[,.]\d+)?)\s+(\S+)(?:\s+(\(.*\)))?$""")
    val parsed=mutableListOf<Item>()
    var category=""
    for(line in lines.drop(1)){
        if(line.endsWith(":") && !line.startsWith("–") && !line.startsWith("✓")){
            category=line.dropLast(1).trim()
            continue
        }
        val m=row.matchEntire(line)?:return null
        val (mark,name,count,unit,note)=m.destructured
        if(category.isBlank() || unit !in units || name.isBlank())return null
        val qty=readQty(count)?.takeIf{it>0}?:return null
        val notes=if(note.isBlank())emptyList()else note.drop(1).dropLast(1).split(") (").map{Note(it)}
        val guessed=identify(name)
        parsed+=Item(name,qty,unit,category,if(category==guessed.cat)guessed.sub else "",notes,mark=="✓")
    }
    return if(parsed.isEmpty())null else Shopping(lines.first().take(70),colorizeNotes(parsed))
}
