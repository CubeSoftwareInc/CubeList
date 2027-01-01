package br.com.cubesoftware.cubelist
import org.junit.Test
import org.junit.Assert.*

class Alpha2Test{
    @Test fun backFromSettingsAndHelp(){
        val nav=Navigation()
        nav.move(Place(),"Listas")
        nav.move(Place("Listas"),"Ajustes")
        nav.move(Place("Ajustes"),"Ajuda")
        nav.move(Place("Ajuda"),"Voz")
        assertEquals("Ajuda",nav.previous().screen)
        assertEquals("Ajustes",nav.previous().screen)
        assertEquals("Listas",nav.previous().screen)
        assertEquals("Lista",nav.previous().screen)
    }
    @Test fun backFromScanner(){
        val nav=Navigation()
        val entry=Place(panel="Importar",shopping=true,filter="Pendentes")
        nav.move(entry,"Scanner")
        assertEquals(entry,nav.previous())
        nav.move(Place(),"Listas")
        nav.move(Place("Listas"),"Despensa")
        nav.move(Place("Despensa"),"Scanner")
        assertEquals("Despensa",nav.previous().screen)
        nav.move(Place("Despensa"),"Lista")
        assertEquals(Place(),nav.previous())
    }
    @Test fun naturalSpeech(){
        val p=parseList("preciso comprar um quilo e meio de carne moída e meia dúzia de ovos, mais 2 caixas de leite integral Italac")
        assertEquals(listOf("Carne moída","Ovo","Leite"),p.map{it.name})
        assertEquals(listOf("1,5 kg","6 un.","2 cx."),p.map{amount(it.qty,it.unit)})
        assertEquals("Integral Italac",p.last().notes.single().text)
    }
    @Test fun message(){
        val p=parseList("Lista de compras: 2x arroz Camil 1kg feijão preto 3 pacotes de macarrão pão de forma 1/2 kg de presunto queijo prato\n- 2x sabonete Dove e papel higiênico")
        assertEquals(listOf("Arroz","Feijão preto","Macarrão","Pão de forma","Presunto","Queijo prato","Sabonete","Papel higiênico"),p.map{it.name})
        assertEquals(listOf("2 un.","1 kg","3 pct.","1 un.","0,5 kg","1 un.","2 un.","1 un."),p.map{amount(it.qty,it.unit)})
        assertEquals("Camil",p[0].notes.single().text)
        assertEquals("Dove",p[6].notes.single().text)
    }
    @Test fun suffixAndCustom(){
        val p=parseList("café 500g arroz 5 kg feijão 2kg leite 3 caixas, 2 esponjas, 1 pano de chão, 1 produto especial, leite sem lactose")
        assertEquals(listOf("Café","Arroz","Feijão","Leite","Esponja","Pano de chão","Produto especial","Leite"),p.map{it.name})
        assertEquals(listOf("500 g","5 kg","2 kg","3 cx.","2 un.","1 un.","1 un.","1 un."),p.map{amount(it.qty,it.unit)})
        assertEquals("Sem lactose",p.last().notes.single().text)
    }
    @Test fun quantitiesInWords(){
        val p=parseList("uma dúzia de ovos, meio litro de leite, dois quilos de arroz, quatro garrafas de água, duas latas de milho, um pacote de papel higiênico")
        assertEquals(listOf("12 un.","0,5 L","2 kg","4 garrafa","2 lata","1 pct."),p.map{amount(it.qty,it.unit)})
    }
    @Test fun milkAndBrand(){
        val p=parseList("me traz 2 leites da marca Italac e 3 detergentes Ypê de limão e sabonete Dove")
        assertEquals(listOf("Leite","Detergente","Sabonete"),p.map{it.name})
        assertEquals(listOf("Italac","Ypê de limão","Dove"),p.map{it.notes.single().text})
    }
    @Test fun longCategories(){
        val p=parseList("🌿 Hortifruti:\n- banana prata\n- batata doce\n- couve-flor\n- maçã fuji\nLimpeza:\n- desinfetante\n- sabão em pó Omo")
        assertEquals(6,p.size)
        assertEquals(listOf("Hortifruti","Hortifruti","Hortifruti","Hortifruti","Limpeza","Limpeza"),p.map{it.cat})
    }
    @Test fun speechAlternatives(){
        val p=voiceChoices(listOf("dois leitões","2 leites", "2 leites"," ", "dois leites"))
        assertEquals("2 leites",p.first())
        assertEquals(3,p.size)
    }
    @Test fun importOldVersion(){
        val original=Shopping("Mercado sábado",listOf(identify("arroz").copy(qty=1.5,unit="kg",checked=true).addNote("Camil").addNote("Tipo 1"),identify("sabonete").addNote("Dove")))
        val copy=parseSharedList(asText(original))!!
        assertEquals(original.name,copy.name)
        assertEquals(2,copy.items.size)
        assertTrue(copy.items[0].checked)
        assertEquals(1.5,copy.items[0].qty,0.0)
        assertEquals(listOf("Camil","Tipo 1"),copy.items[0].notes.map{it.text})
        assertEquals("Higiene",copy.items[1].cat)
        assertNull(parseSharedList("arroz, feijão, leite"))
    }
    @Test fun supermarketWithoutChecklist(){
        val settings=Preferences().toggled("Checklist")
        assertFalse(settings.showChecklist(false))
        assertTrue(settings.showChecklist(true))
        assertFalse(settings.showChecklist(false))
        assertFalse(settings.on("Checklist"))
    }
    @Test fun flowOfShopping(){
        val p=StateData().add(parseList("leite Italac 2 L, arroz 5kg, 2 detergentes"))
        val done=p.edit(p.current.copy(items=p.current.items.mapIndexed{i,it->it.copy(checked=i==0)}))
        assertEquals(2,done.current.items.count{!it.checked})
        val settled=done.finish(false)
        assertEquals(2,settled.current.items.size)
        assertEquals("Italac",settled.history.single().items.single().notes.single().text)
        assertTrue(settled.pantry.isEmpty())
    }
}
