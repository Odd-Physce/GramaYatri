package com.gramayatri.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.google.firebase.FirebaseApp
import com.gramayatri.app.ui.navigation.Routes
import com.gramayatri.app.ui.screens.admin.AddEditRouteScreen
import com.gramayatri.app.ui.screens.admin.AdminDashboardScreen
import com.gramayatri.app.ui.screens.alerts.AlertsScreen
import com.gramayatri.app.ui.screens.auth.*
import com.gramayatri.app.ui.screens.dashboard.DashboardScreen
import com.gramayatri.app.ui.screens.map.MapScreen
import com.gramayatri.app.ui.screens.onboarding.OnboardingScreen
import com.gramayatri.app.ui.screens.profile.ProfileScreen
import com.gramayatri.app.ui.screens.routes.RouteDetailScreen
import com.gramayatri.app.ui.screens.routes.RouteListScreen
import com.gramayatri.app.ui.theme.GramaYatriTheme
import com.gramayatri.app.viewmodel.AlertViewModel
import com.gramayatri.app.viewmodel.AuthState
import com.gramayatri.app.viewmodel.AuthViewModel
import com.gramayatri.app.viewmodel.BusViewModel
import dagger.hilt.android.AndroidEntryPoint

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Home",    Routes.DASHBOARD,   Icons.Filled.Home,             Icons.Outlined.Home),
    BottomNavItem("Routes",  Routes.ROUTE_LIST,  Icons.Filled.DirectionsBus,    Icons.Outlined.DirectionsBus),
    BottomNavItem("Map",     Routes.MAP,         Icons.Filled.Map,              Icons.Outlined.Map),
    BottomNavItem("Alerts",  Routes.ALERTS,      Icons.Filled.Notifications,    Icons.Outlined.NotificationsNone),
    BottomNavItem("Profile", Routes.PROFILE,     Icons.Filled.Person,           Icons.Outlined.Person)
)

val mainRoutes = setOf(
    Routes.DASHBOARD, Routes.ROUTE_LIST, Routes.MAP, Routes.ALERTS, Routes.PROFILE
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GramaYatriTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GramaYatriMainScreen()
                }
            }
        }
    }
}

@Composable
fun GramaYatriMainScreen() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val busViewModel: BusViewModel   = hiltViewModel()
    val alertViewModel: AlertViewModel = hiltViewModel()

    val authState by authViewModel.authState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in mainRoutes

    // Determine start destination based on auth state
    val startDestination = remember(authState) {
        when (authState) {
            is AuthState.Authenticated -> Routes.DASHBOARD
            is AuthState.Unauthenticated -> Routes.ONBOARDING
            is AuthState.Loading -> Routes.ONBOARDING
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy
                            ?.any { it.route == item.route } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            // ── Onboarding ─────────────────────────────────────────────────
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onGetStarted = { navController.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } } },
                    onSkip = { navController.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } } }
                )
            }

            // ── Auth ───────────────────────────────────────────────────────
            composable(Routes.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                    onNavigateToForgotPassword = { navController.navigate(Routes.FORGOT_PW) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegistrationSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable(Routes.FORGOT_PW) {
                ForgotPasswordScreen(
                    authViewModel = authViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Main App ───────────────────────────────────────────────────
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    busViewModel = busViewModel,
                    authViewModel = authViewModel,
                    alertViewModel = alertViewModel,
                    onRouteSelected = { routeId ->
                        busViewModel.selectRoute(routeId)
                        navController.navigate(Routes.routeDetail(routeId))
                    },
                    onNavigateToRoutes = { navController.navigate(Routes.ROUTE_LIST) },
                    onNavigateToAlerts = { navController.navigate(Routes.ALERTS) }
                )
            }

            composable(Routes.ROUTE_LIST) {
                RouteListScreen(
                    viewModel = busViewModel,
                    onRouteSelected = { routeId ->
                        busViewModel.selectRoute(routeId)
                        navController.navigate(Routes.routeDetail(routeId))
                    }
                )
            }

            composable(Routes.ROUTE_DETAIL) { backStackEntry ->
                val routeId = backStackEntry.arguments?.getString("routeId") ?: return@composable
                RouteDetailScreen(
                    routeId = routeId,
                    viewModel = busViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MAP) {
                val routes by busViewModel.routes.collectAsState()
                val routeId = routes.firstOrNull()?.routeId ?: ""
                if (routeId.isNotEmpty()) {
                    busViewModel.selectRoute(routeId)
                    MapScreen(routeId = routeId, viewModel = busViewModel)
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text("Loading map...")
                        }
                    }
                }
            }

            composable(Routes.ALERTS) {
                AlertsScreen(
                    alertViewModel = alertViewModel,
                    busViewModel = busViewModel,
                    authViewModel = authViewModel
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onNavigateToAdmin = { navController.navigate(Routes.ADMIN_DASHBOARD) },
                    onLogout = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // ── Admin ───────────────────────────────────────────────────────
            composable(Routes.ADMIN_DASHBOARD) {
                AdminDashboardScreen(
                    busViewModel = busViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToAddRoute = { navController.navigate(Routes.adminRouteEdit(null)) },
                    onNavigateToEditRoute = { id -> navController.navigate(Routes.adminRouteEdit(id)) }
                )
            }

            composable(Routes.ADMIN_ROUTE_EDIT) { backStackEntry ->
                val routeId = backStackEntry.arguments?.getString("routeId").takeIf { it != "new" }
                AddEditRouteScreen(
                    routeId = routeId,
                    busViewModel = busViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
