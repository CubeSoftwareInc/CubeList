package br.com.cubesoftware.cubelist
import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate

class CoreTest {
    @Test fun speech(){
        val a=parseList("Compra cinco quilos de arroz Camil, dois detergentes Ypê de limão e três caixas de leite integral")
        assertEquals(listOf("Arroz","Detergente","Leite"),a.map{it.name})
        assertEquals(listOf("5 kg","2 un.","3 cx."),a.map{amount(it.qty,it.unit)})
        assertEquals("Camil",a[0].notes.first().text)
        assertEquals("Ypê de limão",a[1].notes.first().text)
    }
    @Test fun whatsapp(){
        val p=parseList("arroz 5kg feijao 1kg leite 2L banana maçã sabão em pó 1,5 kg")
        assertEquals(6,p.size)
        assertEquals(listOf("5 kg","1 kg","2 L","1 un.","1 un.","1,5 kg"),p.map{amount(it.qty,it.unit)})
        assertEquals(1.5,p.last().qty,0.0)
        assertEquals("Limpeza",p.last().cat)
    }
    @Test fun keep(){
        val a=parseList("Viagem:\n1. toalha\n2. shampoo",InputMode.KEEP)
        assertEquals(listOf("Viagem","Viagem"),a.map{it.cat})
    }
    @Test fun pantry(){
        val s=Stock(identify("arroz").copy(unit="kg",qty=0.5),minimum=0.5,target=3.0,auto=true)
        val d=StateData().saveStock(s).saveStock(s)
        assertEquals(1,d.current.items.size)
        assertEquals(2.5,d.current.items[0].qty,0.0)
        assertEquals(500.0,d.missing(listOf(identify("arroz").copy(qty=1000.0,unit="g"))).first().qty,0.0)
    }
    @Test fun expiry(){
        val s=Stock(identify("iogurte"),expiry="2026-12-31",days=2)
        assertEquals("Vence em 2 dias",s.warning(LocalDate.parse("2026-12-29")))
        assertNull(s.warning(LocalDate.parse("2026-12-28")))
    }
    @Test fun chef(){
        val commands=parseRecipeCommand("vou fazer lasanha para 8 pessoas e quero fazer um sorvete de morango")
        assertEquals(2,commands.size)
        assertEquals(500.0,recipeFor(commands.first().first)!!.forPeople(8).first().qty,0.0)
    }
    @Test fun save(){
        val d=StateData().add(parseList("arroz Camil 2kg")).saveStock(Stock(identify("arroz")))
        assertEquals(d,decode(d.encode()))
    }
    @Test fun weather(){
        val cold=listOf(identify("sorvete"))
        assertTrue(suggestion(31,true,cold).contains("31 °C"))
        assertTrue(suggestion(31,true,cold).contains("chuva"))
        assertEquals("",suggestion(31,false,listOf(identify("arroz"))))
    }
    @Test fun finish(){
        val d=StateData().add(listOf(identify("leite").copy(checked=true), identify("arroz")))
        val after=d.finish(true)
        assertEquals("Leite",after.pantry.first().item.name)
        assertEquals("Arroz",after.current.items.first().name)
        assertEquals(after,after.finish(true))
    }
    @Test fun disabled(){
        val d=StateData().add(parseList("arroz Camil"))
        val p=d.preferences.toggled("Checklist").toggled("Post-its").copy(bar=listOf("Buscar","Colar"),theme="AMOLED")
        val updated=decode(d.copy(preferences=p).encode())
        assertEquals(d.current.items,updated.current.items)
        assertEquals(p,updated.preferences)
    }
    @Test fun mixed(){
        val text="🍓 Frutas:\n1. Banana\n2. Maçã\n🧴 Limpeza:\n- Detergente Ypê\n- Sabão em pó"
        val result=parseList(text)
        assertEquals(4,result.size)
        assertEquals(listOf("Hortifruti","Hortifruti","Limpeza","Limpeza"),result.map{it.cat})
    }
    @Test fun simple(){
        val items=parseList("Chá mate\nPão de queijo\nLeite integral",InputMode.SIMPLE)
        assertEquals(listOf("Chá mate","Pão de queijo","Leite integral"),items.map{it.name})
    }
    @Test fun suffixWithoutPunctuation(){
        val result=parseList("arroz 5kg feijão 1kg leite integral 2L banana maçã 2 detergentes Ypê de limão")
        assertEquals(listOf("5 kg","1 kg","2 L","1 un.","1 un.","2 un."),result.map{amount(it.qty,it.unit)})
    }
    @Test fun prefixWithoutPunctuation(){
        val result=parseList("2kg arroz 1kg feijão 3 litros de leite")
        assertEquals(listOf("2 kg","1 kg","3 L"),result.map{amount(it.qty,it.unit)})
    }
}
