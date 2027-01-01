package br.com.cubesoftware.cubelist

import java.util.Locale

val languages = linkedMapOf(
    "auto" to "Idioma do sistema", "pt" to "Português (Brasil)", "en" to "English",
    "zh" to "简体中文", "hi" to "हिन्दी", "es" to "Español", "fr" to "Français",
    "ar" to "العربية", "bn" to "বাংলা", "ru" to "Русский", "ur" to "اردو"
)

fun languageCode(pref:String,device:String):String {
    val tag=if(pref=="auto")device else pref
    return tag.substringBefore('-').lowercase().takeIf{it!="auto" && it in languages} ?: "pt"
}
fun speechTag(code:String)=when(code){
    "zh"->"zh-CN"; "hi"->"hi-IN"; "bn"->"bn-BD"; "ur"->"ur-PK"; "ar"->"ar-SA"
    "ru"->"ru-RU"; "fr"->"fr-FR"; "es"->"es-ES"; "en"->"en-US"; else->"pt-BR"
}

class Language(val code:String, rows:List<String> = emptyList()){
    val rtl = code=="ar" || code=="ur"
    val locale=Locale.forLanguageTag(speechTag(code))
    private val phrases = rows.filter{it.isNotBlank() && !it.startsWith("//")}.associate{row->
        val (key,value)=row.split('\t',limit=2)
        key to value.replace("\\n","\n")
    }
    private val templates = phrases.filterKeys{'#' in it}.entries
        .sortedByDescending{it.key.length}.map{(k,v)->
        val parts=k.split('#')
        val pattern=parts.joinToString("(.+?)"){Regex.escape(it)}
        Regex(pattern,RegexOption.DOT_MATCHES_ALL) to v
    }
    fun text(input:String):String {
        if(code=="pt" || input.isBlank())return input
        phrases[input]?.let{return it}
        if(input.startsWith("  "))return "  "+text(input.trimStart())
        for((pattern,translation) in templates){
            val m=pattern.matchEntire(input)?:continue
            var index=0
            return translation.replace(Regex("#")){m.groupValues[++index]}
        }
        return input
    }
    fun help(topic:String):String = phrases["@"+topic] ?: helpTopics[topic] ?: text(topic)
    fun unit(value:String)=if(value in units)text(value) else value
    fun amount(qty:Double,unit:String):String {
        val digits=num(qty).let{if(code in setOf("en","hi","zh","bn","ur"))it.replace(',','.') else it}
        return digits+" "+unit(unit)
    }
    fun helpSearch(query:String):Map<String,Map<String,String>>{
        val terms=key(query).split(' ').filter{it.isNotEmpty()}
        return helpGroups.mapValues{(group,topics)->
            topics.filter{(title,description)->
                val combined=key("${text(group)} ${text(title)} ${help(title)} $title $description")
                terms.all{it in combined}
            }
        }.filterValues{it.isNotEmpty()}
    }
}

fun Language.listName(list:Shopping)=if(list.defaultTitle)text("Supermercado")else list.name

fun Language.identifyLocalized(name:String):Item {
    if(code=="pt")return identify(name)
    val known=recipes.asSequence().flatMap{it.ingredients.asSequence()}.firstOrNull{key(text(it.name))==key(name)}
    return if(known!=null) Item(name,cat=known.cat,sub=known.sub) else Item(name)
}

fun Language.localRecipe(recipe:Recipe):Recipe {
    if(code=="pt" || recipe.source.isNotBlank())return recipe
    return recipe.copy(name=text(recipe.name),ingredients=recipe.ingredients.map{item->
        item.copy(name=text(item.name),notes=item.notes.map{it.copy(text=text(it.text))})
    })
}

private val conjunctions=mapOf("en" to "and","es" to "y","fr" to "et","hi" to "और","ar" to "و",
    "ru" to "и","ur" to "اور","bn" to "ও","zh" to "和")
private val numbers=mapOf(
    "en" to "one two three four five six seven eight nine ten",
    "es" to "uno dos tres cuatro cinco seis siete ocho nueve diez",
    "fr" to "un deux trois quatre cinq six sept huit neuf dix",
    "ru" to "один два три четыре пять шесть семь восемь девять десять",
    "hi" to "एक दो तीन चार पांच छह सात आठ नौ दस",
    "ar" to "واحد اثنان ثلاثة أربعة خمسة ستة سبعة ثمانية تسعة عشرة",
    "ur" to "ایک دو تین چار پانچ چھ سات آٹھ نو دس",
    "bn" to "এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ",
    "zh" to "一 二 三 四 五 六 七 八 九 十"
)
fun Language.parseProducts(input:String,mode:InputMode):List<Item> {
    if(code=="pt")return parseList(input,mode)
    val join=conjunctions.getValue(code)
    val conjunction=if(code=="zh")join else "(?i)\\s+$join\\s+"
    val separator=Regex("[，、؛،;|\\n\\r•]|(?<!\\p{Nd}),|,(?!\\p{Nd})"+if(mode==InputMode.SMART)"|$conjunction" else "")
    val names=numbers.getValue(code).split(' ').map(::key)
    val namesToUnits=units.associateBy{key(unit(it))} + unitAliases(code)
    val known=mapOf("g" to "g","ml" to "ml","l" to "L","kg" to "kg")+namesToUnits
    val pattern=Regex("""^(\p{Nd}+(?:[.,٫]\p{Nd}+)?|\S+?)\s+(.+)$""")
    val compact=Regex("""^(\p{Nd}+(?:[.,٫]\p{Nd}+)?)(kg|ml|g|l)\s+(.+)$""",RegexOption.IGNORE_CASE)
    val cjk=Regex("""^([一二两三四五六七八九十]|\d+(?:[.,]\d+)?)\s*(公斤|千克|克|升|毫升|瓶|个|包|盒|罐|瓣|把)?\s*(\p{IsHan}.*)$""")
    var group=""
    return input.split(separator).mapNotNull{raw->
        val part=raw.trim().trimStart('—','–','•','-','*').trim()
        if(part.isBlank())return@mapNotNull null
        if(mode==InputMode.KEEP && (part.endsWith(':') || part.endsWith('：'))){
            group=part.dropLast(1).trim()
            return@mapNotNull null
        }
        if(mode==InputMode.SIMPLE)return@mapNotNull Item(part)
        val candidate=(if(code=="zh")cjk.matchEntire(part)?.let{m->m.groupValues.drop(1).filter{it.isNotEmpty()}.joinToString(" ")}?:part else part).let{value->
            compact.matchEntire(value)?.groupValues?.drop(1)?.joinToString(" ") ?: value
        }
        val match=pattern.matchEntire(candidate)
        val number=match?.groupValues?.get(1).orEmpty()
        val index=names.indexOf(key(number))
        val qty=readQty(number)
            ?:if(index>=0)(index+1).toDouble() else if(code=="zh" && number=="两")2.0 else null
        val tail=match?.groupValues?.get(2).orEmpty().trim()
        val word=tail.substringBefore(" ")
        val unit=known[key(word)]?:when(word){"公斤","千克"->"kg";"升"->"L";"毫升"->"ml";"克"->"g";else->null}
        val name=if(unit!=null && tail!=word) tail.substringAfter(" ").trim().let{
            if(code in setOf("es","fr"))it.removePrefix("de ").removePrefix("d’") else it
        } else tail
        val item=if(qty!=null && qty>0 && name.isNotBlank())identifyLocalized(name).copy(qty=qty,unit=unit?:"un.")else identifyLocalized(part)
        if(group.isBlank())item else item.copy(cat=group)
    }
}

fun Language.missing(data:StateData,items:List<Item>):List<Item> {
    if(code=="pt")return data.missing(items)
    val names=recipes.flatMap{it.ingredients}.associate{key(it.name) to key(text(it.name))}
    val stock=data.pantry.map{s->
        val translated=names[key(s.item.name)]?:return@map s
        s.copy(item=s.item.copy(name=translated))
    }
    return data.copy(pantry=stock).missing(items)
}
fun Language.tip(tip:AssistantTip,where:String):AssistantTip {
    if(code=="pt")return tip
    val detail=when{
        tip.title=="Combina com a lista" && tip.text.startsWith("Já tem ") -> {
            val product=tip.text.removePrefix("Já tem ").removeSuffix(" em casa?").replaceFirstChar{it.uppercase()}
            text("Já tem "+text(product)+" em casa?")
        }
        tip.title=="Clima" && " °C agora. " in tip.text -> {
            val temp=tip.text.substringBefore(" °C agora. ")
            text("$temp °C agora.")+" "+weather(tip.text.substringAfter(" °C agora. "))
        }
        tip.title=="Dica rápida" && tip.text.startsWith("Toque em “Adicionar") -> text("Toque em “Adicionar à lista” para começar!")
        tip.title=="Dica rápida" -> help(when(where){
            "Importar"->"Colar texto";"Revisar"->"Revisar itens";"Item"->"Editar produto"
            "Estoque"->"Produto na despensa";"Código"->"Identificar produto";"Concluir"->"Finalizar compra"
            "Renomear"->"Editar lista e orçamento";"Lista nova"->"Nova lista";"Barra"->"Barra inferior"
            "Listas"->"Minhas listas";"Ajuda"->"Ajustes";else->where
        })
        tip.title=="Despensa" && ": " in tip.text -> {
            val status=tip.text.substringAfterLast(": ").trimEnd('.').replaceFirstChar{it.uppercase()}
            tip.text.substringBeforeLast(": ")+": "+text(status)
        }
        tip.title=="Clima" || tip.title=="Compras" -> weather(tip.text)
        tip.title in setOf("Economia","Na despensa") && "Você " in tip.text -> {
            val unit=units.firstOrNull{(" $it de ") in tip.text}
            text(if(unit==null)tip.text else tip.text.replaceFirst(" $unit de "," ${unit(unit)} de "))
        }
        else->text(tip.text)
    }
    return tip.copy(text=detail)
}
fun Language.weather(value:String):String {
    if(code=="pt")return value
    val rain="Há indicação de chuva. Leve um guarda-chuva."
    if(value.endsWith(rain) && value!=rain) return text(value.removeSuffix(rain).trim())+" "+text(rain)
    return text(value)
}
private fun unitAliases(code:String):Map<String,String> {
    val values=when(code){
        "en"->"kg:kilo,kilos,kilogram,kilograms g:gram,grams L:liter,liters,litre,litres ml:milliliters,millilitres pct.:packs,package,packages cx.:boxes garrafa:bottles lata:cans un.:pieces,pcs"
        "es"->"kg:kilo,kilos,kilogramo,kilogramos g:gramo,gramos L:litro,litros pct.:paquetes cx.:cajas garrafa:botellas un.:unidades lata:latas"
        "fr"->"kg:kilo,kilos,kilogramme,kilogrammes g:gramme,grammes L:litre,litres cx.:boîtes garrafa:bouteilles un.:unités"
        "ru"->"kg:килограмм,килограмма,килограммов g:грамм,грамма,граммов L:литр,литра,литров"
        "zh"->"kg:公斤 g:克 L:升 garrafa:瓶 un.:个"
        "hi"->"kg:किलो,किलोग्राम ml:मिलीलीटर"
        "ar"->"kg:كيلو,كيلوغرام,كجم g:غرام,جرام L:لترات,لترين ml:مليلتر"
        "ur"->"kg:کلوگرام L:لٹر"
        "bn"->"kg:কিলো,কিলোগ্রাম ml:মিলিলিটার"
        else->""
    }
    return values.split(' ').filter{':' in it}.flatMap{entry->
        entry.substringAfter(':').split(',').map{key(it) to entry.substringBefore(':')}
    }.toMap()
}

