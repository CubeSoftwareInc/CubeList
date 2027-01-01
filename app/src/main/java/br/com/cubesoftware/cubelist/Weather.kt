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
import android.Manifest
import android.location.LocationManager
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable fun App.WeatherEditor(){
    val context=LocalContext.current
    val language=LocalLanguage.current
    val scope=rememberCoroutineScope()
    var city by remember{mutableStateOf(p.city)}
    var status by remember{mutableStateOf(forecast)}
    var waiting by remember{mutableStateOf(false)}
    fun refresh(location:Boolean){
        waiting=true
        status="Consultando clima…"
        scope.launch {
            val weather=withContext(Dispatchers.IO){runCatching{
                if(location){
                    val m=context.getSystemService(LocationManager::class.java)
                    val pos=m.getProviders(true).mapNotNull{runCatching{m.getLastKnownLocation(it)}.getOrNull()}.maxByOrNull{it.time}
                    if(pos==null || System.currentTimeMillis()-pos.time>7200000L)null
                    else getWeather("",pos.latitude,pos.longitude)
                }else getWeather(city.trim())
            }.getOrNull()}
            waiting=false
            if(weather==null){
                status=if(location)"Informe uma cidade." else "Cidade ou conexão indisponível."
                temperature=null;rain=false;forecast=""
            }else{
                temperature=weather.value
                rain=weather.rain
                forecast="${language.text(weather.place)} · ${weather.value} °C"
                status=forecast
                if(!location)updatePrefs(p.copy(city=city.trim()))
            }
        }
    }
    val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)refresh(true)else status="Informe uma cidade."}
    sheet("Clima e compras"){
        if(p.on("Consultas online")){
            Field(city,"Cidade no Brasil"){city=it}
            ButtonMain("Ver temperatura",city.isNotBlank()&&!waiting){refresh(false)}
            SoundTextButton({
                if(context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED)refresh(true)
                else request.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            },enabled=!waiting){UiText("Usar localização aproximada")}
            Label("Open-Meteo · Localização só a pedido.")
        }else Label("Consultas online desativadas.")
        if(status.isNotEmpty())Heading(status)
        val msg=suggestion(temperature,rain,list.items.filterNot{it.checked})
        if(msg.isNotBlank())Text(LocalLanguage.current.weather(msg),fontSize=16.sp)
        if(list.items.any(::cold))ButtonMain("Deixar refrigerados por último"){changeOrder();panel=""}
    }
}
