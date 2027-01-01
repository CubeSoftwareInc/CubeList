package br.com.cubesoftware.cubelist

data class Recipe(val name:String,val portions:Int,val ingredients:List<Item>,val source:String="",val instructions:String="",val translated:Boolean=false,val googleTranslated:Boolean=false) {
    fun forPeople(count:Int) = ingredients.map{
        val scaled=it.qty*count/portions
        it.copy(id=uid(),recipe=name,googleTranslated=googleTranslated,qty=if(source.isBlank() && it.unit in listOf("un.","dente","lata","cx.")) kotlin.math.ceil(scaled) else scaled)
    }
}
private fun ingredient(name:String,qty:Double,unit:String,tip:String="",color:Int=0)=identify(name).copy(qty=qty,unit=unit).addNote(tip,color)
val recipes=listOf(
    Recipe("Lasanha de carne moída",4,listOf(
        ingredient("Massa de lasanha",250.0,"g","Confira se a massa precisa de pré-cozimento."),
        ingredient("Carne moída",500.0,"g"),ingredient("Molho de tomate",500.0,"g"),
        ingredient("Muçarela",300.0,"g","Reserve uma parte para gratinar.",0),
        ingredient("Presunto",200.0,"g"),ingredient("Cebola",1.0,"un."),ingredient("Alho",2.0,"dente"),
        ingredient("Sal",1.0,"un.","A gosto",2))),
    Recipe("Sorvete de morango",4,listOf(
        ingredient("Morango",400.0,"g","Prefira morangos maduros. Seque antes de congelar.",1),
        ingredient("Leite condensado",395.0,"g"),
        ingredient("Creme de leite",200.0,"g","Deixe gelar antes de bater.",3))),
    Recipe("Brigadeiro",4,listOf(ingredient("Leite condensado",395.0,"g"),ingredient("Chocolate",40.0,"g"),
        ingredient("Manteiga",15.0,"g","Use um pouco para untar as mãos."))),
    Recipe("Panqueca",4,listOf(ingredient("Leite",250.0,"ml"),ingredient("Ovos",2.0,"un."),ingredient("Farinha de trigo",150.0,"g"))))
fun recipeFor(s:String)=recipes.find{key(it.name).contains(key(s))||key(s).contains(key(it.name))}

