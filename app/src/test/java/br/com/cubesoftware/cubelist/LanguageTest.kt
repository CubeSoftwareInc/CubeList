package br.com.cubesoftware.cubelist

import org.junit.Test
import org.junit.Assert.*
import java.io.File
import kotlinx.coroutines.runBlocking

class LanguageTest {
    private val codes=languages.keys - setOf("pt","auto")
    private fun rows(code:String)=File("src/main/assets/i18n/$code.tsv").readLines().filter{it.isNotBlank()}
    private fun lang(code:String)=if(code=="pt")Language(code) else Language(code,rows(code))
    @Test fun localesAndFallback(){
        assertEquals("pt",languageCode("auto","de-DE"))
        assertEquals("zh",languageCode("auto","zh-Hans-CN"))
        assertEquals("es",languageCode("es","pt-BR"))
        assertEquals("pt",languageCode("xx","en"))
        for(code in codes+"pt"){
            assertEquals(code,languageCode("auto",speechTag(code)))
            assertEquals(code in setOf("ar","ur"),lang(code).rtl)
        }
    }
    @Test fun dictionariesMatch(){
        val expected=rows("en").map{it.substringBefore('\t')}.toSet()
        for(code in codes){
            val lines=rows(code)
            val names=lines.map{it.substringBefore('\t')}
            assertEquals(code,expected,names.toSet())
            assertEquals(code,expected.size,lines.size)
            for(row in lines){
                val parts=row.split('\t')
                assertEquals(row,2,parts.size)
                assertTrue(row,parts.all{it.isNotBlank()})
                assertEquals(row,parts[0].count{it=='#'},parts[1].count{it=='#'})
            }
            for(topic in helpTopics.keys){
                assertTrue(topic,"@$topic" in names)
                assertTrue(topic,topic in names || topic in setOf("ListAssistant","CubeSmart"))
            }
            for(label in categories+subcategories.values.flatten()+units+allBar+welcomeOptions){
                assertTrue(label,label in names || label=="ListAssistant")
            }
        }
    }
    @Test fun helpAndExamples(){
        for(code in codes){
            val l=lang(code)
            for(topic in helpTopics.keys){
                assertNotEquals(topic,helpTopics[topic],l.help(topic))
                assertTrue(topic,l.helpSearch(l.text(topic)).values.any{topic in it})
            }
            val example=l.text("Digite ou cole: arroz 5 kg, leite 2 L, café.").substringAfter(": ").substringAfter("：")
            val items=l.parseProducts(example,InputMode.SMART)
            assertEquals(code,3,items.size)
            assertEquals(code,listOf(5.0,2.0,1.0),items.map{it.qty})
            assertEquals(code,listOf("kg","L","un."),items.map{it.unit})
        }
    }
    @Test fun unitsAndModes(){
        for(code in codes){
            val l=lang(code)
            val items=l.parseProducts("2L milk, 1,5 kg rice",InputMode.SMART)
            assertEquals(code,listOf(2.0,1.5),items.map{it.qty})
            assertEquals(code,listOf("L","kg"),items.map{it.unit})
            assertEquals("2L milk",l.parseProducts("2L milk",InputMode.SIMPLE).single().name)
            assertEquals("X",l.parseProducts("X:\n3 apples",InputMode.KEEP).single().cat)
        }
        assertEquals(2.5,readQty("٢٫٥")!!,0.0)
        assertEquals(2.0,readQty("২")!!,0.0)
        assertEquals(3.0,readQty("३")!!,0.0)
        assertEquals(1.5,readQty("۱,۵")!!,0.0)
        assertEquals("大米",lang("zh").parseProducts("5 千克大米",InputMode.SMART).single().name)
        assertEquals("大米",lang("zh").parseProducts("1.5公斤大米",InputMode.SMART).single().name)
        assertEquals("牛奶",lang("zh").parseProducts("两升牛奶",InputMode.SMART).single().name)
        assertEquals("kg",lang("fr").parseProducts("deux kilos de riz",InputMode.SMART).single().unit)
        assertEquals("rice",lang("en").parseProducts("two kilograms rice",InputMode.SMART).single().name)
    }
    @Test fun persistenceAndPersonalText(){
        val userList=Shopping("Supermercado",listOf(Item("Lista").addNote("Ajustes")))
        val data=StateData(lists=listOf(userList))
        for(code in codes+"pt"){
            val l=lang(code)
            val saved=data.copy(preferences=Preferences(language=code))
            assertEquals(saved,decode(saved.encode()))
            assertEquals("Supermercado",l.listName(saved.current))
            assertEquals(l.text("Supermercado"),l.listName(StateData().current))
            assertEquals("Lista",saved.current.items.single().name)
            assertEquals("Ajustes",saved.current.items.single().notes.single().text)
        }
    }
    @Test fun assistantAndWeather(){
        val data=StateData().add(listOf(identify("leite")))
        for(code in codes){
            val l=lang(code)
            val hints=assistantTips(data,32,true,"Voz")
            for(t in hints)assertNotEquals(code,t.text,l.tip(t,"Voz").text)
            assertFalse(l.weather(suggestion(30,true,data.current.items)).contains("guarda-chuva"))
            assertTrue(l.text("Os 7 itens de Minha lista, incluindo os post-its, serão removidos. As outras listas e a despensa não serão alteradas.").contains("Minha lista"))
            assertTrue(l.text("Você já marcou 2 de 5. Faltam 3!").contains("5"))
            assertFalse(l.tip(AssistantTip("Despensa","Leite: vence em 2 dias."),"Despensa").text.contains("Vence em"))
        }
    }
    @Test fun recipesAndPantry(){
        for(code in codes){
            val l=lang(code)
            for(r in recipes){
                val local=l.localRecipe(r)
                assertEquals(r.ingredients.map{it.qty},local.ingredients.map{it.qty})
                assertEquals(r.ingredients.map{it.unit},local.ingredients.map{it.unit})
                assertEquals(r.ingredients.map{it.id},local.ingredients.map{it.id})
                assertEquals(l.text(r.name),local.name)
            }
            val milk=Stock(Item("Leite",1.0,"L"))
            val recipe=l.localRecipe(recipes.last())
            assertFalse(l.missing(StateData(pantry=listOf(milk)),recipe.forPeople(4)).any{it.name==l.text("Leite")})
        }
    }
    @Test fun onlineRecipeDoesNotChangeNumbers()=runBlocking{
        val source=Recipe("Cake",1,listOf(Item("Milk").addNote("Medida original: 2 cups")),source="https://example.org")
        for(code in codes){
            val l=lang(code)
            val translated=translateRecipe(source,l){if(it=="2 cups")"3" else it}
            assertTrue(translated.partial)
            assertTrue(translated.recipe.ingredients.single().notes.single().text.contains("2 cups"))
            assertEquals("Medida original: 2 cups",source.ingredients.single().notes.single().text)
        }
    }
}
