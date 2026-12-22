package com.perutravel.app.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.perutravel.app.core.network.api.BusinessDto
import com.perutravel.app.core.network.api.BusinessRequestDto
import com.perutravel.app.core.network.api.PlaceDto
import com.perutravel.app.core.network.api.PlaceRequestDto
import com.perutravel.app.core.network.api.UserDto
import com.perutravel.app.feature.businesses.domain.BusinessCategory

private val ALL_ROLES = listOf("VISITOR", "USER", "BUSINESS_OWNER", "ADMIN")
private val PLACE_CATEGORIES = listOf("CULTURA", "HISTORIA", "NATURALEZA", "AVENTURA", "GASTRONOMIA")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AdminViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var userToEditRole by remember { mutableStateOf<UserDto?>(null) }
    var placeToDelete by remember { mutableStateOf<PlaceDto?>(null) }
    var businessToDelete by remember { mutableStateOf<BusinessDto?>(null) }
    var showCreatePlaceDialog by remember { mutableStateOf(false) }
    var showCreateBusinessDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            when (state.selectedTab) {
                AdminTab.PLACES -> FloatingActionButton(onClick = { showCreatePlaceDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Nuevo atractivo")
                }
                AdminTab.BUSINESSES -> FloatingActionButton(onClick = { showCreateBusinessDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Nuevo negocio")
                }
                AdminTab.USERS -> Unit
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Banner Hero estilo Persona 3 Reload para Administrador
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF061539),
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF00C2FF)
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Panel de Administrador",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Control de usuarios, atractivos y negocios",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        IconButton(onClick = viewModel::refreshAll) {
                            Icon(
                                Icons.Outlined.Refresh,
                                contentDescription = "Actualizar",
                                tint = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminStatPill("Usuarios", "${state.users.size}", Modifier.weight(1f))
                        AdminStatPill("Atractivos", "${state.places.size}", Modifier.weight(1f))
                        AdminStatPill("Negocios", "${state.businesses.size}", Modifier.weight(1f))
                    }
                }
            }

            // Pestañas de gestión
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AdminTab.entries) { tab ->
                    FilterChip(
                        selected = state.selectedTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        leadingIcon = {
                            Icon(
                                imageVector = when (tab) {
                                    AdminTab.USERS -> Icons.Outlined.People
                                    AdminTab.PLACES -> Icons.Outlined.Place
                                    AdminTab.BUSINESSES -> Icons.Outlined.Storefront
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = viewModel::refreshAll) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (state.selectedTab) {
                            AdminTab.USERS -> items(state.users, key = { it.id }) { user ->
                                AdminUserCard(user = user, onChangeRole = { userToEditRole = user })
                            }
                            AdminTab.PLACES -> items(state.places, key = { it.id }) { place ->
                                AdminPlaceCard(place = place, onDelete = { placeToDelete = place })
                            }
                            AdminTab.BUSINESSES -> items(state.businesses, key = { it.id }) { biz ->
                                AdminBusinessCard(business = biz, onDelete = { businessToDelete = biz })
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    // Diálogo: Cambiar rol de usuario
    userToEditRole?.let { target ->
        var selectedRole by remember(target.id) { mutableStateOf(target.role) }
        AlertDialog(
            onDismissRequest = { userToEditRole = null },
            title = { Text("Cambiar rol", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${target.name} (${target.email})", style = MaterialTheme.typography.bodyMedium)
                    ALL_ROLES.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateUserRole(target.id, selectedRole)
                    userToEditRole = null
                }) {
                    Text("Guardar rol")
                }
            },
            dismissButton = {
                TextButton(onClick = { userToEditRole = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Confirmación eliminar atractivo
    placeToDelete?.let { place ->
        AlertDialog(
            onDismissRequest = { placeToDelete = null },
            title = { Text("¿Eliminar atractivo?") },
            text = { Text("Se eliminará \"${place.name}\" del catálogo del servidor.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePlace(place.id)
                    placeToDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { placeToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    // Confirmación eliminar negocio
    businessToDelete?.let { biz ->
        AlertDialog(
            onDismissRequest = { businessToDelete = null },
            title = { Text("¿Eliminar negocio?") },
            text = { Text("Se eliminará \"${biz.name}\" de la base de datos.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBusiness(biz.id)
                    businessToDelete = null
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { businessToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    if (showCreatePlaceDialog) {
        CreatePlaceDialog(
            onDismiss = { showCreatePlaceDialog = false },
            onConfirm = { req -> viewModel.createPlace(req) { showCreatePlaceDialog = false } }
        )
    }

    if (showCreateBusinessDialog) {
        CreateBusinessDialog(
            onDismiss = { showCreateBusinessDialog = false },
            onConfirm = { req -> viewModel.createBusiness(req) { showCreateBusinessDialog = false } }
        )
    }
}

@Composable
private fun AdminStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
private fun AdminUserCard(user: UserDto, onChangeRole: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = user.role,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            OutlinedButton(onClick = onChangeRole) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Rol")
            }
        }
    }
}

@Composable
private fun AdminPlaceCard(place: PlaceDto, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(place.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${place.region} · ${place.category} · ${place.altitudeMeters} m",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(place.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar atractivo", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AdminBusinessCard(business: BusinessDto, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(business.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${business.category} · ${business.region}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(business.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(business.schedule, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar negocio", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun CreatePlaceDialog(
    onDismiss: () -> Unit,
    onConfirm: (PlaceRequestDto) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Puno") }
    var category by remember { mutableStateOf("CULTURA") }
    var summary by remember { mutableStateOf("") }
    var altitude by remember { mutableStateOf("3827") }
    var address by remember { mutableStateOf("Puno, Perú") }
    var lat by remember { mutableStateOf("-15.8402") }
    var lng by remember { mutableStateOf("-70.0219") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Atractivo Turístico", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Región") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PLACE_CATEGORIES) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Resumen") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Lat") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lng, onValueChange = { lng = it }, label = { Text("Lng") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = altitude, onValueChange = { altitude = it }, label = { Text("Altitud (m)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().length >= 2 && summary.trim().length >= 3,
                onClick = {
                    onConfirm(
                        PlaceRequestDto(
                            name = name.trim(),
                            region = region.trim().ifEmpty { "Puno" },
                            category = category,
                            summary = summary.trim(),
                            description = summary.trim(),
                            altitudeMeters = altitude.toIntOrNull() ?: 3827,
                            bestSeason = "Abril a octubre",
                            address = address.trim(),
                            latitude = lat.toDoubleOrNull() ?: -15.8402,
                            longitude = lng.toDoubleOrNull() ?: -70.0219
                        )
                    )
                }
            ) {
                Text("Crear")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun CreateBusinessDialog(
    onDismiss: () -> Unit,
    onConfirm: (BusinessRequestDto) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(BusinessCategory.RESTAURANTE) }
    var address by remember { mutableStateOf("Jr. Lima, Puno") }
    var schedule by remember { mutableStateOf("Lun-Dom 09:00 - 20:00") }
    var phone by remember { mutableStateOf("+51 951 000 000") }
    var lat by remember { mutableStateOf("-15.8402") }
    var lng by remember { mutableStateOf("-70.0280") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Negocio Turístico", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessCategory.entries) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Dirección") }, singleLine = true)
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Horario") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Teléfono") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Lat") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lng, onValueChange = { lng = it }, label = { Text("Lng") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().length >= 2 && description.trim().length >= 3,
                onClick = {
                    onConfirm(
                        BusinessRequestDto(
                            name = name.trim(),
                            description = description.trim(),
                            category = category.name,
                            region = "Puno",
                            address = address.trim(),
                            schedule = schedule.trim(),
                            contactPhone = phone.trim(),
                            latitude = lat.toDoubleOrNull() ?: -15.8402,
                            longitude = lng.toDoubleOrNull() ?: -70.0280
                        )
                    )
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
