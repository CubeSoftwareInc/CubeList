package br.com.cubesoftware.cubelist

/** Termos culinários brasileiros que a tradução literal costuma confundir. */
private val culinary=mapOf(
    "milk" to "leite", "whole milk" to "leite integral", "beef" to "carne bovina",
    "minced beef" to "carne moída", "ground beef" to "carne moída", "chicken" to "frango",
    "chicken breast" to "peito de frango", "chicken breasts" to "peito de frango",
    "cheese" to "queijo", "mozzarella" to "muçarela", "onion" to "cebola", "onions" to "cebola",
    "garlic" to "alho", "garlic clove" to "alho", "garlic cloves" to "alho",
    "butter" to "manteiga", "sugar" to "açúcar", "eggs" to "ovos", "egg" to "ovo",
    "salt" to "sal", "pepper" to "pimenta", "olive oil" to "azeite",
    "tomatoes" to "tomate", "tomato" to "tomate", "tomato puree" to "purê de tomate",
    "flour" to "farinha de trigo", "plain flour" to "farinha de trigo", "all-purpose flour" to "farinha de trigo",
    "baking powder" to "fermento químico", "baking soda" to "bicarbonato de sódio",
    "strawberries" to "morango", "heavy cream" to "creme de leite fresco",
    "double cream" to "creme de leite fresco", "lemon" to "limão-siciliano", "lime" to "limão",
    "carrots" to "cenoura", "potatoes" to "batata", "rice" to "arroz", "water" to "água",
    "chicken stock" to "caldo de frango", "beef stock" to "caldo de carne",
    "spring onions" to "cebolinha", "coriander" to "coentro", "parsley" to "salsinha",
    "aubergine" to "berinjela", "courgette" to "abobrinha", "bell pepper" to "pimentão",
    "black pepper" to "pimenta-do-reino", "caster sugar" to "açúcar refinado", "icing sugar" to "açúcar de confeiteiro",
    "cornflour" to "amido de milho", "cornstarch" to "amido de milho", "coconut milk" to "leite de coco",
    "condensed milk" to "leite condensado", "tomato paste" to "extrato de tomate",
    "tomato sauce" to "molho de tomate", "vegetable oil" to "óleo vegetal",
    "soy sauce" to "molho de soja", "red pepper" to "pimentão vermelho"
)
data class RecipeMeasure(val text:String,val quantity:Double=1.0,val unit:String="un.",val recognized:Boolean=false)
private val measures=mapOf("tsp" to "colher de chá","teaspoon" to "colher de chá","teaspoons" to "colheres de chá",
    "tbsp" to "colher de sopa","tablespoon" to "colher de sopa","tablespoons" to "colheres de sopa",
    "cup" to "xícara","cups" to "xícaras","pinch" to "pitada","cloves" to "dentes","clove" to "dente")
fun recipeMeasure(input:String):RecipeMeasure? {
    val text=input.trim()
    val normalized=key(text).replace("½","1/2").replace("¼","1/4").replace("¾","3/4")
    if(normalized=="to taste")return RecipeMeasure("A gosto")
    if(normalized in listOf("as needed","to serve","for garnish"))return RecipeMeasure(when(normalized){
        "to serve"->"Para servir";"for garnish"->"Para decorar";else->"Quanto baste"
    })
    val m=Regex("""^(\d+(?:[,.]\d+)?|\d+/\d+)\s*([a-z]*)\.?$""").matchEntire(normalized) ?:return null
    val (raw,unit)=m.destructured
    val value=if('/' in raw)raw.substringBefore('/').toDouble()/raw.substringAfter('/').toDouble() else readQty(raw)?:return null
    if(!value.isFinite() || value<=0 || value>9999999.0)return null
    val standard=when(unit){
        "g","gram","grams","gr"->"g"
        "kg","kilogram","kilograms"->"kg"
        "ml","millilitres","milliliters"->"ml"
        "l","litre","litres","liter","liters"->"L"
        "clove","cloves"->"dente"
        ""->"un."
        else->null
    }
    if(standard!=null)return RecipeMeasure(if(unit.isEmpty())raw else "$raw "+(measures[unit]?:standard),value,standard,true)
    val label=measures[unit]?:return null
    return RecipeMeasure("$raw $label")
}

data class TranslatedRecipe(val recipe:Recipe,val partial:Boolean)
typealias TranslateText=suspend (String)->String?

/** Mantém os IDs, a ordem e a fonte. As notas são traduzidas a partir do texto original. */
suspend fun translateRecipe(original:Recipe,language:Language=Language("pt"),translate:TranslateText):TranslatedRecipe{
    if(original.source.isBlank() || original.translated)return TranslatedRecipe(original,false)
    var partial=false
    var usedGoogle=false
    suspend fun words(value:String):String {
        if(value.isBlank())return value
        val result=translate(value)?.trim()
        if(result.isNullOrBlank()){
            partial=true
            return value
        }
        if(result!=value)usedGoogle=true
        return result
    }
    val title=words(original.name)
    val digits=Regex("""\d+(?:[,.]\d+)?""")
    suspend fun measureText(raw:String):String {
        val translated=words(raw)
        if(digits.findAll(raw).map{it.value}.toList()!=digits.findAll(translated).map{it.value}.toList()){
            partial=true
            return raw
        }
        return translated
    }
    val ingredients=original.ingredients.map{item->
        val name=(if(language.code=="pt")culinary[key(item.name)]?:words(item.name) else words(item.name)).title()
        val product=language.identifyLocalized(name)
        val raw=item.notes.firstOrNull()?.text.orEmpty().substringAfter("Medida original: ","")
        val measure=recipeMeasure(raw)
        val notes=item.notes.mapIndexed{idx,n->
            when {
                idx==0 && raw.isNotBlank()->n.copy(text=language.text("Medida")+": "+(if(language.code=="pt")measure?.text?:measureText(raw) else measureText(raw)))
                n.text.startsWith("Dica da receita (original): ")->n.copy(text=language.text("Dica da receita")+": "+words(n.text.substringAfter(": ")))
                else->n.copy(text=language.text(n.text))
            }
        }
        item.copy(name=name,cat=product.cat,sub=product.sub,notes=notes,
            qty=measure?.quantity?:item.qty,unit=measure?.unit?:item.unit)
    }
    val instructions=original.instructions
    val lines=mutableListOf<String>()
    for(line in instructions.lines()){
        lines.add(words(line))
    }
    val final=original.copy(name=title,ingredients=ingredients,instructions=lines.joinToString("\n"),translated=true,googleTranslated=usedGoogle)
    return TranslatedRecipe(final,partial)
}
