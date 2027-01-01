package br.com.cubesoftware.cubelist

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class Alpha7Test {
    @Test fun previousInstallKeepsAllDataAndCanSeeGuide(){
        val original=StateData(preferences=Preferences(theme="Escuro",city="Niterói",intensity=85,
            bar=listOf("Voz","Mural","Scanner")).toggled("Sons"))
            .add(listOf(Item("Leite").addNote("Integral")))
            .saveStock(Stock(Item("Café",qty=2.0)))
        val json=JSONObject(original.encode())
        json.getJSONObject("preferences").remove("welcomeSeen")
        val old=decode(json.toString())
        assertFalse(old.preferences.welcomeSeen)
        assertEquals(original,old)
        val next=old.copy(preferences=Welcome(old.preferences).finish(old.preferences,false))
        assertEquals(next,decode(next.encode()))
        assertTrue(decode(next.encode()).preferences.welcomeSeen)
        assertEquals(original,next.copy(preferences=original.preferences))
    }

    @Test fun skipDiscardsChangesEvenWhenReplaying(){
        val saved=Preferences(welcomeSeen=true,theme="AMOLED").toggled("Post-its")
        val draft=Welcome(saved.copy(theme="Papel").toggled("Sons"),2)
        assertEquals(saved,draft.finish(saved,false))
        assertEquals(draft.options,draft.finish(saved,true))
    }

    @Test fun finishOnlyChangesSelectedOptions(){
        val saved=Preferences(city="Rio de Janeiro",intensity=50,bar=listOf("Voz","Despensa"))
        val draft=Welcome(saved.copy(theme="Escuro").toggled("Checklist").toggled("Vibração"),2)
        val final=draft.finish(saved,true)
        assertEquals("Escuro",final.theme)
        assertFalse(final.on("Checklist"))
        assertFalse(final.on("Vibração"))
        assertTrue(final.welcomeSeen)
        assertEquals(saved,final.copy(theme=saved.theme,off=saved.off,welcomeSeen=false))
    }

    @Test fun settingsAndShortcutsHaveExplanations(){
        val ids=settingGroups.flatMap{it.second}+welcomeOptions+allBar.map{shortcutTopics[it]?:it}+
            InputMode.entries.map{it.label}+listOf("Aparência","Barra inferior","Mostrar barra","Nomes dos botões",
                "Estilo da barra","Restaurar padrão","Balanço","Sobre","Cor do post-it","Fixação","Largura",
                "Altura mínima","Fonte","Inclinação","Validade")
        ids.forEach{assertTrue(it,helpTopics.getValue(it).isNotBlank())}
        assertEquals(helpGroups.values.sumOf{it.size},helpTopics.size)
        assertTrue(welcomeOptions.all{feature->settingGroups.any{feature in it.second}})
    }

    @Test fun searchIsAccentInsensitiveAndLooksInsideDescriptions(){
        assertTrue(searchHelp("  REPOSICAO ").values.any{"Usar para reposição da despensa" in it})
        assertTrue(searchHelp("Android ditado").values.any{"Voz" in it})
        assertTrue(searchHelp("zzz_404").isEmpty())
        assertEquals(helpGroups,searchHelp("   "))
        assertEquals(helpGroups,searchHelp(""))
    }

    @Test fun spokenBrandDoesNotAlterUnrelatedWords(){
        assertEquals("Ypê de limão",speechProducts("dois detergentes i pê de limão",true).single().notes.single().text)
        assertEquals("Pipê",speechProducts("pipê",true).single().name)
    }
}
