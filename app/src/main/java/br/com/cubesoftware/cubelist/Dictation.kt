package br.com.cubesoftware.cubelist

/** O texto parcial é provisório: cada atualização substitui o trecho atual, não a lista. */
enum class VoicePhase { IDLE, STARTING, READY, LISTENING, PROCESSING }
data class Dictation(
    val saved:String="",
    val partial:String="",
    val beforeLast:String="",
    val choices:List<String> = emptyList(),
    val phase:VoicePhase=VoicePhase.IDLE
){
    val active get()=phase!=VoicePhase.IDLE
    val text get()=joinSpeech(saved,partial)
    fun start()=copy(phase=VoicePhase.STARTING,partial="",beforeLast=saved,choices=emptyList())
    fun heard(value:String)=if(!active || value.isBlank())this else copy(
        partial=value.trim().take(32000),phase=if(phase==VoicePhase.PROCESSING)phase else VoicePhase.LISTENING)
    fun finish(results:List<String>,portuguese:Boolean=true):Dictation{
        if(!active)return this
        val options=if(portuguese)voiceChoices(results) else results.map{it.trim().take(32000)}.filter{it.isNotBlank()}.distinct().take(5)
        val segment=options.firstOrNull()?:partial
        return copy(saved=joinSpeech(saved,segment),partial="",choices=options,
            beforeLast=saved,phase=VoicePhase.IDLE)
    }
    fun pick(value:String)=if(value in choices)copy(saved=joinSpeech(beforeLast,value))else this
    fun edit(value:String)=Dictation(saved=value.take(32000))
    fun cancel()=copy(phase=VoicePhase.IDLE,partial="",choices=emptyList())
}
fun joinSpeech(previous:String,current:String):String =
    listOf(previous.trimEnd(),current.trim()).filter{it.isNotBlank()}.joinToString("\n").take(32000)

// O Android entrega as hipóteses em ordem. Só corrigir se a primeira contiver um
// produto desconhecido e outra leitura reconhecer o mesmo número de produtos.
fun voiceChoices(candidates:List<String>):List<String>{
    val options=candidates.map{it.trim().take(32000)}.filter{it.isNotBlank()}.distinctBy(::key).take(5)
    if(options.size<2)return options
    val first=parseList(options.first())
    if(first.isEmpty() || first.none{it.cat=="Outros"} || parseRecipeCommand(options.first()).isNotEmpty())return options
    val better=options.drop(1).firstOrNull{alt->
        val items=parseList(alt)
        items.size==first.size && items.none{it.cat=="Outros"} &&
            items.map{it.qty to it.unit}==first.map{it.qty to it.unit}
    }?:return options
    return listOf(better)+options.filterNot{it==better}
}

fun speechProducts(text:String,organized:Boolean):List<Item>{
    if(!organized)return parseList(text,InputMode.SIMPLE)
    val clean=text
        .replace(Regex("""(?iu)\b(?:coloque|coloca|bota|adicione|adiciona|anote|anota|inclui|inclua|insira|insere)\s+(?:(?:a[ií]|pra mim|para mim)\s+)?(?:na (?:minha )?lista(?: de compras)?\s*)?""")," ")
        .replace(Regex("""(?iu)\b(?:eu (?:preciso|quero)|quero que voc[eê]|vou levar|tem que comprar|eu gostaria de|tamb[eé]m quero|e depois|depois|por favor|no mercado|na lista|para a lista|pra lista)\b""")," ")
        .replace(Regex("""(?iu)\b(\d+)\s+(?:ponto|v[ií]rgula)\s+(\d+)\b"""),"$1,$2")
        .replace(Regex("""(?iu)\b(um|uma|dois|duas|tr[eê]s|quatro|cinco)\s+v[ií]rgula\s+cinco\b"""),"$1 e meio")
        .replace(Regex("""(?iu)\b(um|uma|dois|duas|tr[eê]s|quatro|cinco)\s+e\s+meio\s+(quilos?|kilos?|litros?|kg|l)\b"""),"$1 $2 e meio")
        .replace(Regex("""(?iu)\b(?:v[ií]rgula|pr[oó]ximo item|ponto e v[ií]rgula|nova linha)\b"""),"\n")
        .replace(Regex("""(?iu)\b(?:duzentos|duzentas)\s+(?:gramas?|g)\b"""),"200 g")
        .replace(Regex("""(?iu)\b(?:trezentos|trezentas)\s+(?:gramas?|g)\b"""),"300 g")
        .replace(Regex("""(?iu)\b(?:quinhentos|quinhentas)\s+(?:gramas?|g)\b"""),"500 g")
        .replace(Regex("""(?iu)\b(?:cem|cento)\s+(?:gramas?|g)\b"""),"100 g")
        .replace(Regex("""(?iu)\b(?:meio|meia)\s+(?:quilo|kilo|kg)\s+de\b"""),"0,5 kg de")
        .replace(Regex("""(?iu)(?<!\p{L})(?:i p[eê]|i p e|ip[eê]|y p[eê])(?!\p{L})"""),"Ypê")
        .replace(Regex("""(?iu)\b(?:ita lac|ita lack|it[aá] laque)\b"""),"Italac")
        .replace(Regex("""(?iu)\s+[.!?]+\s*|(?<!\d)[.!?]+(?=\s|$)"""),"\n")
    return parseList(clean)
}
