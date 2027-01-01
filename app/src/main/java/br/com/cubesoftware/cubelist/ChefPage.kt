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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Intent
import android.net.Uri

@Composable fun App.ChefPage(){
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    var query by remember{mutableStateOf(chefCommands.firstOrNull()?.first?:"")}
    var picked by remember{mutableStateOf(chefCommands.mapNotNull{(s,count)->recipeFor(s)?.let{it to count}})}
    var results by remember{mutableStateOf<RecipeSearchResult?>(null)}
    val language=LocalLanguage.current
    val translator=remember(language){RecipeTranslator(language.code)}
    DisposableEffect(translator){onDispose{translator.close()}}
    var busyLabel by remember{mutableStateOf("")}
    var selectedOriginal by remember{mutableStateOf<Recipe?>(null)}
    var translated by remember{mutableStateOf<TranslatedRecipe?>(null)}
    var showOriginal by remember{mutableStateOf(false)}
    var translationNotice by remember{mutableStateOf("")}
    var subtract by remember{mutableStateOf(p.on("Despensa") && data.pantry.isNotEmpty())}
    var busy by remember{mutableStateOf(false)}
    var error by remember{mutableStateOf("")}
    val missing=chefCommands.filter{recipeFor(it.first)==null}
    fun find(s:String){
        if(s.isBlank() || busy)return
        busy=true;error="";results=null;translationNotice=""
        scope.launch{
            try{
                val response=translator.searchRecipes(s.trim()){busyLabel=it}
                results=response
                if(response.originals.isEmpty()){
                    error=if(response.modelReady)"Receita não encontrada."
                        else "Use Wi-Fi ou pesquise em inglês."
                }else if(!response.modelReady)error="Use Wi-Fi para baixar a tradução."
            }catch(e:kotlinx.coroutines.CancellationException){throw e}
            catch(e:Exception){error="Verifique a conexão."}
            finally{busy=false;busyLabel=""}
        }
    }
    fun select(original:Recipe){
        if(busy)return
        selectedOriginal=original
        translated=null
        showOriginal=false
        translationNotice=""
        picked=listOf(original to 1)
        busy=true
        busyLabel=if(language.code=="en")"" else "Traduzindo ingredientes e preparo…"
        scope.launch{
            try{
                val ready=translator.tryPrepare()
                val result=translateRecipe(original,language){if(ready)translator.tryWords(it)else null}
                translated=result
                picked=listOf(result.recipe to 1)
                translationNotice=when {
                    !ready -> "Use Wi-Fi para baixar a tradução."
                    result.partial -> "Tradução parcial. Confira os trechos no original."
                    else -> ""
                }
            }catch(e:kotlinx.coroutines.CancellationException){throw e}
            catch(e:Exception){translationNotice="Tradução indisponível."}
            finally{busy=false;busyLabel=""}
        }
    }
    LaunchedEffect(Unit){if(missing.size==1 && p.on("Consultas online")){query=missing.first().first;find(query)}}
    Header("Receitas")
    Scrolling{
        if(p.on("Consultas online") && picked.isEmpty()){
            Field(query,"Buscar na internet"){query=it}
            val searchButton=when{
                busy -> "Pesquisando…"
                language.code=="en" -> "Pesquisar"
                else -> "Pesquisar e traduzir com o Google"
            }
            ButtonMain(searchButton,query.isNotBlank()&&!busy){find(query)}
            Label(if(language.code=="en")"TheMealDB" else "TheMealDB · "+ui("Use Wi-Fi para baixar a tradução."))
            SoundTextButton({
                runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q="+urlPart(language.text("Receita")+ " "+query.trim()+" "+language.text("Ingredientes")))))}.onFailure{error="Navegador indisponível."}
            },enabled=query.isNotBlank()){UiText("Buscar receitas no navegador")}
            if(error.isNotBlank())Label(error)
        }
        if(busy && busyLabel.isNotBlank())Label(busyLabel,color=accent)
        if(!busy && picked.isEmpty()){
            if(missing.isNotEmpty() && !p.on("Consultas online"))Label("Não disponível offline: "+missing.joinToString{it.first})
            results?.let{found->
                if(found.originals.isNotEmpty())Heading("Resultados")
                found.originals.forEachIndexed{index,recipe->
                    val action=if(language.code=="en")"Ver ingredientes" else "Traduzir com o Google"
                    Entry(found.titles[index],Icons.Outlined.RestaurantMenu,ui(action),raw=true){select(recipe)}
                    if(found.titles[index]!=recipe.name)GoogleTranslationBadge()
                }
            }
            Heading("Disponíveis offline")
            recipes.forEach{r->Entry(r.name,Icons.Outlined.RestaurantMenu){picked=listOf(language.localRecipe(r) to r.portions)}}
        }
        if(picked.isNotEmpty() && !busy){
            if(p.on("Despensa") && data.pantry.isNotEmpty())Option("Descontar o que já tenho",subtract){subtract=it}
            val selected=picked.map{(r,count)->(if(showOriginal)selectedOriginal?:r else r) to count}
            val local=selected.flatMap{(r,n)->r.forPeople(n)}
            val products=colorizeNotes(if(subtract){
                val offline=selected.filter{it.first.source.isBlank()}.map{it.first.name}.toSet()
                language.missing(data,local.filter{it.recipe in offline})+local.filterNot{it.recipe in offline}
            }else local)
            selected.forEachIndexed{idx,(r,count)->
                Heading(r.name,raw=true)
                if(r.source.isBlank()){
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        Label("$count porções",Modifier.weight(1f))
                        Action(Icons.Outlined.Remove,"Diminuir porções"){picked=picked.toMutableList().apply{set(idx,r to maxOf(1,count-1))}}
                        Action(Icons.Outlined.Add,"Aumentar porções"){picked=picked.toMutableList().apply{set(idx,r to minOf(80,count+1))}}
                    }
                }else{
                    if(r.googleTranslated)GoogleTranslationBadge()
                    if(translationNotice.isNotBlank()){
                        Label(translationNotice,color=accent)
                        selectedOriginal?.let{raw->SoundTextButton({select(raw)}){UiText("Traduzir com o Google")}}
                    }
                    if(translated!=null && language.code!="en")SoundTextButton({showOriginal=!showOriginal}){
                        UiText(if(showOriginal)"Mostrar tradução do Google" else "Ver texto original")
                    }
                    SoundTextButton({runCatching{ctx.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(r.source)))}}){UiText("Ver receita original")}
                    Label("Confira as medidas nas observações.")
                }
                products.filter{it.recipe==r.name}.forEach{i->
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        Text(i.name,Modifier.weight(1f),fontSize=16.sp)
                        if(r.source.isBlank())Label(LocalLanguage.current.amount(i.qty,i.unit),raw=true)
                        else Label(i.notes.firstOrNull()?.text.orEmpty().substringAfter(": ",i.notes.firstOrNull()?.text.orEmpty()),Modifier.weight(.65f))
                    }
                    if(p.on("Post-its"))i.notes.drop(if(r.source.isBlank())0 else 1).forEach{n->
                        Text(n.text,color=Color.DarkGray,fontSize=13.sp,modifier=Modifier.background(Color(paperColors[n.color]),narrow).padding(10.dp))
                    }
                }
                if(r.instructions.isNotBlank()){
                    var showInstructions by remember(r.name){mutableStateOf(false)}
                    SoundTextButton({showInstructions=!showInstructions}){UiText(if(showInstructions)"Ocultar preparo" else "Ver dicas e modo de preparo")}
                    if(showInstructions){
                        if(r.googleTranslated)GoogleTranslationBadge()
                        Label(r.instructions,raw=true)
                    }
                }
                Line()
            }
            if(products.isEmpty())Label("Nenhum ingrediente disponível.")
            ButtonMain("Revisar ${products.size} ingredientes",products.isNotEmpty()){
                review(products)
            }
            SoundTextButton({picked=emptyList();selectedOriginal=null;translated=null;showOriginal=false;translationNotice=""}){UiText("Escolher outra receita")}
        }
    }
}
