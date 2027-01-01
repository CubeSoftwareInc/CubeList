package br.com.cubesoftware.cubelist

/** A tela, o painel sobre ela e o estado da lista formam uma única posição de navegação. */
data class Place(val screen:String="Lista",val panel:String="",val query:String="",
                 val shopping:Boolean=false,val filter:String="Todos")
class Navigation {
    private val history=mutableListOf<Place>()
    fun move(from:Place,to:String){
        if(to=="Lista")history.clear()
        else if(from.screen!=to){
            val index=history.indexOfLast{it.screen==to}
            if(index>=0)history.subList(index,history.size).clear()
            else history.add(from)
        }
    }
    fun previous()=history.removeLastOrNull()?:Place()
}
