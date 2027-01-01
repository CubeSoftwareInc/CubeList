package br.com.cubesoftware.cubelist

/** O guia, os botões de informação e a busca usam os mesmos textos. */
val helpGroups = linkedMapOf(
    "Listas e compras" to linkedMapOf(
        "Lista" to "Toque em Adicionar à lista para escrever ou colar produtos. Toque no nome para editar e na caixa para marcar o que já comprou.",
        "Minhas listas" to "Abra o menu no canto superior esquerdo para trocar de lista. Use Nova lista para separar o supermercado da farmácia, por exemplo.",
        "Nova lista" to "Dê um nome à lista. Se quiser, defina um orçamento e escolha se ela recebe os produtos que faltam na despensa.",
        "Opções da lista" to "No menu de três pontos você pode editar o orçamento, compartilhar a lista, acessar outros recursos e abrir os Ajustes.",
        "Editar lista e orçamento" to "Troque o nome ou defina um limite de gastos. Para ver o total, ative Preços e preencha o preço de cada produto.",
        "Adicionar à lista" to "Digite ou cole vários produtos de uma vez. Experimente “2 litros de leite, arroz 5 kg, café Pilão”. Confira os itens antes de adicionar.",
        "Colar texto" to "Copie uma mensagem, abra Adicionar à lista e toque em Colar texto. Você também pode usar Compartilhar em outro app e escolher o CubeList.",
        "Novo produto" to "Preencha o nome, a quantidade e a unidade. Você pode informar o preço e adicionar uma observação, como a marca preferida.",
        "Editar produto" to "Toque no nome de um produto para mudar a quantidade, o preço ou as observações. No modo supermercado, saia dele antes de editar.",
        "Revisar itens" to "Toque em um item para corrigir os dados ou no X para tirá-lo da prévia. Nada entra na lista até você confirmar.",
        "Buscar" to "Procure por produto ou marca. Toque em um resultado para abrir a lista correspondente ou filtre a lista atual por nome, categoria ou observação.",
        "Modo supermercado" to "Toque em qualquer parte da linha para marcar um produto. Escolha Pendentes para ver só o que falta. Use Sair para voltar à edição.",
        "Finalizar compra" to "Marque os produtos comprados e confirme em Finalizar compra. Os pendentes ficam na lista. Você pode enviar os comprados à despensa.",
        "Adicionar à despensa" to "Ao confirmar a compra, os produtos marcados entram na despensa. O CubeList soma quantidades compatíveis quando o produto já existe sem validade cadastrada.",
        "Compras anteriores" to "Abra Minhas listas para consultar compras finalizadas com o Histórico ativo. Use Reutilizar na lista atual para revisar os produtos antes de adicioná-los.",
        "Limpar lista" to "A lixeira remove todos os produtos e post-its da lista atual, inclusive os ocultos por filtros. A lista continua existindo. Confira antes de confirmar.",
        "Compartilhar" to "Envie uma cópia em texto pelos aplicativos do celular. Os preços, o orçamento e a despensa não vão junto. A cópia não se atualiza automaticamente."
    ),
    "Recursos" to linkedMapOf(
        "Voz" to "Toque em Falar para abrir o ditado do Android. Diga “dois pacotes de arroz e três maçãs”. Continue ditando ou corrija o texto e toque em Revisar itens.",
        "Scanner" to "Aponte a câmera para o código de barras ou use Digitar código. Confira o produto e a quantidade antes de adicionar à lista ou à despensa.",
        "Identificar produto" to "O CubeList procura o código no catálogo do aparelho e, com Consultas online, no Open Food Facts. Se não encontrar, digite o nome.",
        "Receitas" to "Escolha uma receita do app ou pesquise online. Toque em Revisar ingredientes para enviar os produtos à lista. Confira as medidas nos post-its das receitas online. O CubeList usa o Google Tradutor para traduzir receitas no aparelho.",
        "Descontar o que já tenho" to "Para receitas do app, o CubeList desconta da compra as quantidades disponíveis na despensa. Nas receitas da internet, confira as medidas manualmente.",
        "Despensa" to "Registre o que tem em casa e ajuste o estoque com + e −. Toque no produto para definir a validade, o mínimo e a quantidade ideal.",
        "Produto na despensa" to "Em Avisar em, defina o mínimo. Em Estoque ideal, informe quanto quer ter em casa. Se tiver 1 pacote e o ideal for 3, a reposição será de 2.",
        "Usar para reposição da despensa" to "Escolha qual lista recebe as reposições. Para mudar o destino, abra a lista desejada e entre em Editar lista e orçamento.",
        "Repor automaticamente ao atingir o mínimo" to "Quando a quantidade chegar ao mínimo ou ficar abaixo dele, o CubeList adiciona o que falta para chegar ao ideal, sem repetir um produto já pendente.",
        "Validade" to "Escolha a data no calendário e quantos dias antes quer receber o aviso. Para receber alertas fora do app, ative Notificações.",
        "ListAssistant" to "Toque no mascote para ver outra dica. O X fecha só o balão. Em Ajustes, você pode mudar o tamanho, ajustar o volume ou desligar o assistente. Ele não aparece no modo supermercado.",
        "Dicas automáticas" to "O ListAssistant avisa quando encontra algo útil na lista, como um produto repetido ou um gasto acima do orçamento. Desative para receber dicas só quando tocar no mascote.",
        "CubeSmart" to "Mostra sugestões de clima e organização das compras. Toque em Clima no balão do ListAssistant ou em Clima e compras no menu da lista.",
        "Tamanho do mascote" to "Ajusta o tamanho do ListAssistant. Em telas pequenas ele se adapta ao espaço disponível.",
        "Volume da fala" to "Regula só a voz do ListAssistant. Em 0%, o mascote fica em silêncio. O ajuste Sons também controla a voz.",
        "Clima e compras" to "Digite uma cidade do Brasil ou peça a localização aproximada. Com Consultas online, o CubeList usa o clima para sugerir cuidados com as compras.",
        "Refrigerados por último" to "Reorganiza a lista para deixar os produtos refrigerados perto do fim e os congelados por último, sem apagar itens.",
        "Consultas online" to "Permite buscar receitas, consultar o clima e identificar códigos de barras fora do catálogo local. O ditado do Android pode usar internet independentemente deste ajuste.",
        "Notificações" to "Com a Despensa ativa, receba avisos de estoque baixo e de validade. O Android pode pedir permissão e atrasar a verificação periódica."
    ),
    "Ajustes da lista" to linkedMapOf(
        "Ajustes" to "Escolha o tema e os recursos que quer usar. Para aprender a usar uma função, toque no ⓘ ao lado dela ou pesquise em Ajuda.",
        "Checklist" to "Mostra as caixas de seleção na lista comum. Mesmo com esta opção desligada, você pode marcar produtos no modo supermercado.",
        "Categorias" to "Agrupa os produtos por seção, como Hortifruti e Limpeza. Toque no título de uma seção para recolhê-la fora do modo supermercado.",
        "Subcategorias" to "Divide cada categoria em grupos menores, como Frutas e Verduras. Para vê-los, deixe Categorias ligado.",
        "Organização" to "Interpreta quantidades, unidades, marcas e categorias no texto ou no ditado. Desligue para usar uma linha por produto.",
        "Inteligente" to "Separa os produtos e tenta identificar o que comprar. Por exemplo, “2 detergentes Ypê de limão” cria um item com a marca e o tipo na observação.",
        "Manter grupos" to "Use títulos com dois-pontos, como “Feira:”, seguidos pelos produtos em linhas separadas. O CubeList mantém esses grupos ao importar.",
        "Simples" to "Cada linha vira um produto. O nome é mantido sem interpretar quantidades ou marcas. Use para listas que já estão separadas.",
        "Preços" to "Informe o preço por unidade ao editar cada produto. O total considera a quantidade. Defina o orçamento nas opções da lista.",
        "Histórico" to "Guarda os itens comprados ao finalizar a compra. Desligar impede novos registros, mas não apaga as compras anteriores."
    ),
    "Post-its e efeitos" to linkedMapOf(
        "Post-its" to "Guarde marcas, sabores ou dicas como notas coloridas. Desligar oculta as notas sem apagá-las. No modo supermercado, aparecem como texto.",
        "Mural" to "Veja os post-its da lista atual. Use o + ao lado do produto para adicionar uma nota ou toque em uma nota para editá-la.",
        "Post-it" to "Escreva a observação, escolha a cor e ajuste o papel. Toque em Colar post-it para salvar. Você pode editar a nota depois.",
        "Cor do post-it" to "O CubeList distribui as cores automaticamente. Toque em uma cor para fixá-la nesta nota.",
        "Fixação" to "Escolha entre fita, alfinete, clipe ou nenhum enfeite. A escolha muda apenas a aparência da nota.",
        "Largura" to "Ajuste a largura do papel. Textos mais longos ocupam mais linhas em notas estreitas.",
        "Altura mínima" to "Define o espaço mínimo do papel. Se o texto precisar de mais espaço, o post-it cresce.",
        "Fonte" to "Ajuste o tamanho das letras desta nota sem mudar o texto do resto do aplicativo.",
        "Inclinação" to "Gire o papel para a esquerda ou para a direita. Use zero para deixá-lo reto.",
        "Animações" to "Controla os movimentos da interface, do mascote, a colagem dos post-its e os confetes ao confirmar uma compra.",
        "Colagem" to "Anima a entrada de um post-it novo. Para ver o efeito, mantenha Animações ligado.",
        "Física" to "Faz os post-its reagirem ao movimento do celular quando Animações está ativo. No Mural, use Balançar para testar.",
        "Balanço" to "Regula a intensidade do movimento dos post-its. Valores maiores produzem mais balanço.",
        "Vibração" to "Dá um toque de vibração quando você marca ou desmarca um produto, se o aparelho permitir.",
        "Sons" to "Ativa os sons de clique, escrita, colagem, marcação, conclusão e a voz do ListAssistant. O som de conclusão toca após confirmar a compra."
    ),
    "Aparência e atalhos" to linkedMapOf(
        "Aparência" to "Escolha Papel para um fundo claro, Escuro para um tom grafite ou AMOLED para um fundo preto.",
        "Barra inferior" to "Escolha até seis atalhos. Use as setas para mudar a ordem e o X para tirar um botão. Remover um atalho não desativa a função.",
        "Mostrar barra" to "Exibe os atalhos na lista, na despensa e no mural. Se ocultar a barra, use o menu de três pontos ou Minhas listas para navegar.",
        "Nomes dos botões" to "Mostra o nome de cada atalho abaixo do ícone na barra inferior.",
        "Estilo da barra" to "Flutuante usa uma faixa oval. Arredondada tem cantos suaves. Minimalista remove a borda e a sombra.",
        "Restaurar padrão" to "Restaura os atalhos, a ordem e o estilo da barra. Não altera suas listas ou os demais ajustes.",
        "Sobre" to "Aqui você encontra a versão instalada, a mensagem do desenvolvedor e os créditos do CubeList."
    )
)

val helpTopics = helpGroups.values.flatMap { it.entries }.associate { it.key to it.value }
fun searchHelp(query:String):Map<String,Map<String,String>> {
    val terms=key(query).split(' ').filter{it.isNotEmpty()}
    if(terms.isEmpty())return helpGroups
    return helpGroups.mapValues{(group,topics)->
        topics.filter{(title,description)->
            val text=key("$group $title $description")
            terms.all{it in text}
        }
    }.filterValues{it.isNotEmpty()}
}

val shortcutTopics=mapOf(
    "Listas" to "Minhas listas", "Colar" to "Colar texto", "Novo item" to "Novo produto",
    "Compras" to "Modo supermercado"
)
