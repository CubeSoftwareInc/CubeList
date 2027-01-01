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
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

@Composable fun App.ScanPage(){
    val ctx=LocalContext.current
    val owner=LocalLifecycleOwner.current
    var permission by remember{mutableStateOf(ctx.checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)}
    var failure by remember{mutableStateOf("")}
    val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){permission=it}
    var camera by remember{mutableStateOf<Camera?>(null)}
    var torch by remember{mutableStateOf(false)}
    var capture by remember{mutableStateOf(false)}
    Header("Ler código",info="Scanner"){
        if(camera?.cameraInfo?.hasFlashUnit()==true)Action(if(torch)Icons.Outlined.FlashlightOff else Icons.Outlined.FlashlightOn,"Lanterna"){
            torch=!torch;camera?.cameraControl?.enableTorch(torch)
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal=22.dp)){
        if(!permission){
            Label("A imagem não é enviada.")
            ButtonMain("Permitir câmera"){request.launch(Manifest.permission.CAMERA)}
        }else if(!capture && failure.isBlank() && panel!="Código" && panel!="Estoque"){
            val view=remember{PreviewView(ctx).apply{implementationMode=PreviewView.ImplementationMode.COMPATIBLE;scaleType=PreviewView.ScaleType.FIT_CENTER}}
            AndroidView(factory={view},modifier=Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp)))
            DisposableEffect(owner){
                val options=com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_13,
                        com.google.mlkit.vision.barcode.common.Barcode.FORMAT_EAN_8,
                        com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_A,
                        com.google.mlkit.vision.barcode.common.Barcode.FORMAT_UPC_E,
                        com.google.mlkit.vision.barcode.common.Barcode.FORMAT_CODE_128,
                        com.google.mlkit.vision.barcode.common.Barcode.FORMAT_ITF).build()
                val scanning=BarcodeScanning.getClient(options)
                val provider=ProcessCameraProvider.getInstance(ctx)
                val main=ContextCompat.getMainExecutor(ctx)
                val closed=AtomicBoolean(false)
                val found=AtomicBoolean(false)
                val analysis=ImageAnalysis.Builder()
                    .setResolutionSelector(androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                        .setResolutionStrategy(androidx.camera.core.resolutionselector.ResolutionStrategy(
                            android.util.Size(1280,720),androidx.camera.core.resolutionselector.ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                        .build()).setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(main){frame->
                    val media=frame.image
                    if(media==null || closed.get() || found.get()){frame.close();return@setAnalyzer}
                    val img=InputImage.fromMediaImage(media,frame.imageInfo.rotationDegrees)
                    scanning.process(img).addOnSuccessListener{codes->
                        val raw=codes.firstOrNull{it.rawValue?.matches(Regex("[0-9]{8,14}"))==true}?.rawValue
                        if(!closed.get() && raw!=null && found.compareAndSet(false,true)){
                            capture=true;scanCode=raw;panel="Código"
                        }
                    }.addOnCompleteListener{frame.close()}
                }
                provider.addListener({
                    if(!closed.get())runCatching{
                        val preview=androidx.camera.core.Preview.Builder().build()
                        preview.setSurfaceProvider(view.surfaceProvider)
                        camera=provider.get().bindToLifecycle(owner,CameraSelector.DEFAULT_BACK_CAMERA,preview,analysis)
                    }.onFailure{failure="Câmera indisponível. Digite o código."}
                },main)
                onDispose{
                    closed.set(true)
                    analysis.clearAnalyzer()
                    if(provider.isDone)runCatching{provider.get().unbindAll()}
                    scanning.close()
                }
            }
            Label("Aponte para o código de barras.",Modifier.padding(vertical=12.dp))
        }else if(capture)ButtonMain("Escanear novamente"){capture=false;torch=false;camera=null}
        else if(failure.isNotBlank())Label(failure)
        SoundTextButton({scanCode="";panel="Código"}){UiText("Digitar código")}
    }
}
@Composable fun App.BarcodePage(){
    var raw by remember{mutableStateOf(scanCode)}
    var name by remember{mutableStateOf("")}
    var qty by remember{mutableStateOf("1")}
    var status by remember{mutableStateOf("")}
    var product by remember{mutableStateOf<Item?>(null)}
    var edited by remember{mutableStateOf(false)}
    val code=raw
    val language=LocalLanguage.current
    LaunchedEffect(code){
        if(!edited)name=""
        product=data.catalog[code]
        if(product!=null){if(!edited)name=product!!.name;status="Catálogo local";return@LaunchedEffect}
        if(code.length !in 8..14){status="Digite os números do código.";return@LaunchedEffect}
        if(!p.on("Consultas online")){status="Informe o nome do produto.";return@LaunchedEffect}
        status="Consultando Open Food Facts…"
        kotlinx.coroutines.delay(300)
        val item=withContext(Dispatchers.IO){runCatching{lookupProduct(code,language.code)}.getOrNull()}
        if(item!=null){product=item;if(!edited)name=item.name;status="Open Food Facts · confira a embalagem"}
        else status="Nenhum resultado."
    }
    sheet("Identificar produto"){
        Field(raw,"Código de barras",number=true){val new=it.filter{c->c.isDigit()}.take(14);if(raw!=new){raw=new;edited=false;name="";product=null}}
        Label(status)
        Field(name,"Produto"){edited=true;name=it.take(120)}
        Field(qty,"Unidades",number=true){qty=it}
        product?.notes?.forEach{Label(it.text,raw=true)}
        val valid=name.isNotBlank() && raw.length in 8..14 && (readQty(qty)?:0.0)>0
        fun item()=language.identifyLocalized(name).copy(qty=readQty(qty)!!,code=raw,notes=product?.notes?:emptyList())
        if(!scanStock)ButtonMain("Adicionar à lista",valid){putItem(item())}
        if(p.on("Despensa"))ButtonMain("Guardar na despensa",valid){
            val x=item()
            val old=data.pantry.find{it.item.code==code && it.item.unit=="un." && it.expiry.isBlank()}
            newStock(x)
            if(old!=null)stockEdit=old.copy(item=old.item.copy(qty=old.item.qty+x.qty))
        }
        if(scanStock)SoundTextButton({back()}){UiText("Cancelar")}
    }
}
fun lookupProduct(code:String,lang:String="pt"):Item?{
    val result=org.json.JSONObject(download("https://world.openfoodfacts.org/api/v2/product/$code.json?fields=product_name,product_name_$lang,brands,quantity"))
    val obj=result.optJSONObject("product")?:return null
    val name=obj.optString("product_name_$lang").ifBlank{obj.optString("product_name")}
    if(name.isBlank())return null
    return (if(lang=="pt")identify(name) else Item(name)).copy(code=code).addNote(listOf(obj.optString("brands"),obj.optString("quantity")).filter{it.isNotBlank()}.joinToString(" · "),1)
}
