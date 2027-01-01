package br.com.cubesoftware.cubelist

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.*
import kotlinx.coroutines.*
import kotlin.coroutines.resume

/** A tela pode ser fechada sem deixar callbacks alterarem resultados de uma pesquisa posterior. */
private suspend fun <T> Task<T>.awaitOrNull():T? = suspendCancellableCoroutine{cont->
    addOnCompleteListener{task->if(cont.isActive)cont.resume(if(task.isSuccessful)task.result else null)}
}

class RecipeTranslator(val code:String="pt") : AutoCloseable {
    private val clients=mutableMapOf<Boolean,Translator>()
    private val cache=object:LinkedHashMap<String,String>(64,0.75f,true){
        override fun removeEldestEntry(eldest:MutableMap.MutableEntry<String,String>?)=size>180
    }
    private val ready=mutableSetOf<Boolean>()
    private fun client(reverse:Boolean)=clients.getOrPut(reverse){
        val en=TranslateLanguage.ENGLISH
        val pt=TranslateLanguage.fromLanguageTag(code) ?: error("Idioma indisponível")
        Translation.getClient(TranslatorOptions.Builder().setSourceLanguage(if(reverse)pt else en)
            .setTargetLanguage(if(reverse)en else pt).build())
    }
    suspend fun prepare(reverse:Boolean=false):Boolean {
        if(code=="en")return true
        if(reverse in ready)return true
        val conditions=DownloadConditions.Builder().requireWifi().build()
        val task=client(reverse).downloadModelIfNeeded(conditions)
        task.awaitOrNull()
        if(task.isSuccessful)ready.add(reverse)
        return task.isSuccessful
    }
    suspend fun translate(text:String,reverse:Boolean=false):String? {
        if(code=="en")return text
        if(reverse !in ready)return null
        val key="$reverse:$text"
        return cache[key] ?: client(reverse).translate(text).awaitOrNull()?.trim()?.takeIf{it.isNotBlank()}?.also{cache[key]=it}
    }
    override fun close(){
        clients.values.forEach{it.close()}
        clients.clear()
        ready.clear()
        cache.clear()
    }
}

suspend fun RecipeTranslator.tryPrepare(reverse:Boolean=false):Boolean = try {
    withTimeoutOrNull(25000){prepare(reverse)}==true
} catch(e:CancellationException){throw e} catch(e:Exception){false}

suspend fun RecipeTranslator.tryWords(value:String,reverse:Boolean=false):String? = try {
    withTimeoutOrNull(7000){translate(value,reverse)}
} catch(e:CancellationException){throw e} catch(e:Exception){null}
