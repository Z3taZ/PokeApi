package com.example.pokeapi.model

data class PokemonResponse(
    val results: List<Pokemon>
)

data class Pokemon(
    val name: String,
    val url: String
) {
    fun getId(): Int {
        val urlLimpia = url.trimEnd('/')
        val idTexto = urlLimpia.substringAfterLast('/')
        return idTexto.toIntOrNull() ?: 0
    }

    fun getImagenUrl(): String {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/${getId()}.png"
    }
}

data class PokemonDetail(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TypeSlot>
)

data class TypeSlot(
    val type: TypeInfo
)

data class TypeInfo(
    val name: String
)
