package com.perutravel.app.feature.trips.presentation

import com.perutravel.app.core.common.CurrencyFormatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.core.designsystem.SectionHeader
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.home.presentation.DestinationSummaryCard

@Composable
fun TripsScreen(
    onOpenExplore: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenDestination: (String) -> Unit,
    onOpenBooking: (String) -> Unit = {},
    viewModel: TripsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedBookingForDetail by remember { mutableStateOf<Booking?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "Mis Viajes y Reservas",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Resumen unificado de itinerarios, reservas en SQLite y favoritos.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.trips.isEmpty() && state.bookings.isEmpty() && state.favoriteDestinations.isEmpty()) {
            PeruTravelEmptyState(
                title = "Aún no tienes itinerarios ni reservas",
                description = "Crea un itinerario en Planificar o realiza una reserva de tour desde Explorar.",
                actionLabel = "Explorar destinos",
                onAction = onOpenExplore
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sección 1: Reservas de Tours Confirmadas en SQLite
                if (state.bookings.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Reservas de Tour (${state.bookings.size})",
                            actionLabel = "Ver todo",
                            onAction = {
                                val destId = state.bookings.firstOrNull()?.destinationId ?: "cusco-machupicchu"
                                onOpenBooking(destId)
                            }
                        )
                    }

                    items(state.bookings, key = { it.id }) { booking ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenBooking(booking.destinationId) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = booking.destinationName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "🗓️ Tour: ${booking.bookingDateIso}  •  👥 ${booking.numberOfTravelers} ${if (booking.numberOfTravelers == 1) "pasajero" else "pasajeros"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    AssistChip(
                                        onClick = { selectedBookingForDetail = booking },
                                        label = { Text(booking.status.label, fontWeight = FontWeight.Bold) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Monto: ${CurrencyFormatter.format(booking.totalPricePen, state.currencyCode)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    OutlinedButton(onClick = { selectedBookingForDetail = booking }) {
                                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Consultar Info")
                                    }
                                }
                            }
                        }
                    }
                }

                // Sección 2: Itinerarios Creados
                if (state.trips.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Itinerarios (${state.trips.size})",
                            actionLabel = "Planificar",
                            onAction = onOpenPlanner
                        )
                    }

                    items(state.trips, key = { it.id }) { trip ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenPlanner),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(trip.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${trip.startDateIso} al ${trip.endDateIso} · ${trip.items.size} ${if (trip.items.size == 1) "actividad" else "actividades"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Sección 3: Destinos Favoritos
                if (state.favoriteDestinations.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Favoritos (${state.favoriteDestinations.size})",
                            actionLabel = "Explorar",
                            onAction = onOpenExplore
                        )
                    }

                    items(state.favoriteDestinations, key = { it.id }) { destination ->
                        DestinationSummaryCard(
                            destination = destination,
                            isFavorite = true,
                            onClick = { onOpenDestination(destination.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(destination.id) }
                        )
                    }
                }
            }
        }
    }

    // Modal de Información Completa de Reserva
    selectedBookingForDetail?.let { booking ->
        AlertDialog(
            onDismissRequest = { selectedBookingForDetail = null },
            icon = {
                Icon(
                    Icons.Outlined.ConfirmationNumber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text("Información de Reserva", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Tour Reservado:", style = MaterialTheme.typography.labelSmall)
                            Text(booking.destinationName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text("• Código BD SQLite: ${booking.id}", style = MaterialTheme.typography.bodyMedium)
                    Text("• Pasajero Principal: ${booking.userName}", style = MaterialTheme.typography.bodyMedium)
                    Text("• Correo: ${booking.userEmail}", style = MaterialTheme.typography.bodyMedium)
                    Text("• Fecha del Tour: ${booking.bookingDateIso}", style = MaterialTheme.typography.bodyMedium)
                    Text("• Número de Viajeros: ${booking.numberOfTravelers} pax", style = MaterialTheme.typography.bodyMedium)
                    Text("• Precio Total: ${CurrencyFormatter.format(booking.totalPricePen, state.currencyCode)}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("• Estado: ${booking.status.label}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

                    if (booking.specialRequests.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• Notas especiales:", style = MaterialTheme.typography.labelMedium)
                        Text(booking.specialRequests, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val destId = booking.destinationId
                    selectedBookingForDetail = null
                    onOpenBooking(destId)
                }) {
                    Text("Gestionar en Pantalla de Reservas")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBookingForDetail = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}
