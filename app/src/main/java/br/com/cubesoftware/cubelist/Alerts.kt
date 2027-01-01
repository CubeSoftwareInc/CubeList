package br.com.cubesoftware.cubelist

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.*
import java.util.concurrent.TimeUnit
import java.io.File
import android.util.AtomicFile

fun alertJob(ctx:Context,enable:Boolean){
    val wm=WorkManager.getInstance(ctx)
    if(!enable){wm.cancelUniqueWork("pantry");return}
    wm.enqueueUniquePeriodicWork("pantry",ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<PantryAlerts>(12,TimeUnit.HOURS).build())
}
class PantryAlerts(ctx:Context,params:WorkerParameters):Worker(ctx,params) {
    override fun doWork():Result {
        val ctx=applicationContext
        val file=AtomicFile(File(ctx.filesDir,"cubelist.json"))
        if(!file.baseFile.exists())return Result.success()
        val data=runCatching{decode(file.readFully().decodeToString())}.getOrNull()?:return Result.retry()
        if(!data.preferences.on("Notificações")||!data.preferences.on("Despensa"))return Result.success()
        if(Build.VERSION.SDK_INT>=33 && ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return Result.success()
        val lang=ctx.loadLanguage(languageCode(data.preferences.language,ctx.resources.configuration.locales[0].language))
        val mgr=ctx.getSystemService(NotificationManager::class.java)
        val tips=data.pantry.mapNotNull{s->
            val msg=s.warning()?:if(s.low)"Estoque baixo" else null
            msg?.let{"${s.item.name}: ${lang.text(it)}"}
        }
        if(tips.isEmpty()){mgr.cancel(21);return Result.success()}
        val channel="stock"
        mgr.createNotificationChannel(NotificationChannel(channel,lang.text("Despensa"),NotificationManager.IMPORTANCE_DEFAULT))
        val intent=Intent(ctx,MainActivity::class.java).putExtra("pantry",true)
        val pending=PendingIntent.getActivity(ctx,0,intent,PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val note=Notification.Builder(ctx,channel).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("CubeList · "+lang.text("Despensa"))
            .setContentText(tips.first()).setStyle(Notification.BigTextStyle().bigText(tips.joinToString("\n")))
            .setContentIntent(pending).setAutoCancel(true).setOnlyAlertOnce(true).build()
        mgr.notify(21,note)
        return Result.success()
    }
}
