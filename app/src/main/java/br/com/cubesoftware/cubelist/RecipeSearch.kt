package br.com.cubesoftware.cubelist

import kotlinx.coroutines.*
data class RecipeSearchResult(val originals:List<Recipe>,val titles:List<String>,val modelReady:Boolean)
suspend fun RecipeTranslator.searchRecipes(query:String,onStatus:(String)->Unit):RecipeSearchResult{
    val search=if(code=="pt")recipeQuery(query) else query.trim()
    val words=query.trim().removePrefix("receita de ").removePrefix("receita ")
    suspend fun querySource(q:String)=withContext(Dispatchers.IO){findRecipes(q)}
    onStatus("Buscando receitas…")
    val direct=querySource(search)
    if(code=="en")return RecipeSearchResult(direct,direct.map{it.name},true)
    onStatus("Preparando tradução…")
    val ready=tryPrepare()
    val hits=if(direct.isNotEmpty() || !ready || !tryPrepare(true))direct else {
        val translated=tryWords(words,true)?.let(::key)
        if(translated.isNullOrEmpty() || translated==search)direct else querySource(translated)
    }
    onStatus("Traduzindo os títulos…")
    val titles=hits.map{if(ready)tryWords(it.name)?:it.name else it.name}
    return RecipeSearchResult(hits,titles,ready)
}
