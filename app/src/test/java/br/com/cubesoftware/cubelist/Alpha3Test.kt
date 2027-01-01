package br.com.cubesoftware.cubelist
import org.junit.Test
import org.junit.Assert.*

class Alpha3Test {
    @Test fun uniqueColorsBeforeRepeating(){
        val items=List(9){Item("Produto $it").addNote("Marca $it")}
        val colors=StateData().add(items).current.items.map{it.notes.single().color}
        assertEquals(7,colors.take(7).distinct().size)
        assertEquals(colors[0],colors[7])
        assertEquals(colors[1],colors[8])
    }
    @Test fun manualColorIsKept(){
        val first=Item("Arroz",notes=listOf(Note("Camil",color=4,manualColor=true)))
        val data=StateData().add(listOf(first)).add(parseList("leite Integral Italac, café Pilão"))
        assertEquals(4,data.current.items.first().notes.single().color)
        assertEquals(3,data.current.items.map{it.notes.single().color}.distinct().size)
        assertEquals(data,decode(data.encode()))
        val ordered=data.edit(data.current.copy(items=data.current.items.reversed().map{it.copy(checked=true)}))
        assertEquals(data.current.items.reversed().map{it.notes},ordered.current.items.map{it.notes})
    }
    @Test fun preserveOldColorsWhenAdding(){
        val original=Shopping("Mercado",listOf(Item("Um",notes=listOf(Note("A",3))),Item("Dois",notes=listOf(Note("B",1)))))
        val result=StateData(listOf(original)).add(listOf(identify("pão").addNote("Integral")))
        assertEquals(listOf(3,1,0),result.current.items.map{it.notes.single().color})
        assertEquals(2,result.current.nextPaperColor())
    }
    @Test fun noNotesDoNotTakeColors(){
        val p=parseList("arroz Camil, leite, detergente Ypê, maçã, café Pilão")
        assertEquals(5,p.size)
        assertEquals(listOf(0,1,2),p.flatMap{it.notes}.map{it.color})
    }
    @Test fun partialIsNotDuplicated(){
        val d=Dictation().start().heard("dois").heard("dois litros").heard("dois litros de leite")
        assertEquals("dois litros de leite",d.text)
        val final=d.finish(listOf("dois litros de leite integral"))
        assertEquals("dois litros de leite integral",final.text)
        assertFalse(final.active)
        assertEquals(final,final.finish(listOf("resultado tardio")))
    }
    @Test fun speechInParts(){
        val first=Dictation().start().finish(listOf("arroz Camil"))
        val next=first.start().heard("dois detergentes").finish(listOf("dois detergentes Ypê","dois detergentes Minuano"))
        assertEquals("arroz Camil\ndois detergentes Ypê",next.text)
        val chosen=next.pick("dois detergentes Minuano")
        assertEquals("arroz Camil\ndois detergentes Minuano",chosen.text)
        assertEquals(2,speechProducts(chosen.text,true).size)
    }
    @Test fun preserveTextOnError(){
        val d=Dictation(saved="arroz").start().heard("café")
        assertEquals("arroz\ncafé",d.finish(emptyList()).text)
        assertEquals("arroz",d.cancel().text)
        assertEquals("arroz",d.cancel().heard("erro").text)
        assertEquals("arroz",d.cancel().start().finish(emptyList()).text)
    }
    @Test fun protectOriginalTranscription(){
        val transcript=voiceChoices(listOf("café Pilão","café e pão e leite"))
        assertEquals("café Pilão",transcript.first())
        val alternative=voiceChoices(listOf("dois leitões","quatro leites"))
        assertEquals("dois leitões",alternative.first())
    }
    @Test fun spokenWeightAndBrand(){
        val p=speechProducts("coloca na minha lista duzentos gramas de queijo prato e meio quilo de carne moída e dois detergentes i pê de limão",true)
        assertEquals(listOf("Queijo prato","Carne moída","Detergente"),p.map{it.name})
        assertEquals(listOf("200 g","0,5 kg","2 un."),p.map{amount(it.qty,it.unit)})
        assertEquals("Ypê de limão",p.last().notes.first().text)
    }
    @Test fun dictatedPunctuation(){
        val p=speechProducts("anota aí 1 vírgula 5 litro de leite ita lac vírgula arroz camil próximo item três ovos",true)
        assertEquals(listOf("Leite","Arroz","Ovo"),p.map{it.name})
        assertEquals(listOf("1,5 L","1 un.","3 un."),p.map{amount(it.qty,it.unit)})
        assertEquals("Italac",p.first().notes.first().text)
    }
    @Test fun simpleModeKeepsWords(){
        assertEquals(listOf("Leite integral","Dois pães"),speechProducts("leite integral\ndois pães",false).map{it.name})
    }
    @Test fun oldNotesStillDecode(){
        val note=Note("Marca",color=6)
        val raw=note.json().apply{remove("manualColor")}
        assertEquals(note,raw.note())
    }
}
