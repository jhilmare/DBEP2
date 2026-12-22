package com.perutravel.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

/**
 * Rutas principales de la barra inferior (5 secciones) y rutas secundarias con Navigation Compose type-safe.
 */
@Serializable
data object HomeRoute

@Serializable
data object ExploreRoute

@Serializable
data object PlannerRoute

@Serializable
data object TripsRoute

@Serializable
data object ProfileRoute

@Serializable
data class DestinationDetailRoute(val destinationId: String)

@Serializable
data object GuideRoute

@Serializable
data class BookingRoute(val destinationId: String)

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object BusinessesRoute

@Serializable
data object MapRoute

@Serializable
data object AdminRoute

enum class TopLevelDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any
) {
    HOME(
        label = "Inicio",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        route = HomeRoute
    ),
    EXPLORE(
        label = "Explorar",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        route = ExploreRoute
    ),
    PLANNER(
        label = "Planificar",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        route = PlannerRoute
    ),
    TRIPS(
        label = "Viajes",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        route = TripsRoute
    ),
    PROFILE(
        label = "Perfil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        route = ProfileRoute
    )
}

enum class AdminTopLevelDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any
) {
    ADMIN(
        label = "Panel",
        selectedIcon = Icons.Filled.AdminPanelSettings,
        unselectedIcon = Icons.Outlined.AdminPanelSettings,
        route = AdminRoute
    ),
    BUSINESSES(
        label = "Negocios",
        selectedIcon = Icons.Filled.Storefront,
        unselectedIcon = Icons.Outlined.Storefront,
        route = BusinessesRoute
    ),
    MAP(
        label = "Mapa",
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
        route = MapRoute
    ),
    PROFILE(
        label = "Perfil",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        route = ProfileRoute
    )
}
