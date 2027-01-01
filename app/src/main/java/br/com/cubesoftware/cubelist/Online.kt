package br.com.cubesoftware.cubelist

import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject
import org.json.JSONArray
import org.jsoup.Jsoup
import javax.net.ssl.HttpsURLConnection
fun urlPart(s:String) = URLEncoder.encode(s,"UTF-8")
fun download(uri:String):String{
    val connection=URL(uri).openConnection() as HttpsURLConnection
    connection.connectTimeout=6500
    connection.readTimeout=8000
    connection.setRequestProperty("User-Agent","CubeList/0.1.0 (Android; CubeSoftware)")
    connection.setRequestProperty("Accept-Language","pt-BR,pt;q=0.9,en;q=0.7")
    try{
        check(connection.responseCode in 200..299)
        return connection.inputStream.bufferedReader().use{r->
            val buf=CharArray(4096)
            val output=StringBuilder()
            while(output.length<1800000){
                val n=r.read(buf)
                if(n<0)break
                output.append(buf,0,n)
            }
            output.toString()
        }
    }finally{connection.disconnect()}
}
data class Weather(val place:String,val value:Int,val rain:Boolean)
fun getWeather(city:String,lat:Double?=null,lon:Double?=null):Weather{
    val point=if(lat==null || lon==null)JSONObject(download("https://geocoding-api.open-meteo.com/v1/search?name=${urlPart(city)}&count=1&language=pt&countryCode=BR")).getJSONArray("results").getJSONObject(0) else null
    val latitude=lat?:point!!.getDouble("latitude")
    val longitude=lon?:point!!.getDouble("longitude")
    val place=if(point!=null)point.getString("name")+", "+point.optString("admin1") else "Localização aproximada"
    val result=JSONObject(download("https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,weather_code")).getJSONObject("current")
    return Weather(place,kotlin.math.round(result.getDouble("temperature_2m")).toInt(),result.getInt("weather_code") in 51..99)
}
fun recipeQuery(text:String):String{
    val alias=mapOf("lasanha" to "lasagne","lasanha de carne moida" to "lasagne","sorvete de morango" to "strawberry ice cream",
        "bolo" to "cake","bolo de chocolate" to "chocolate cake","panqueca" to "pancakes","frango" to "chicken",
        "frango assado" to "roast chicken","carne" to "beef","sopa" to "soup","batata" to "potato","peixe" to "fish","salada" to "salad","torta" to "pie","macarrao" to "pasta","arroz" to "rice","pao" to "bread","biscoito" to "cookies","sorvete" to "ice cream")
    val normalized=key(text).removePrefix("receita de ").removePrefix("receita ").trim()
    return alias[normalized]?:normalized
}
fun findRecipes(search:String):List<Recipe>{
    val response=JSONObject(download("https://www.themealdb.com/api/json/v1/1/search.php?s=${urlPart(search)}"))
    return response.list("meals").take(8).map{result->parseOnlineRecipe(result)}
}

private fun JSONObject.clean(field:String)=optString(field, "").trim().takeUnless{it.equals("null",true)}.orEmpty()
fun parseOnlineRecipe(result:JSONObject, translations:Map<String,String> = emptyMap()):Recipe{
    val name=result.getString("strMeal")
    val instructions=result.clean("strInstructions")
    val list=(1..20).mapNotNull{i->
        val ingredient=result.clean("strIngredient$i")
        val measure=result.clean("strMeasure$i")
        if(ingredient.isBlank())null else {
            val translated=translations[key(ingredient)]?:ingredient
            val item=identify(translated).copy(name=translated.title())
            val tip=instructions.split(Regex("[.!?\\n]+" )).map{it.trim()}.firstOrNull{line->
                line.length in 12..220 && Regex("(?i)\\b"+Regex.escape(ingredient)+"\\b").containsMatchIn(line)
            }
            item.addNote(if(measure.isNotBlank())"Medida original: $measure" else "Quantidade não informada; confira a receita.")
                .let{if(tip.isNullOrBlank())it else it.addNote("Dica da receita (original): $tip")}
        }
    }
    return Recipe(name,1,list,result.clean("strSource").takeIf{it.startsWith("https://") || it.startsWith("http://")}
        ?:"https://www.themealdb.com/meal/${result.getString("idMeal")}",instructions)
}
