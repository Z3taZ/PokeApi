package com.example.pokeapi.Ul

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pokeapi.http.PokemonViewModel
import com.example.pokeapi.model.Pokemon
import com.example.pokeapi.model.PokemonDetail

@Composable
fun PantallaPokemon(vm: PokemonViewModel = viewModel()) {
    val pokemon by vm.pokemon.collectAsStateWithLifecycle()
    val cargando by vm.cargando.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()
    val detalle by vm.detalle.collectAsStateWithLifecycle()
    val ascendente by vm.ascendente.collectAsStateWithLifecycle()

    // Filtrar por texto de búsqueda y ordenar según selección
    val listaFiltrada = pokemon
        .filter { it.name.contains(busqueda, ignoreCase = true) }
        .let { lista ->
            if (ascendente) {
                lista.sortedBy { it.getId() }
            } else {
                lista.sortedByDescending { it.getId() }
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Encabezado con título "Pokédex" y total de Pokémon a la derecha
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pokédex",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Total: ${listaFiltrada.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(Modifier.height(12.dp))

        // Campo de búsqueda por nombre
        OutlinedTextField(
            value = busqueda,
            onValueChange = { vm.buscar(it) },
            label = { Text("Buscar Pokémon") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        // Botones de Actualizar y Ordenar (Ascendente/Descendente)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { vm.cargarPokemon() }) {
                Text(text = "Actualizar")
            }

            OutlinedButton(onClick = { vm.cambiarOrden() }) {
                Text(text = if (ascendente) "Orden: Asc. ▲" else "Orden: Desc. ▼")
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = listaFiltrada) { p ->
                        PokemonItem(p, onClick = { vm.cargarDetalle(p.name) })
                    }
                }
            }
        }
    }

    if (detalle != null) {
        DetalleDialog(
            pokemon = pokemon.firstOrNull { it.name == detalle!!.name },
            detalle = detalle!!,
            onDismiss = { vm.cerrarDetalle() }
        )
    }
}

@Composable
fun PokemonItem(pokemon: Pokemon, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = pokemon.getImagenUrl(),
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "#${pokemon.getId()} ${pokemon.name.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Toca para ver detalles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Spacer(Modifier.height(2.dp))
}

@Composable
fun DetalleDialog(pokemon: Pokemon?, detalle: PokemonDetail, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
        title = {
            Text(
                text = "#${detalle.id} ${detalle.name.replaceFirstChar { it.uppercase() }}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (pokemon != null) {
                    AsyncImage(
                        model = pokemon.getImagenUrl(),
                        contentDescription = pokemon.name,
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = "Tipos:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    detalle.types.forEach { slot ->
                        BadgeTipo(tipo = slot.type.name)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(text = "Altura: ${detalle.height / 10.0} m")
                    Text(text = "Peso: ${detalle.weight / 10.0} kg")
                }
            }
        }
    )
}

@Composable
fun BadgeTipo(tipo: String) {
    val color = obtenerColorTipo(tipo)
    Surface(
        color = color,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = tipo.uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

fun obtenerColorTipo(tipo: String): Color {
    return when (tipo.lowercase()) {
        "fire" -> Color(0xFFFF5722)
        "water" -> Color(0xFF2196F3)
        "grass" -> Color(0xFF4CAF50)
        "electric" -> Color(0xFFFBC02D)
        "ice" -> Color(0xFF00BCD4)
        "fighting" -> Color(0xFFE53935)
        "poison" -> Color(0xFF8E24AA)
        "ground" -> Color(0xFF795548)
        "flying" -> Color(0xFF5C6BC0)
        "psychic" -> Color(0xFFEC407A)
        "bug" -> Color(0xFF7CB342)
        "rock" -> Color(0xFF607D8B)
        "ghost" -> Color(0xFF5E35B1)
        "dragon" -> Color(0xFF3949AB)
        "steel" -> Color(0xFF78909C)
        "fairy" -> Color(0xFFD81B60)
        else -> Color(0xFF757575)
    }
}
