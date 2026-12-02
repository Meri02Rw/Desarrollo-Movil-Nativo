package com.example.practica12.presentation

import androidx.compose. foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation. lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui. Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import coil.compose.rememberAsyncImagePainter

@Composable
fun TiposScreen (viewModel: PokeViewModel, onTypeClick: (String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(viewModel.tipos.value) { tipo ->
            ListItemPoke(texto = tipo.name.uppercase(),
                onClick= { onTypeClick(tipo.id) })
        }
    }
}

@Composable
fun PokemonsByTypeScreen (viewModel: PokeViewModel, typeId: String, onPokeClick: (String) -> Unit) {
    LaunchedEffect (typeId) { viewModel.cargarPokemonsPorTipo(typeId) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(viewModel.pokemonsPorTipo.value) { poke ->
        ListItemPoke(texto = "#${poke.id} - ${poke.name.uppercase()}",
            onClick={onPokeClick(poke.id) })
        }
    }
}

@Composable
fun ListItemPoke (texto: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pokébola
            Image(
                painter = rememberAsyncImagePainter(
                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/poke-ball.png"
                ),
                contentDescription = "Pokébola",
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))

            Text(text = texto, style = MaterialTheme.typography.titleMedium)
        }
    }
}