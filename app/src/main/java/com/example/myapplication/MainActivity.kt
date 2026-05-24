package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ExitToApp // Ícone de sair
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.BarberViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: BarberViewModel = viewModel()
                var loggedInUserId by remember { mutableStateOf<Long?>(null) }
                var userRole by remember { mutableStateOf("CLIENT") }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    topBar = {
                        // Se estiver logado e na Home, mostra botão de SAIR
                        // Se estiver em outras telas, mostra botão de VOLTAR
                        if (loggedInUserId != null && currentRoute != "login") {
                            TopAppBar(
                                title = { Text("Premium Barber") },
                                navigationIcon = {
                                    if (currentRoute != "home") {
                                        IconButton(onClick = { navController.popBackStack() }) {
                                            Icon(Icons.Default.ArrowBack, "Voltar")
                                        }
                                    }
                                },
                                actions = {
                                    // Botão de Logoff (Sair) que aparece na Home
                                    if (currentRoute == "home") {
                                        IconButton(onClick = {
                                            loggedInUserId = null
                                            navController.navigate("login") {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }) {
                                            Icon(Icons.AutoMirrored.Filled.ExitToApp, "Sair")
                                        }
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (loggedInUserId != null) {
                            BottomNavigationBar(navController, userRole)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = { id, role ->
                                    loggedInUserId = id
                                    userRole = role
                                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                                },
                                onNavigateToRegister = { navController.navigate("register") }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                viewModel = viewModel,
                                onRegisterSuccess = { navController.navigate("login") },
                                onBackToLogin = { navController.popBackStack() }
                            )
                        }

                        composable("home") {
                            HomeScreen(loggedInUserId, userRole, navController, viewModel)
                        }

                        composable("barbers") {
                            BarberListScreen(navController, viewModel)
                        }

                        composable("booking/{barberId}") { backStackEntry ->
                            val bId = backStackEntry.arguments?.getString("barberId")?.toLongOrNull() ?: 0L
                            BookingScreen(bId, loggedInUserId ?: 0L, navController, viewModel)
                        }

                        composable("history") {
                            HistoryScreen(loggedInUserId ?: 0L, userRole, viewModel, navController)
                        }

                        composable("profile") {
                            ProfileScreen(loggedInUserId ?: 0L, userRole, viewModel, navController) {
                                loggedInUserId = null
                                navController.navigate("login") { popUpTo(0) { inclusive = true } }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, userRole: String) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") },
            selected = currentRoute == "home",
            onClick = { if (currentRoute != "home") navController.navigate("home") { launchSingleTop = true } }
        )
        if (userRole == "CLIENT") {
            NavigationBarItem(
                icon = { Icon(Icons.Default.Search, null) },
                label = { Text("Barbeiros") },
                selected = currentRoute == "barbers",
                onClick = { if (currentRoute != "barbers") navController.navigate("barbers") { launchSingleTop = true } }
            )
        }
        NavigationBarItem(
            icon = { Icon(Icons.Default.DateRange, null) },
            label = { Text("Agenda") },
            selected = currentRoute == "history",
            onClick = { if (currentRoute != "history") navController.navigate("history") { launchSingleTop = true } }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Perfil") },
            selected = currentRoute == "profile",
            onClick = { if (currentRoute != "profile") navController.navigate("profile") { launchSingleTop = true } }
        )
    }
}