package br.com.cubesoftware.cubelist


fun Preferences.initialWelcome():Welcome? =
    if(welcomeSeen)null else Welcome(this,askLanguage=!languageConfirmed)

/** O idioma é confirmado antes do guia. Pular descarta apenas as opções provisórias. */
data class Welcome(val options:Preferences, val page:Int=0, val askLanguage:Boolean=page==0) {
    fun confirmLanguage(code:String):Welcome {
        require(code in languages)
        return copy(options=options.copy(language=code,languageConfirmed=true),askLanguage=false)
    }

    fun finish(original:Preferences, apply:Boolean):Preferences =
        (if(apply) options else original).copy(welcomeSeen=true)
}

val settingGroups = listOf(
    "Lista" to listOf("Checklist","Categorias","Subcategorias","Organização","Preços","Histórico"),
    "Recursos" to listOf("ListAssistant","Voz","Scanner","Receitas","Despensa","CubeSmart","Consultas online","Notificações"),
    "Post-its e efeitos" to listOf("Post-its","Animações","Colagem","Física","Vibração","Sons")
)
val welcomeOptions = listOf("ListAssistant","Organização","Checklist","Categorias","Preços","Post-its","Sons","Vibração","Animações")
val themes = listOf("Papel","Escuro","AMOLED")
