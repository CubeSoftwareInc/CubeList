package br.com.cubesoftware.cubelist

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class Alpha6Test {
    @Test fun numberedIngredientsAndTips(){
        val json=JSONObject().put("idMeal","123").put("strMeal","Test meal")
            .put("strIngredient1","Milk").put("strMeasure1","200 ml")
            .put("strIngredient2","Eggs").put("strMeasure2","2")
            .put("strIngredient3",JSONObject.NULL).put("strIngredient4","")
            .put("strIngredient20","Salt").put("strMeasure20",JSONObject.NULL)
            .put("strInstructions","Heat the milk gently before adding eggs.")
        val recipe=parseOnlineRecipe(json,mapOf("milk" to "leite","eggs" to "ovos"))
        assertEquals(3,recipe.ingredients.size)
        assertEquals("leite",key(recipe.ingredients.first().name))
        assertTrue(recipe.ingredients.first().notes.any{it.text.contains("200 ml")})
        assertTrue(recipe.ingredients.first().notes.any{it.text.contains("Heat the milk")})
        assertTrue(recipe.forPeople(1).all{it.recipe==recipe.name})
        assertTrue(recipe.ingredients.last().notes.first().text.contains("não informada"))
    }
}
