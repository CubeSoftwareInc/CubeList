package br.com.cubesoftware.cubelist

/** Só atribui cores a notas novas. Reordenar produtos ou marcar compras não muda a cor. */
fun colorizeNotes(items:List<Item>,existing:List<Item> = emptyList()):List<Item>{
    val known=existing.flatMap{it.notes}.mapTo(hashSetOf()){it.id}
    val uses=IntArray(paperColors.size)
    fun keep(n:Note)=n.manualColor || n.id in known
    for(item in items)for(n in item.notes)if(keep(n))uses[n.color]++
    return items.map{item->
        if(item.notes.isEmpty() || item.notes.all(::keep))item
        else item.copy(notes=item.notes.map{n->
            if(keep(n))n else {
                val color=uses.indices.minBy{uses[it]}
                uses[color]++
                n.copy(color=color)
            }
        })
    }
}
fun Shopping.nextPaperColor():Int{
    val uses=IntArray(paperColors.size)
    for(item in items)for(n in item.notes)uses[n.color]++
    return uses.indices.minBy{uses[it]}
}
