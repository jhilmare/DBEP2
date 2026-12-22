package com.perutravel.app.feature.booking.presentation

import com.perutravel.app.core.common.CurrencyFormatter
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.designsystem.PeruTravelEmptyState
import com.perutravel.app.feature.booking.domain.Booking
import com.perutravel.app.feature.booking.domain.BookingStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    destinationId: String,
    onBack: () -> Unit,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    val defaultDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var travelerName by remember { mutableStateOf("") }
    var travelerEmail by remember { mutableStateOf("") }
    var bookingDateIso by remember { mutableStateOf(defaultDate) }
    var numberOfTravelers by remember { mutableIntStateOf(2) }
    var specialRequests by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    var bookingToDelete by remember { mutableStateOf<Booking?>(null) }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    // Pre-fill fields from active user session when available
    LaunchedEffect(state.user) {
        if (state.user != null) {
            if (travelerName.isBlank()) travelerName = state.user?.name.orEmpty()
            if (travelerEmail.isBlank()) travelerEmail = state.user?.email.orEmpty()
        }
    }

    LaunchedEffect(state.isBookingSuccess) {
        if (state.isBookingSuccess) {
            showSuccessDialog = true
        }
    }

    // Diálogo de confirmación para ELIMINAR del historial (BD SQLite)
    bookingToDelete?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToDelete = null },
            icon = {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("¿Eliminar reserva del historial?") },
            text = {
                Text(
                    text = "Esta acción borrará permanentemente la reserva para '${booking.destinationName}' de la base de datos SQLite local.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteBooking(booking.id)
                        bookingToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Sí, Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Diálogo de confirmación para CANCELAR reserva
    bookingToCancel?.let { booking ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            icon = {
                Icon(
                    Icons.Outlined.Cancel,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("¿Cancelar esta reserva?") },
            text = {
                Text(
                    text = "Puedes cambiar su estado a 'CANCELADA' o eliminarla por completo de la base de datos.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelBooking(booking.id)
                        bookingToCancel = null
                    }
                ) {
                    Text("Marcar como Cancelada")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBooking(booking.id)
                        bookingToCancel = null
                    }
                ) {
                    Text("Borrar de la BD", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.resetBookingSuccess()
                selectedTab = 1 // Switch to Mis Reservas tab
            },
            icon = {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("¡Reserva Registrada en SQLite!") },
            text = {
                Text(
                    text = "Tu reserva para ${state.destination?.name ?: destinationId} fue guardada exitosamente en la base de datos local (Room SQLite).\n\nPuedes ver el detalle y estado en la pestaña 'Mis Reservas'.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        viewModel.resetBookingSuccess()
                        selectedTab = 1
                    }
                ) {
                    Text("Ver Mis Reservas")
                }
            }
        )
    }

    val pricePerPerson = 180.0
    val totalPrice = pricePerPerson * numberOfTravelers

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reserva de Tour") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Nueva Reserva") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Mis Reservas (${state.userBookings.size})") }
                )
            }

            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Tarjeta de información del Destino
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = state.destination?.region ?: "Perú",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = state.destination?.name ?: "Destino ($destinationId)",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Precio referencial: ${CurrencyFormatter.format(pricePerPerson, state.currencyCode)} por persona",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        // Formulario de Reserva
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Datos del Pasajero Principal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                state.errorMessage?.let { error ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = error,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = travelerName,
                                    onValueChange = { travelerName = it; viewModel.clearError() },
                                    label = { Text("Nombre del pasajero principal") },
                                    placeholder = { Text("Ej. Carlos Mendoza") },
                                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = travelerEmail,
                                    onValueChange = { travelerEmail = it; viewModel.clearError() },
                                    label = { Text("Correo electrónico de contacto") },
                                    placeholder = { Text("Ej. carlos.mendoza@gmail.com") },
                                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = bookingDateIso,
                                    onValueChange = { bookingDateIso = it; viewModel.clearError() },
                                    label = { Text("Fecha proyectada del tour (AAAA-MM-DD)") },
                                    placeholder = { Text("Ej. 2027-05-20") },
                                    leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Selector de número de viajeros
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Outlined.Group,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text("Número de Viajeros", style = MaterialTheme.typography.titleSmall)
                                                Text("Pasajeros incluidos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { if (numberOfTravelers > 1) numberOfTravelers-- }) {
                                                Icon(Icons.Outlined.Remove, contentDescription = "Menos personas")
                                            }
                                            Text(
                                                text = "$numberOfTravelers",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            IconButton(onClick = { if (numberOfTravelers < 10) numberOfTravelers++ }) {
                                                Icon(Icons.Outlined.Add, contentDescription = "Más personas")
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = specialRequests,
                                    onValueChange = { specialRequests = it },
                                    label = { Text("Solicitudes especiales (Opcional)") },
                                    placeholder = { Text("Ej. Guía privado bilingüe, opción vegetariana, transporte desde hotel.") },
                                    leadingIcon = { Icon(Icons.Outlined.Lightbulb, contentDescription = null) },
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Desglose de Precio y Pago
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Precio Unitario ($numberOfTravelers pax):",
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        "${CurrencyFormatter.format(pricePerPerson, state.currencyCode)} x $numberOfTravelers",
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Total a Confirmar:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        CurrencyFormatter.format(totalPrice, state.currencyCode),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.createBooking(
                                    travelerName = travelerName,
                                    travelerEmail = travelerEmail,
                                    bookingDateIso = bookingDateIso,
                                    numberOfTravelers = numberOfTravelers,
                                    pricePerPersonPen = pricePerPerson,
                                    specialRequests = specialRequests
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Reserva en BD Local (SQLite)", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                1 -> {
                    if (state.userBookings.isEmpty()) {
                        PeruTravelEmptyState(
                            title = "Sin reservas guardadas",
                            description = "Aún no has registrado ninguna reserva en la base de datos local SQLite.",
                            actionLabel = "Crear nueva reserva",
                            onAction = { selectedTab = 0 }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(state.userBookings, key = { it.id }) { booking ->
                                BookingItemCard(
                                    booking = booking,
                                    currencyCode = state.currencyCode,
                                    onCancel = { bookingToCancel = booking },
                                    onDelete = { bookingToDelete = booking }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingItemCard(
    booking: Booking,
    currencyCode: String,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.destinationName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Código BD SQLite: ${booking.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val statusColor = if (booking.status == BookingStatus.CONFIRMED) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
                val statusTextColor = if (booking.status == BookingStatus.CONFIRMED) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                }

                AssistChip(
                    onClick = {},
                    label = { Text(booking.status.label, fontWeight = FontWeight.Bold) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = statusColor, labelColor = statusTextColor)
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Pasajero:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(booking.userName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(booking.userEmail, style = MaterialTheme.typography.bodySmall)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Fecha del Tour:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(booking.bookingDateIso, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("${booking.numberOfTravelers} ${if (booking.numberOfTravelers == 1) "pasajero" else "pasajeros"}", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (booking.specialRequests.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Notas: ${booking.specialRequests}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monto Total: ${CurrencyFormatter.format(booking.totalPricePen, currencyCode)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                if (booking.status == BookingStatus.CONFIRMED) {
                    OutlinedButton(onClick = onCancel) {
                        Icon(
                            Icons.Outlined.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancelar", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Borrar reserva cancelada"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Borrar")
                    }
                }
            }
        }
    }
}
