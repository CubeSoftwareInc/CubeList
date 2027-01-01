package br.com.cubesoftware.cubelist

import org.junit.Test
import org.junit.Assert.*
import org.json.JSONObject
import kotlinx.coroutines.runBlocking

class Alpha9Test {
    private fun example()=parseOnlineRecipe(JSONObject()
        .put("idMeal","123").put("strMeal","Creamy chicken").put("strIngredient1","Chicken breast")
        .put("strMeasure1","250g").put("strIngredient2","Baking powder").put("strMeasure2","1 tsp")
        .put("strIngredient3","Milk").put("strMeasure3","1/2 L")
        .put("strIngredient4","Chives").put("strMeasure4","2 bunches")
        .put("strInstructions","Warm the milk slowly.\nServe with chives."))

    @Test fun translationsKeepOriginalAndAmounts(){
        val original=example()
        val result=runBlocking{translateRecipe(original){text->when(text){
            "Creamy chicken"->"Frango cremoso"
            "Warm the milk slowly.","Warm the milk slowly"->"Aqueça o leite devagar."
            "Serve with chives.","Serve with chives"->"Sirva com cebolinha."
            "Chives"->"Cebolinha"
            "2 bunches"->"2 maços"
            else->null
        }}}
        assertFalse(result.partial)
        val recipe=result.recipe
        assertEquals("Frango cremoso",recipe.name)
        assertEquals("Aqueça o leite devagar.\nSirva com cebolinha.",recipe.instructions)
        assertEquals("Creamy chicken",original.name)
        assertEquals(original.source,recipe.source)
        assertEquals(original.ingredients.map{it.id},recipe.ingredients.map{it.id})
        val products=recipe.forPeople(1)
        assertEquals("Peito de frango",products[0].name)
        assertEquals(250.0,products[0].qty,0.0)
        assertEquals("g",products[0].unit)
        assertEquals("Fermento químico",products[1].name)
        assertTrue(products[1].notes.first().text.contains("colher de chá"))
        assertEquals(0.5,products[2].qty,0.0)
        assertEquals("L",products[2].unit)
        assertTrue(products[2].notes.last().text.contains("Aqueça o leite"))
        assertEquals("Cebolinha",products[3].name)
        assertTrue(products[3].notes.first().text.contains("2 maços"))
    }

    @Test fun attributionFollowsTranslatedProductsAndOlderListsStillLoad(){
        val original=example()
        val translated=runBlocking{
            translateRecipe(original){if(it==original.name)"Frango cremoso" else it}
        }
        val product=translated.recipe.forPeople(1).first()
        assertTrue(product.googleTranslated)
        assertTrue(product.json().item().googleTranslated)
        val legacy=product.json()
        legacy.remove("googleTranslated")
        assertFalse(legacy.item().googleTranslated)
        assertFalse(original.forPeople(1).first().googleTranslated)
        assertFalse(recipes.first().forPeople(1).first().googleTranslated)
        val unavailable=runBlocking{translateRecipe(original){null}}
        assertFalse(unavailable.recipe.forPeople(1).first().googleTranslated)
    }

    @Test fun partialTranslationDoesNotInventNumbers(){
        val result=runBlocking{translateRecipe(example()){if(it=="2 bunches")"5 maços" else null}}
        assertTrue(result.partial)
        assertEquals("Creamy chicken",result.recipe.name)
        assertEquals("Leite",result.recipe.ingredients[2].name)
        assertTrue(result.recipe.ingredients.last().notes.first().text.contains("2 bunches"))
    }

    @Test fun recipesOfflineDoNotCallTranslator(){
        val r=recipes.first()
        val result=runBlocking{translateRecipe(r){error("Offline")}}
        assertEquals(r,result.recipe)
        assertEquals("frango com limao",recipeQuery("Receita de frango com limão"))
        assertEquals("chicken",recipeQuery("Frango"))
        assertEquals("lasagne",recipeQuery("lasanha"))
    }

    @Test fun unitsArePreserved(){
        assertEquals("1/2 xícara",recipeMeasure("½ cup")?.text)
        assertEquals("A gosto",recipeMeasure("to taste")?.text)
        assertEquals("2 colheres de sopa",recipeMeasure("2 tablespoons")?.text)
        assertEquals(2.5,recipeMeasure("2.5 kg")!!.quantity,0.0)
        assertNull(recipeMeasure("1/0 kg"))
        assertNull(recipeMeasure("1 small"))
    }

    @Test fun missingProductsAreSuggestedWithoutChangingList(){
        val start=StateData()
        val next=start.add(listOf(identify("Café")))
        val cue=assistantReaction(start,next,false)!!
        assertEquals(TipAction.ADD,cue.action!!.type)
        assertEquals("Filtro de café",cue.action!!.target)
        assertEquals(1,next.current.items.size)
        assertNull(assistantReaction(start,next,true))
        val muted=next.copy(preferences=next.preferences.toggled("Dicas automáticas"))
        assertNull(assistantReaction(start,muted,false))
        assertTrue(muted.preferences.showAssistant(false))
        val stocked=start.saveStock(Stock(identify("Filtro de café")))
        assertNull(complement(stocked, listOf(identify("Café"))))
    }

    @Test fun productRepeatedAndPantryAlerts(){
        val before=StateData().add(listOf(identify("Leite")))
        val after=before.add(listOf(identify("Leite")))
        val cue=assistantReaction(before,after,false)!!
        assertEquals("Possível repetição",cue.tip.title)
        assertEquals(after.current.items.last().id,cue.action?.target)
        val stock=Stock(identify("Café"),minimum=2.0)
        assertEquals(TipAction.STOCK,pantryCue(before.saveStock(stock))?.action?.type)
        val saved=before.saveStock(stock)
        assertEquals(TipAction.STOCK,assistantReaction(saved,saved.add(listOf(identify("Café"))),false)?.action?.type)
    }

    @Test fun spendingAndChecklistTriggers(){
        val start=StateData()
        val budget=start.edit(start.current.copy(budget=10.0))
        val excess=budget.add(listOf(identify("Leite").copy(price=20.0)))
        assertEquals(TipAction.BUDGET,assistantReaction(budget,excess,false)?.action?.type)
        val done=excess.edit(excess.current.copy(items=excess.current.items.map{it.copy(checked=true)}))
        assertEquals(TipAction.FINISH,assistantReaction(excess,done,false)?.action?.type)
        assertNull(assistantReaction(excess,done,true))
        assertNull(assistantReaction(done,done,false))
        assertNull(assistantReaction(done,done.copy(preferences=done.preferences.toggled("Sons")),false))
    }

    @Test fun coldOrderingAndStaleChanges(){
        val initial=StateData()
        val after=initial.add(listOf(identify("Sorvete"),identify("Arroz")))
        assertEquals(TipAction.COLD,assistantReaction(initial,after,false)?.action?.type)
        val noSmart=after.copy(preferences=after.preferences.toggled("CubeSmart"))
        assertNotEquals(TipAction.COLD,assistantReaction(initial,noSmart,false)?.action?.type)
        val noAssistant=after.copy(preferences=after.preferences.toggled("ListAssistant"))
        assertNull(assistantReaction(initial,noAssistant,false))
        val other=Shopping("Feira")
        assertNull(assistantReaction(after,after.copy(active=other.id,lists=after.lists+other),false))
    }
}
