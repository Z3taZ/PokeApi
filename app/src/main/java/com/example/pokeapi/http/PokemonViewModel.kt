package com.example.pokeapi.http

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.model.Pokemon
import com.example.pokeapi.model.PokemonDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonViewModel : ViewModel() {

    private val _pokemon = MutableStateFlow<List<Pokemon>>(emptyList())
    val pokemon = _pokemon.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda = _busqueda.asStateFlow()

    private val _detalle = MutableStateFlow<PokemonDetail?>(null)
    val detalle = _detalle.asStateFlow()

    // Orden por número de Pokédex (true = ascendente, false = descendente)
    private val _ascendente = MutableStateFlow(true)
    val ascendente = _ascendente.asStateFlow()

    init {
        cargarPokemon()
    }

    fun cargarPokemon() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                val respuesta = RetrofitClient.api.obtenerPokemon()
                _pokemon.value = respuesta.results
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se ha podido cargar los Pokémon"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun buscar(texto: String) {
        _busqueda.value = texto
    }

    fun cambiarOrden() {
        _ascendente.value = !_ascendente.value
    }

    fun cargarDetalle(nombre: String) {
        viewModelScope.launch {
            try {
                _detalle.value = RetrofitClient.api.obtenerDetallePokemon(nombre)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _detalle.value = null
            }
        }
    }

    fun cerrarDetalle() {
        _detalle.value = null
    }
}
