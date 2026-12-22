package com.perutravel.app.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.perutravel.app.feature.admin.presentation.AdminScreen
import com.perutravel.app.feature.auth.presentation.LoginScreen
import com.perutravel.app.feature.auth.presentation.RegisterScreen
import com.perutravel.app.feature.booking.presentation.BookingScreen
import com.perutravel.app.feature.businesses.presentation.BusinessesScreen
import com.perutravel.app.feature.destination.presentation.DestinationDetailScreen
import com.perutravel.app.feature.explore.presentation.ExploreScreen
import com.perutravel.app.feature.guide.presentation.GuideScreen
import com.perutravel.app.feature.home.presentation.HomeScreen
import com.perutravel.app.feature.map.presentation.MapScreen
import com.perutravel.app.feature.planner.presentation.PlannerScreen
import com.perutravel.app.feature.profile.presentation.ProfileScreen
import com.perutravel.app.feature.trips.presentation.TripsScreen

@Composable
fun PeruTravelAppRoot(
    sessionViewModel: SessionNavViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentUser by sessionViewModel.currentUser.collectAsStateWithLifecycle()
    val isAdmin = currentUser?.role.equals("ADMIN", ignoreCase = true)

    val showBottomBar = if (isAdmin) {
        AdminTopLevelDestination.entries.any { dest ->
            currentDestination?.hierarchy?.any { it.hasRoute(dest.route::class) } == true
        }
    } else {
        TopLevelDestination.entries.any { topLevel ->
            currentDestination?.hierarchy?.any { it.hasRoute(topLevel.route::class) } == true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isAdmin) {
                        AdminTopLevelDestination.entries.forEach { destination ->
                            val isSelected = currentDestination?.hierarchy?.any {
                                it.hasRoute(destination.route::class)
                            } == true
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = itemColors,
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) }
                            )
                        }
                    } else {
                        TopLevelDestination.entries.forEach { destination ->
                            val isSelected = currentDestination?.hierarchy?.any {
                                it.hasRoute(destination.route::class)
                            } == true
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = itemColors,
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LoginRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable<AdminRoute> {
                if (isAdmin) {
                    AdminScreen()
                }
            }
            composable<HomeRoute> {
                HomeScreen(
                    onOpenExplore = { navController.navigate(ExploreRoute) },
                    onOpenDestination = { id -> navController.navigate(DestinationDetailRoute(id)) },
                    onOpenGuide = { navController.navigate(GuideRoute) },
                    onOpenBusinesses = { navController.navigate(BusinessesRoute) },
                    onOpenMap = { navController.navigate(MapRoute) }
                )
            }
            composable<ExploreRoute> {
                ExploreScreen(
                    onOpenDestination = { id -> navController.navigate(DestinationDetailRoute(id)) }
                )
            }
            composable<PlannerRoute> {
                PlannerScreen(
                    onOpenBooking = { id -> navController.navigate(BookingRoute(id)) }
                )
            }
            composable<TripsRoute> {
                TripsScreen(
                    onOpenExplore = { navController.navigate(ExploreRoute) },
                    onOpenPlanner = { navController.navigate(PlannerRoute) },
                    onOpenDestination = { id -> navController.navigate(DestinationDetailRoute(id)) },
                    onOpenBooking = { id -> navController.navigate(BookingRoute(id)) }
                )
            }
            composable<ProfileRoute> {
                ProfileScreen(
                    onNavigateToLogin = {
                        navController.navigate(LoginRoute) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable<LoginRoute> {
                LoginScreen(
                    onLoginSuccess = { loggedInAsAdmin ->
                        val target: Any = if (loggedInAsAdmin) AdminRoute else HomeRoute
                        navController.navigate(target) {
                            popUpTo(LoginRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(RegisterRoute)
                    }
                )
            }
            composable<RegisterRoute> {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(HomeRoute) {
                            popUpTo(LoginRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable<DestinationDetailRoute> {
                DestinationDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenBooking = { id -> navController.navigate(BookingRoute(id)) },
                    onOpenGuide = { navController.navigate(GuideRoute) }
                )
            }
            composable<GuideRoute> {
                GuideScreen(onBack = { navController.popBackStack() })
            }
            composable<BookingRoute> { entry ->
                val route = entry.toRoute<BookingRoute>()
                BookingScreen(
                    destinationId = route.destinationId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable<BusinessesRoute> {
                BusinessesScreen(onBack = { navController.popBackStack() })
            }
            composable<MapRoute> {
                MapScreen(
                    onBack = { navController.popBackStack() },
                    onOpenDestination = { id -> navController.navigate(DestinationDetailRoute(id)) }
                )
            }
        }
    }
}
