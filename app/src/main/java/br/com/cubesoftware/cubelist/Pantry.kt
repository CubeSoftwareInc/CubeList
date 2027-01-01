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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.app.DatePickerDialog

private fun Language.dateFormat()=if(code=="pt")DateTimeFormatter.ofPattern("dd/MM/yyyy")
    else DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM).withLocale(locale)
@Composable fun App.PantryPage(){
    Header("Despensa"){
        if(p.on("Scanner"))Action(Icons.Outlined.QrCodeScanner,"Escanear"){scanStock=true;open("Scanner")}
        Action(Icons.Outlined.Add,"Adicionar à despensa"){newStock()}
    }
    val target=data.lists.first{it.id==data.next}
    val targetName=LocalLanguage.current.listName(target)
    val count=data.pantry.count{it.low || it.warning()!=null}
    Column(Modifier.padding(horizontal=22.dp,vertical=10.dp)){
        Label("${data.pantry.size} produtos · $count alertas")
        Spacer(Modifier.height(10.dp))
        Label("Próxima compra: $targetName",color=accent)
        if(data.pantry.isEmpty()){
            Spacer(Modifier.height(42.dp))
            UiText("O que você tem em casa?",fontSize=20.sp,fontWeight=FontWeight.Medium)
            Spacer(Modifier.height(12.dp))
            ButtonMain("Cadastrar produto"){newStock()}
        }
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(vertical=12.dp)){
            for((loc,stock) in data.pantry.groupBy{it.place}){
                item{Heading(loc)}
                items(stock,key={it.id}){s->
                    val it=s.item
                    val added=target.items.any{item->item.same(it) && !item.checked}
                    Column(Modifier.padding(vertical=8.dp)){
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                            Column(Modifier.weight(1f).heightIn(min=48.dp).clickable{sound("click");stockEdit=s;panel="Estoque"}.padding(vertical=4.dp)){
                                Text(it.name,fontSize=17.sp,fontWeight=FontWeight.Medium)
                                val lang=LocalLanguage.current
                                Label("${lang.amount(it.qty,it.unit)} / ${lang.amount(s.target,it.unit)}",raw=true)
                                if(s.low)Label("Estoque baixo",color=MaterialTheme.colorScheme.error)
                                val tip=s.warning()
                                if(tip!=null)Label(tip,color=MaterialTheme.colorScheme.error)
                                else if(s.expiry.isNotBlank())Label("Validade: "+LocalDate.parse(s.expiry).format(LocalLanguage.current.dateFormat()))
                            }
                            val step=when(it.unit){"kg","L"->0.1;"ml","g"->50.0;else->1.0}
                            Action(Icons.Outlined.Remove,"Diminuir ${it.name}"){save(data.saveStock(s.copy(item=it.copy(qty=(it.qty-step).coerceAtLeast(0.0)))),"Estoque atualizado",true)}
                            Action(Icons.Outlined.Add,"Aumentar ${it.name}"){save(data.saveStock(s.copy(item=it.copy(qty=it.qty+step))),"Estoque atualizado",true)}
                        }
                        if(added)Label("Na próxima compra",color=accent)
                        else if(s.low || s.warning()!=null)SoundTextButton({
                            val d=if(s.suggestion().qty>0)data.restock(s) else data.add(listOf(it.copy(qty=s.target,id=uid())),data.next)
                            save(d,"Adicionado a $targetName",true)
                        }){UiText("Próxima compra · "+LocalLanguage.current.amount(s.suggestion().qty.takeIf{it>0}?:s.target,it.unit))}
                    }
                    Line()
                }
            }
        }
    }
}
@Composable fun App.StockEditor(){
    val stock=stockEdit?:Stock(Item(""),minimum=0.0)
    var name by remember{mutableStateOf(stock.item.name)}
    var qty by remember{mutableStateOf(num(stock.item.qty))}
    var unit by remember{mutableStateOf(stock.item.unit)}
    var minimum by remember{mutableStateOf(num(stock.minimum))}
    var target by remember{mutableStateOf(num(stock.target))}
    var place by remember{mutableStateOf(stock.place)}
    var expiry by remember{mutableStateOf(stock.expiry)}
    var days by remember{mutableStateOf(stock.days.toString())}
    var auto by remember{mutableStateOf(stock.auto)}
    val context=LocalContext.current
    val language=LocalLanguage.current
    sheet("Produto na despensa"){
        Field(name,"Produto"){name=it.take(100)}
        Field(qty,"Quantidade atual",number=true){qty=it}
        Choose(unit,units){unit=it}
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
            Field(minimum,"Avisar em",Modifier.weight(1f),number=true){minimum=it}
            Field(target,"Estoque ideal",Modifier.weight(1f),number=true){target=it}
        }
        if((readQty(target)?:0.0)<=(readQty(minimum)?:0.0))Label("O estoque ideal deve ser maior que o mínimo.")
        Field(place,"Local"){place=it}
        Choose(place,listOf("Despensa","Geladeira","Freezer","Lavanderia","Banheiro")){place=it}
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            InfoButton("Validade")
            SoundTextButton({
                val date=if(expiry.isEmpty())LocalDate.now() else LocalDate.parse(expiry)
                DatePickerDialog(context.createConfigurationContext(android.content.res.Configuration(context.resources.configuration).apply{setLocale(language.locale)}),{_,y,m,d->expiry=LocalDate.of(y,m+1,d).toString()},date.year,date.monthValue-1,date.dayOfMonth).show()
            }){UiText(if(expiry.isEmpty())"Definir validade" else "Validade: "+LocalDate.parse(expiry).format(LocalLanguage.current.dateFormat()))}
            if(expiry.isNotEmpty())Action(Icons.Outlined.Clear,"Remover validade"){expiry=""}
        }
        if(expiry.isNotEmpty())Field(days,"Avisar quantos dias antes?",number=true){days=it.filter{c->c.isDigit()}.take(3)}
        Option("Repor automaticamente ao atingir o mínimo",auto){auto=it}
        ButtonMain("Salvar",name.isNotBlank() && readQty(qty)!=null && readQty(minimum)!=null &&
            (readQty(target)?:-1.0)>(readQty(minimum)?:0.0) && (expiry.isBlank()||days.isNotBlank())){
            val product=language.identifyLocalized(name)
            val item=stock.item.copy(name=product.name,cat=product.cat,sub=product.sub,qty=readQty(qty)!!,unit=unit)
            val updated=Stock(item,readQty(minimum)!!,readQty(target)!!,place.ifBlank{"Despensa"},expiry,days.toIntOrNull()?:3,auto,stock.id)
            save(data.saveStock(updated),"Despensa atualizada",true)
            open("Despensa")
        }
        if(data.pantry.any{it.id==stock.id})SoundTextButton({
            save(data.copy(pantry=data.pantry.filterNot{it.id==stock.id}),"Produto removido",true);panel=""
        }){UiText("Remover da despensa",color=MaterialTheme.colorScheme.error)}
    }
}
