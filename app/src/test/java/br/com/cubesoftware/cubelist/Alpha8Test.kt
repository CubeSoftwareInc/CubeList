package br.com.cubesoftware.cubelist

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class Alpha8Test {
    @Test fun upgradeIntroducesOnceWithoutResettingGuideOrProducts(){
        val original=StateData(preferences=Preferences(welcomeSeen=true,theme="AMOLED",city="Niterói"))
            .add(listOf(identify("café").addNote("Pilão")))
        val old=JSONObject(original.encode())
        val prefs=old.getJSONObject("preferences")
        listOf("assistantSeen","assistantVolume","assistantSize").forEach{prefs.remove(it)}
        val loaded=decode(old.toString())
        assertEquals(original,loaded)
        assertTrue(loaded.preferences.showAssistantIntro())
        val next=loaded.copy(preferences=loaded.preferences.afterAssistantIntro(false))
        val saved=decode(next.encode())
        assertFalse(saved.preferences.showAssistantIntro())
        assertTrue(saved.preferences.welcomeSeen)
        assertEquals(original.current,saved.current)
    }
    @Test fun disableDuringIntroSurvivesWelcomeSkip(){
        val start=Preferences()
        val off=start.afterAssistantIntro(true)
        val saved=Welcome(off).finish(off,false)
        assertFalse(saved.showAssistantIntro())
        assertFalse(saved.showAssistant(false))
        assertFalse(saved.assistantAudible(false))
        assertTrue(saved.toggled("ListAssistant").showAssistant(false))
        assertFalse(saved.toggled("ListAssistant").showAssistantIntro())
    }
    @Test fun shoppingAlwaysHidesAndMutesEvenWithSoundsEnabled(){
        val prefs=Preferences(assistantSize=112,assistantVolume=100)
        assertTrue(prefs.showAssistant(false))
        assertTrue(prefs.assistantAudible(false))
        assertFalse(prefs.showAssistant(true))
        assertFalse(prefs.assistantAudible(true))
        val muted=prefs.copy(assistantVolume=0)
        assertTrue(muted.showAssistant(false))
        assertFalse(muted.assistantAudible(false))
        assertFalse(prefs.toggled("Sons").assistantAudible(false))
        assertTrue(prefs.toggled("Animações").assistantAudible(false))
    }
    @Test fun sizeAndVolumePersistAndAreBounded(){
        val state=StateData(preferences=Preferences(assistantVolume=24,assistantSize=104,assistantSeen=true))
        assertEquals(state,decode(state.encode()))
        val json=JSONObject(state.encode())
        json.getJSONObject("preferences").put("assistantSize",900).put("assistantVolume",-3)
        val fixed=decode(json.toString()).preferences
        assertEquals(112,fixed.assistantSize)
        assertEquals(0,fixed.assistantVolume)
    }
    @Test fun climateAndColdItemsUseOnlyPendingProducts(){
        val state=StateData().add(listOf(identify("sorvete")))
        val hot=assistantTips(state,31,true).first().text
        assertTrue(hot.contains("31 °C"))
        assertTrue(hot.contains("guarda-chuva"))
        assertTrue(hot.contains("congelados"))
        val bought=state.edit(state.current.copy(items=state.current.items.map{it.copy(checked=true)}))
        assertFalse(assistantTips(bought,31,false).any{"congelados" in it.text})
        val off=state.copy(preferences=state.preferences.toggled("CubeSmart"))
        assertFalse(assistantTips(off,31,true).any{"31 °C" in it.text})
        assertFalse(assistantTips(StateData(),null,false).any{"null" in it.text})
    }
    @Test fun complementsOnlyIfMissing(){
        val base=StateData().add(listOf(identify("café"),identify("macarrão"),identify("detergente")))
        fun related(data:StateData)=assistantTips(data,null,false).filter{it.title=="Combina com a lista"}
        assertEquals(3,related(base).size)
        val full=base.add(listOf(identify("molho de tomate"),identify("esponja"))).saveStock(Stock(identify("filtro de café")))
        assertTrue(related(full).isEmpty())
        assertEquals(1,related(full.copy(preferences=full.preferences.toggled("Despensa"))).size)
    }
    @Test fun pantryAndPricesRespectSettingsWithoutChangingTheList(){
        val state=StateData().add(listOf(identify("café").copy(price=15.0,qty=2.0)))
            .saveStock(Stock(identify("café").copy(qty=2.0)))
        val data=state.edit(state.current.copy(budget=20.0))
        val original=data.encode()
        val tips=assistantTips(data,null,false)
        assertTrue(tips.any{"R$ 10,00" in it.text})
        assertTrue(tips.any{"despensa" in it.text && "Café" in it.text})
        assertEquals(original,data.encode())
        val privateData=data.copy(preferences=data.preferences.toggled("Despensa").toggled("Preços"))
        val hidden=assistantTips(privateData,null,false)
        assertFalse(hidden.any{"R$" in it.text || "Café" in it.text})
    }
    @Test fun guideAndContextAreIndependent(){
        assertTrue(assistantTips(StateData(),null,false).first().text.contains("Adicionar à lista"))
        assertTrue(assistantTips(StateData(),null,false,"Voz").first().text.contains("Diga"))
        val first=Preferences().afterAssistantIntro(false)
        val skipped=Welcome(first).finish(first,false)
        assertTrue(skipped.welcomeSeen)
        assertTrue(skipped.assistantSeen)
        assertTrue(skipped.showAssistant(false))
    }
    @Test fun frameTimingMatchesVoice(){
        assertEquals(20,ASSISTANT_FRAMES)
        assertEquals(2200L,ASSISTANT_DURATION)
    }
}
