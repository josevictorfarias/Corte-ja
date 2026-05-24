package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.BarberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(userId: Long, userRole: String, viewModel: BarberViewModel, navController: NavController, onLogout: () -> Unit) {
    val user by viewModel.getUser(userId).collectAsState(initial = null)
    val earnings by viewModel.getTotalEarnings(userId).collectAsState(initial = 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meu Perfil", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = PrimaryGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Olá, ${user?.name ?: ""}", fontSize = 24.sp, color = Color.White)
            if (userRole == "BARBER") {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), colors = CardDefaults.cardColors(PrimaryGold)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Faturamento Total", color = Color.Black)
                        Text("R$ ${String.format("%.2f", earnings)}", fontSize = 32.sp, color = Color.Black)
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(StatusRed)) { Text("SAIR DA CONTA") }
        }
    }
}