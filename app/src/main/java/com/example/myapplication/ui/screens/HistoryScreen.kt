package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.BarberViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(userId: Long, userRole: String, viewModel: BarberViewModel, navController: NavController) {
    val appointments by if (userRole == "BARBER") viewModel.getBarberAppointments(userId).collectAsState(initial = emptyList())
    else viewModel.getClientAppointments(userId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Minha Agenda", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = PrimaryGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            items(appointments) { appt ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Valor: R$ ${appt.totalPrice}", color = PrimaryGold)
                        Text("Status: ${appt.status}", color = Color.White)
                        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (userRole == "BARBER" && appt.status == "PENDING") {
                                Button(onClick = { scope.launch { viewModel.updateStatus(appt, "ACCEPTED") } }, colors = ButtonDefaults.buttonColors(StatusGreen)) { Text("Aceitar", color = Color.Black) }
                            }
                            if (userRole == "BARBER" && appt.status == "ACCEPTED") {
                                Button(onClick = { scope.launch { viewModel.updateStatus(appt, "COMPLETED") } }, colors = ButtonDefaults.buttonColors(PrimaryGold)) { Text("Finalizar", color = Color.Black) }
                            }
                        }
                    }
                }
            }
        }
    }
}