package br.com.cubesoftware.cubelist

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class BetaOnboardingTest {
    @Test fun firstLaunchAsksEvenForSupportedDeviceLanguages(){
        val guide=Preferences().initialWelcome()!!
        assertTrue(guide.askLanguage)
        assertEquals("auto",guide.options.language)
        for(code in languages.keys-"auto"){
            assertEquals(code,languageCode(guide.options.language,speechTag(code)))
        }
        assertEquals("pt",languageCode(guide.options.language,"de-DE"))
    }

    @Test fun automaticChoiceRemainsLinkedToDevice(){
        val selected=Preferences().initialWelcome()!!.confirmLanguage("auto")
        assertFalse(selected.askLanguage)
        assertTrue(selected.options.languageConfirmed)
        assertEquals("auto",selected.options.language)
        assertEquals("en",languageCode(selected.options.language,"en-US"))
        assertEquals("ar",languageCode(selected.options.language,"ar-EG"))
    }

    @Test fun confirmSurvivesRestartBeforeFinishingGuide(){
        val original=StateData().add(listOf(Item("Leite").addNote("Marca preferida")))
        val confirmed=original.preferences.initialWelcome()!!.confirmLanguage("fr")
        val restored=decode(original.copy(preferences=confirmed.options).encode())
        assertEquals(original.current,restored.current)
        assertEquals("fr",restored.preferences.language)
        assertFalse(restored.preferences.initialWelcome()!!.askLanguage)
        assertTrue(restored.preferences.showAssistantIntro())
    }

    @Test fun skipKeepsConfirmedChoiceAndDiscardsOtherChanges(){
        val selected=Preferences().initialWelcome()!!.confirmLanguage("zh")
        val after=selected.options.afterAssistantIntro(false)
        val changed=selected.copy(options=after.copy(theme="Escuro"))
        val skipped=changed.finish(after,false)
        assertEquals("zh",skipped.language)
        assertEquals("Papel",skipped.theme)
        assertNull(skipped.initialWelcome())
        assertFalse(skipped.showAssistantIntro())
    }

    @Test fun replayOffersChoiceWithoutResettingPreferences(){
        val old=Preferences(language="es",welcomeSeen=true,assistantSeen=true,theme="AMOLED")
        val replay=Welcome(old)
        assertTrue(replay.askLanguage)
        assertEquals("es",replay.options.language)
        val selected=replay.confirmLanguage("bn")
        assertEquals(old.copy(language="bn",languageConfirmed=true),selected.options)
        assertNull(selected.options.initialWelcome())
    }

    @Test fun upgradeDoesNotReplayCompletedGuide(){
        val saved=StateData(preferences=Preferences(language="ru",welcomeSeen=true,assistantSeen=true))
        val json=JSONObject(saved.encode())
        json.getJSONObject("preferences").remove("languageConfirmed")
        val restored=decode(json.toString())
        assertEquals("ru",restored.preferences.language)
        assertNull(restored.preferences.initialWelcome())
        assertFalse(restored.preferences.showAssistantIntro())
    }

    @Test fun translationsContainQuestionAndNoDiagnosticEntries(){
        for(code in languages.keys-setOf("pt","auto")){
            val lines=File("src/main/assets/i18n/$code.tsv").readLines()
            val language=Language(code,lines)
            val question="Qual idioma você quer usar?"
            assertNotEquals(code,question,language.text(question))
            assertTrue(code,language.text(question).isNotBlank())
            assertFalse(code,lines.any{it.startsWith("Diagnóstico\t") || it.startsWith("Clima simulado\t")})
        }
        assertEquals(68,helpTopics.size)
    }

    @Test(expected=IllegalArgumentException::class)
    fun unknownLanguageCannotBeConfirmed(){
        Welcome(Preferences()).confirmLanguage("xx")
    }
}
