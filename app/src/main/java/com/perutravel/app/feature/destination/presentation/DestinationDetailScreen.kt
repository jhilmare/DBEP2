package com.perutravel.app.feature.destination.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.common.UiState
import com.perutravel.app.core.designsystem.DemoDataBanner
import com.perutravel.app.core.designsystem.PeruTravelErrorState
import com.perutravel.app.core.designsystem.PeruTravelLoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationDetailScreen(
    onBack: () -> Unit,
    onOpenBooking: (String) -> Unit,
    onOpenGuide: () -> Unit,
    viewModel: DestinationDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del destino") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    val isFavorite = (uiState as? UiState.Success)?.data?.isFavorite == true
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en favoritos"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> PeruTravelLoadingState(modifier = Modifier.padding(innerPadding))
            is UiState.Empty -> PeruTravelErrorState(
                message = state.message,
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Error -> PeruTravelErrorState(
                message = state.error.userMessage,
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Success -> {
                val destination = state.data.destination
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "${destination.region} · ${destination.category.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = destination.name,
                            style = MaterialTheme.typography.displaySmall
                        )
                    }

                    item {
                        if (destination.isDemoData) {
                            DemoDataBanner()
                        }
                    }

                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Resumen rápido", style = MaterialTheme.typography.titleMedium)
                                Text("Altitud aproximada: ${destination.altitudeMeters} m s. n. m.")
                                Text("Temporada sugerida: ${destination.bestSeason}")
                                Text("Precios y horarios: pendientes de fuente verificada")
                            }
                        }
                    }

                    item {
                        Text("Descripción", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = destination.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { onOpenBooking(destination.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Consultar reservas")
                            }
                            OutlinedButton(
                                onClick = onOpenGuide,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Guía digital")
                            }
                        }
                    }
                }
            }
        }
    }
}
