package br.com.cubesoftware.cubelist

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf

val LocalSounds = staticCompositionLocalOf<App?> { null }
class Sounds(ctx: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build()
    private val ready = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()
    private val ids: Map<String,Int>
    private var lastWrite = -1000L
    private var clickStream=0
    private var voiceStream=0
    private val voiceId:Int
    private var pendingVoice=0
    private val main=android.os.Handler(android.os.Looper.getMainLooper())
    private var released=false
    init {
        pool.setOnLoadCompleteListener { _, id, status ->
            if(status==0)main.post{
                if(!released){
                    ready.add(id)
                    if(id==voiceId && pendingVoice>0)speak(pendingVoice)
                }
            }
        }
        voiceId=pool.load(ctx,R.raw.assistant_voice,1)
        ids = mapOf("click" to R.raw.sfx_click,"paste" to R.raw.sfx_paste,"write" to R.raw.sfx_write,"finish" to R.raw.sfx_finish,"strike" to R.raw.sfx_strike).mapValues { pool.load(ctx,it.value,1) }
    }
    fun play(name:String) {
        val id=ids[name] ?: return
        if(id !in ready) return
        val now=SystemClock.elapsedRealtime()
        if(name=="write" && now-lastWrite<650) return
        if(name=="write") lastWrite=now
        if(name=="click" && clickStream!=0)pool.stop(clickStream)
        val stream=pool.play(id,0.85f,0.85f,if(name=="finish")3 else 1,0,1f)
        if(name=="click")clickStream=stream
    }
    fun speak(percent:Int){
        stopAssistant()
        if(released || percent<=0)return
        if(voiceId !in ready){
            pendingVoice=percent
            return
        }
        val volume=percent.coerceIn(0,100)/100f
        voiceStream=pool.play(voiceId,volume,volume,2,0,1f)
    }
    fun volume(percent:Int){
        if(percent<=0)stopAssistant()
        else{
            if(pendingVoice>0)pendingVoice=percent
            val value=percent.coerceIn(0,100)/100f
            if(voiceStream!=0)pool.setVolume(voiceStream,value,value)
        }
    }
    fun stopAssistant(){
        pendingVoice=0
        if(voiceStream!=0)pool.stop(voiceStream)
        voiceStream=0
    }
    fun stop() { stopAssistant(); pool.autoPause() }
    fun release() { released=true;stopAssistant();pool.release() }
}
