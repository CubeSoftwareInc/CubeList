package br.com.cubesoftware.cubelist

// Dicionário local PT-BR: o nome só é substituído se houver uma correspondência conhecida.
data class Product(val name:String,val cat:String,val sub:String)
private val products= buildMap<String,Product>{
    fun group(cat:String,sub:String,words:String){
        words.split('|').forEach { w ->
            val variants=w.split('/')
            val item=Product(variants.first().title(),cat,sub)
            variants.forEach{put(key(it),item)}
        }
    }
    group("Mercearia","Grãos","arroz integral|arroz parboilizado|arroz branco|arroz arbóreo|feijão preto|feijão carioca|feijão fradinho|feijão vermelho|milho de pipoca|quinoa|canjica|grão-de-bico")
    group("Mercearia","Massas","macarrão instantâneo/miojo|macarrão parafuso|macarrão penne|talharim|nhoque|massa de pastel/massa para pastel|massa de pizza")
    group("Mercearia","Molhos","molho inglês|molho shoyu/shoyu|molho de pimenta|molho branco|molho barbecue|azeite de oliva|óleo de girassol|óleo de milho|óleo de coco|vinagre de maçã|palmito|azeitona/azeitonas|alcaparras")
    group("Mercearia","Básicos","farinha de mandioca|farinha de rosca|farinha de milho|amido de milho/maizena|polvilho doce|polvilho azedo|tapioca|goma de tapioca|mistura para bolo|fermento em pó|fermento biológico|fermento químico|achocolatado|cacau em pó|chocolate em pó|chocolate ao leite|açúcar mascavo|açúcar refinado|açúcar cristal|sal grosso|adoçante|café solúvel|café em pó|filtro de café|chá mate|canela|tempero/temperos|colorau|páprica|cominho|pimenta do reino|pimenta-do-reino|caldo de galinha|caldo de carne|leite de coco|coco ralado|creme de avelã|gelatina|geleia|doce de leite|pipoca|amendoim|castanha/castanhas|castanha de caju|barra de cereal|biscoito de polvilho|biscoito recheado|biscoito de maizena|bolacha de água e sal|cream cracker|wafer|salgadinho/salgadinhos|batata palha")
    group("Hortifruti","Frutas","banana prata|banana nanica|banana da terra|maçã verde|maçã fuji|limão siciliano|tangerina/mexerica/bergamota|maracujá|goiaba|coco|ameixa|acerola|caju|pitaya|jabuticaba|caqui|manga palmer|uva sem semente")
    group("Hortifruti","Verduras e legumes","batata doce/batata-doce|batata inglesa|tomate cereja|cebola roxa|alho poró/alho-poró|couve flor/couve-flor|couve manteiga|chuchu|berinjela|abóbora|aipim|inhame|mandioquinha|vagem|agrião|salsinha|cebolinha|manjericão|hortelã|gengibre|alface americana|alface crespa|cogumelo/cogumelos|rabanete|quiabo")
    group("Frios e laticínios","Queijos e frios","queijo muçarela/queijo mussarela|queijo minas|queijo prato|queijo parmesão|queijo coalho|queijo branco|queijo minas frescal|queijo cheddar|ricota|cream cheese|queijo cottage|requeijão cremoso|presunto fatiado|blanquet|peito de peru defumado")
    group("Frios e laticínios","Laticínios","iogurte natural|iogurte grego|bebida láctea|leite fermentado|leite de amêndoas|leite de soja|manteiga com sal|manteiga sem sal|creme de leite fresco|chantilly")
    group("Açougue","Carnes","carne de porco|carne de sol|carne seca|carne de panela|carne bovina|carne suína|filé mignon|contrafilé/contra filé|maminha|coxão mole|coxão duro|acém|cupim|músculo|lombo|pernil|bisteca|costelinha|linguiça calabresa|calabresa|linguiça toscana|sobrecoxa/sobrecoxas|coxa de frango|coxa e sobrecoxa|asa de frango|frango inteiro|frango desfiado|filé de peito|frango a passarinho")
    group("Peixaria","Peixes","filé de peixe|filé de tilápia|bacalhau|merluza|pescada|lula|polvo")
    group("Padaria","Pães","pão integral|pão de hot dog|pão de hambúrguer|pão de alho|pão de leite|pão de sal|bisnaguinha|croissant|rosca|pão de cachorro quente|pão australiano")
    group("Limpeza","Casa","limpador multiuso|limpa vidros|água de lavadeira|sabão de coco|limpador|lustra móveis|desengordurante|desengraxante|inseticida|repelente|desodorizador|papel alumínio|filme plástico|guardanapo/guardanapos|pano de chão|pano de prato|bucha/buchas|rodo|balde|luva/luvas|sacos de lixo|saco para lixo|papel filme|copo descartável|fósforo/fósforos")
    group("Limpeza","Roupas","lava roupas/lava-roupas|tira manchas/tira-manchas|sabão para roupas|sabão de lavar roupa|amaciante de roupas|cloro|anil")
    group("Higiene","Pessoal","sabonete líquido|sabonete em barra|lenço umedecido/lenços umedecidos|fio dental|enxaguante bucal|escova dental|pasta dental|creme de pentear|creme para pentear|creme de barbear|barbeador|lâmina/lâminas|cotonete/cotonetes|algodão|protetor solar|hidratante|talco|gel de cabelo|máscara capilar|sabonete íntimo")
    group("Bebidas","Não alcoólicas","água sem gás|água tônica|refrigerante de cola|coca cola zero/coca-cola zero|guaraná antarctica|suco de uva|suco de laranja|suco de maçã|suco de maracujá|energético|isotônico|chá gelado|soda|fanta|sprite|pepsi")
    group("Bebidas","Outras","cerveja sem álcool|vinho tinto|vinho branco|espumante|sidra")
    group("Pets","Cuidados","areia para gato|areia sanitária|tapete higiênico|sachê para gato|ração para gato|ração para cachorro")
    group("Casa","Utilidades","pilha/pilhas|bateria/baterias|lâmpada/lâmpadas|toalha/toalhas|fita adesiva|sacola/sacolas|vela/velas|pote plástico|carvão|gelo|filtro de água")
    group("Mercearia","Grãos","arroz|feijão/feijões|lentilha|grão de bico|milho|ervilha")
    group("Mercearia","Massas","massa de lasanha/massa para lasanha|macarrão|espaguete|massa|lasanha")
    group("Mercearia","Molhos","molho de tomate|extrato de tomate|maionese|ketchup|mostarda|azeite|óleo/óleo de soja|vinagre")
    group("Mercearia","Básicos","sal|açúcar|farinha de trigo|farinha|fubá|fermento|aveia|café/cafés|chá|leite em pó|leite condensado|chocolate|biscoito/biscoitos|bolacha/bolachas|mel|granola|pimenta|orégano|atum|sardinha")
    group("Hortifruti","Frutas","banana/bananas|maçã/maçãs|morango/morangos|limão/limões|laranja/laranjas|abacaxi|uva/uvas|melão|melancia|pera/peras|mamão|manga|abacate|kiwi|pêssego")
    group("Hortifruti","Verduras e legumes","alface|tomate/tomates|cebola/cebolas|alho|batata/batatas|cenoura/cenouras|brócolis|couve|repolho|pimentão|pepino|abobrinha|salsa|coentro|cheiro verde|mandioca|beterraba|rúcula|espinafre")
    group("Frios e laticínios","Queijos e frios","muçarela/mussarela/mozzarella|queijo/queijos|queijo ralado|presunto|mortadela|peito de peru|salame|requeijão")
    group("Frios e laticínios","Laticínios","leite/leites|leite uht|iogurte/iogurtes|manteiga|margarina|creme de leite|nata")
    group("Açougue","Carnes","carne moída|carne|picanha|alcatra|bife|patinho|costela|bacon|linguiça|salsicha|frango|peito de frango|filé de frango|coxinha da asa")
    group("Peixaria","Peixes","peixe|salmão|tilápia|camarão")
    group("Congelados","Sobremesas","sorvete/sorvetes|picolé|açaí")
    group("Congelados","Pratos","pizza|hambúrguer|batata congelada|nuggets")
    group("Padaria","Pães","pão/pães|pão de forma|pão francês|pão de queijo|bolo|torrada")
    group("Mercearia","Ovos","ovo/ovos|ovo caipira/ovos caipiras|ovo de codorna/ovos de codorna")
    group("Limpeza","Louças","detergente/detergentes|detergente líquido|detergente de louça|esponja/esponjas|sabão em barra")
    group("Limpeza","Roupas","sabão em pó|sabão líquido|sabão|amaciante|alvejante")
    group("Limpeza","Casa","água sanitária|desinfetante|limpa vidro|álcool|multiuso|saco de lixo|papel toalha|vassoura")
    group("Higiene","Pessoal","sabonete/sabonetes|desodorante|shampoo/xampu|condicionador|pasta de dente/creme dental|escova de dente|papel higiênico|fio dental|absorvente|fralda/fraldas")
    group("Bebidas","Não alcoólicas","água/aguas|água com gás|água mineral|suco/sucos|refrigerante/refrigerantes|coca cola/coca-cola/coca|guaraná|água de coco")
    group("Bebidas","Outras","vinho|cerveja/cervejas")
    group("Pets","Alimentação","ração|petisco")
}
val categories=products.values.map{it.cat}.distinct()+listOf("Outros")
val subcategories=products.values.groupBy{it.cat}.mapValues{(_,p)->p.map{it.sub}.distinct()}
fun identify(name:String):Item {
    val p=products[key(name)]
    return Item(p?.name?:name.title(),cat=p?.cat?:"Outros",sub=p?.sub?:"")
}
private val digits=mapOf("um" to 1.0,"uma" to 1.0,"dois" to 2.0,"duas" to 2.0,"tres" to 3.0,"quatro" to 4.0,"cinco" to 5.0,"seis" to 6.0,"sete" to 7.0,"oito" to 8.0,"nove" to 9.0,"dez" to 10.0,"meio" to 0.5,"meia" to 0.5,"duzia" to 12.0)
private val aliases=mapOf("kg" to "kg","quilo" to "kg","quilos" to "kg","kilo" to "kg","kilos" to "kg","g" to "g","gramas" to "g","grama" to "g","litro" to "L","litros" to "L","und" to "un.","unid" to "un.","mililitro" to "ml","duzias" to "dz.","dz" to "dz.","l" to "L","ml" to "ml","mililitros" to "ml","un" to "un.","unidades" to "un.","unidade" to "un.","pacote" to "pct.","pacotes" to "pct.","pct" to "pct.","caixa" to "cx.","caixas" to "cx.","cx" to "cx.","garrafas" to "garrafa","garrafa" to "garrafa","latas" to "lata","lata" to "lata","macos" to "maço","maco" to "maço","dente" to "dente","dentes" to "dente","potes" to "pote","pote" to "pote")
private val brands = setOf("camil","italac","ype","nescau","nestle","omo","tio","pinho","minuano","piracanjuba","qualy","sadia","perdigao","seara","heinz","pilao","bauducco","danone","ninho","vigor","parmalat","barilla","batavo","dove","colgate","comfort","downy","quata","danoninho","brilhante","melitta","nescafe","hellmanns","bom","veja","italia","coqueiro")
private val moreBrands=setOf("catarinense","prato","sol","garoto","lacta","perdigao","aurora","frimesa","president","portobello","milka","cafe","cocamar","liza","sinha","forder","vigor","elefante","pomarola","predilecta","quero","panco","pullman","wickbold","nissin","adria","renata","leao","bem","3","coracoes","três","tres","trescoracoes","fort","flor","barilla","clara","bombril","limpol","seda","pantene","nivea","palmolive","oral","rexona","lux","johnson","neve","personal","scott","pampers","huggies","mr","sanol","veja","qboa","candida","ype","corona","heineken","skol","brahma","antarctica","guaravita","del","valle","toddynho","toddy","nescau","santa","clara","tang","trident","pedigree","whiskas","golden","premier","friskies","super","bom","coca","coca-cola","acucar","uniao","caravelas","terra","fina","tio")
private val heads = mapOf("frutas" to ("Hortifruti" to "Frutas"),"legumes" to ("Hortifruti" to "Verduras e legumes"),"laticinios" to ("Frios e laticínios" to "Laticínios"),"frios" to ("Frios e laticínios" to "Queijos e frios"),"carnes" to ("Açougue" to "Carnes"))
enum class InputMode(val label:String) { SMART("Inteligente"), KEEP("Manter grupos"), SIMPLE("Simples") }
fun parseList(text:String,mode:InputMode=InputMode.SMART):List<Item> {
    val result=mutableListOf<Item>()
    var header:Pair<String,String>?=null
    val normalized=if(mode==InputMode.SIMPLE)text else text
        .replace(Regex("""(?iu)\b(?:lista (?:de )?compras|lista do mercado|anota(?: aí)?|coloca(?: na lista)?|adiciona(?: na lista)?|vou precisar de|preciso de|me traz|me dá|quero comprar|comprar|bota(?: na lista)?|não esquece(?: de)?|faltou|mais)\b\s*[:\-]?""")," ")
        .replace(Regex("""(?iu)\b(um|uma|meia|duas|dois|três|tres|[0-9]+)\s+d[uú]zias?\b""")){m->
            val x=key(m.groupValues[1]);num(12*(digits[x]?:readQty(x)?:1.0))
        }
        .replace(Regex("""(?iu)\b(\d+|um|uma|dois|duas|tr[eê]s|quatro|cinco)\s+(quilos?|kilos?|litros?|kg|l)\s+e\s+mei[oa]\b""")){m->
            val x=key(m.groupValues[1]);num((digits[x]?:readQty(x)?:1.0)+0.5)+" "+m.groupValues[2]
        }
        .replace(Regex("""(?iu)\b(\d+)\s*/\s*(\d+)\b""")){m->
            val denominator=m.groupValues[2].toDoubleOrNull()?:0.0
            val value=(m.groupValues[1].toDoubleOrNull()?:0.0)/denominator
            if(value.isFinite() && value in 0.001..9999999.0)num(value) else m.value
        }
        .replace(Regex("""(?iu)(?<=\d)\s*[x×](?=\s|[\p{L}]|$)""")," un. ")
        .replace(Regex("""(?iu)\b(?:meu |minha )?lista\s*:\s*"""),"")
        .replace(Regex("""(?iu)\b(p[aã]es de forma|p[aã]es de queijo|p[aã]es franceses|p[aã]es de sal|p[aã]es de alho|p[aã]es de leite)\b""")){m->
            m.value.replace(Regex("(?iu)p[aã]es"),"pão").replace(Regex("(?iu)franceses"),"francês")
        }
        .replace(Regex("""(?iu)\b(\d+)\s*(?:unidades?|un|und|uns|unid)\.?"""),"$1 un ")
        .replace(Regex("""(?iu)\b(?:uma? |um )?d[uú]zias?\b"""),"12")
        .replace(Regex("""(?iu)\b(?:2|tr[eê]s|3)\s+corac(?:oes|ões)\b"""),"TrêsCorações")
        .replace(Regex("""(?iu)\b(papel higi[eê]nico|papel toalha)\s+(?:com )?(\d+)\s+rolos?\b"""),"$1 com $2 rolos")
        .replace(Regex("""(?iu)\b([0-9]+)\s*(?:-|–|—)\s*(?=[\p{L}])"""),"$1 ")
    val lines=normalized.replace(Regex("(?<!\\d),|,(?!\\d)|[;•|\\n\\r]+"),"\n").lines()
    for(line in lines){
        var raw=line.replace(Regex("^\\s*(?:[0-9]+[.)]\\s*|[-*✓☑✅□▪]+\\s*|\\[[ xX]\\]\\s*)"),"")
            .replace(Regex("^[^\\p{L}\\d]+"),"").trim().trimEnd('*')
        if(raw.isBlank())continue
        val heading=key(raw.substringBefore(':').trim('*',' ')).trimEnd(':')
        val group=heads[heading]?:categories.find{key(it)==heading}?.let{it to ""}
        if(group!=null && (':' in raw || heading !in products) || mode==InputMode.KEEP && raw.endsWith(':')){
            header=group?:(raw.trimEnd(':').title() to "")
            raw=raw.substringAfter(':',"").trim()
            if(raw.isEmpty())continue
        }
        val parsed=if(mode==InputMode.SIMPLE) listOf(Item(raw.title())) else splitProducts(raw)
        result+=parsed.map{if(header!=null && (mode==InputMode.KEEP || it.cat=="Outros" && mode==InputMode.SMART)) it.copy(cat=header.first,sub=header.second) else it}
    }
    return colorizeNotes(result)
}
private fun splitProducts(line:String):List<Item>{
    val words=Regex("""\d+(?:[.,]\d+)?|[\p{L}]+(?:-[\p{L}]+)?""").findAll(line).map{it.value}.toList()
    val k=words.map(::key)
    fun number(i:Int):Double? = k.getOrNull(i)?.let{digits[it]?:readQty(it)}?.takeIf{it>0.0}
    fun product(i:Int):Pair<Product,Int>? {
        for(len in minOf(4,k.size-i) downTo 1){
            products[k.subList(i,i+len).joinToString(" ")]?.let{return it to len}
        }
        return null
    }
    fun prefix(i:Int):Boolean {
        if(number(i)==null)return false
        var j=i+1
        if(k.getOrNull(j) in aliases)j++
        if(k.getOrNull(j)=="de")j++
        return product(j)!=null
    }
    val output=mutableListOf<Item>()
    var i=0
    var preferSuffix=false
    while(i<k.size){
        if(k[i] in setOf("me","vou","queria","compra","comprando","precisamos","nossa","e","comprar","compra","pegue","pega","traz","preciso","quero","adicionar","adicione","de","o","a","os","as","tambem","lista","compras","para","por","favor")){i++;continue}
        var q=number(i)
        var unit:String?=null
        if(q!=null){
            i++
            unit=aliases[k.getOrNull(i)]
            if(unit!=null)i++
            if(k.getOrNull(i)=="de")i++
        }
        if(i==k.size)break
        val p=product(i)
        if(output.isEmpty())preferSuffix=q==null
        val start=i
        if(p!=null)i+=p.second else {
            i++
            while(i<k.size && product(i)==null && !prefix(i) && k[i]!="e" && number(i)==null)i++
        }
        val name=p?.first?.name ?: words.subList(start,i).joinToString(" ").title()
        val extra=mutableListOf<String>()
        while(i<k.size){
            val suffix=preferSuffix && q==null && number(i)!=null && k.getOrNull(i+1) in aliases && k.getOrNull(i+2)!="de"
            if(k[i]=="com" && number(i+1)!=null && k.getOrNull(i+2) in setOf("rolo","rolos","folhas","unidades","un","ml","g","kg","l")){
                extra+=words.subList(i,i+3);i+=3;continue
            }
            if(k[i] in setOf("da","do","marca") && k.getOrNull(i+1)=="marca"){i++;continue}
            if(k[i]=="trescoracoes"){extra+="Três Corações";i++;continue}
            if(prefix(i) && !suffix)break
            if(k[i]=="e" && (product(i+1)!=null || number(i+1)!=null)){i++;break}
            if(k[i]=="e" && p==null){i++;break}
            if(k[i] in setOf("so","somente","apenas","se","mas","preferencia","sem","com","de","da","do","marca","sabor","tipo","para","e")){
                extra+=words[i++];continue
            }
            if(number(i)!=null && q==null){
                q=number(i++)
                unit=aliases[k.getOrNull(i)]
                if(unit!=null)i++
                continue
            }
            if(extra.lastOrNull()?.let(::key) in setOf("de","sabor","com","sem","para","da","do","marca") && product(i)!=null){extra+=words[i++];continue}
            if(product(i)!=null || number(i)!=null)break
            extra+=words[i++]
        }
        val comment=extra.joinToString(" ").replace(Regex("(?i)^(?:da marca|marca|da|do) +"),"").trim().trimEnd(' ')
        val found=identify(name).copy(qty=q?:1.0,unit=unit?:"un.")
        output+=if(comment.isNotEmpty()) found.addNote(comment.title(),if(extra.any{key(it) in brands || key(it) in moreBrands})1 else 0) else found
    }
    return output
}
fun parseRecipeCommand(text:String):List<Pair<String,Int>> {
    val clean=key(text)
    if(!Regex("""\b(?:vou fazer|quero fazer|quero preparar|vou preparar|receita|ingredientes|cozinhar|fazer)\b""").containsMatchIn(clean))return emptyList()
    return clean.split(Regex("""\s+(?:e (?:tambem )?(?:vou |quero |vou querer )?(?:fazer |preparar )?|depois )|[,;]""")).mapNotNull{phrase->
        val name=phrase.substringBefore(" para ").replace(Regex("""^.*?\b(?:fazer|preparar|cozinhar|receita de|ingredientes (?:para|de))\s+"""),"")
            .replace(Regex("^(um|uma|o|a) "),"").trim()
        if(name.isEmpty())null else name to (phrase.substringAfter(" para ","").substringBefore(' ').let{it.toIntOrNull()?:digits[it]?.toInt()}?:4).coerceIn(1,80)
    }
}
