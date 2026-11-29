package com.example.pokeapi.http

import com.example.pokeapi.model.PokemonDetail
import com.example.pokeapi.model.PokemonResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("pokemon?limit=1025")
    suspend fun obtenerPokemon(): PokemonResponse

    @GET("pokemon/{name}")
    suspend fun obtenerDetallePokemon(@Path("name") name: String): PokemonDetail
}
