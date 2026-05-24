package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.data.entity.Appointment
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.BarberViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userId: Long?,
    role: String,
    navController: NavController,
    viewModel: BarberViewModel
) {
    val appointments by if (userId != null) {
        if (role == "BARBER") {
            viewModel.getBarberAppointments(userId).collectAsState(initial = emptyList())
        } else {
            viewModel.getClientAppointments(userId).collectAsState(initial = emptyList())
        }
    } else {
        remember { mutableStateOf(emptyList()) }
    }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PREMIUM BARBER", color = PrimaryGold, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = PrimaryGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Cabeçalho Dinâmico
            Text(
                text = if (role == "BARBER") "Painel do Profissional" else "Olá, Bem-vindo",
                style = MaterialTheme.typography.bodyLarge.copy(color = Color.Gray)
            )
            Text(
                text = if (role == "BARBER") "Gerencie seus pedidos" else "Pronto para o estilo?",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (role == "CLIENT") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGold)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Agendar Barbeiro", style = MaterialTheme.typography.titleLarge, color = Color.Black, fontWeight = FontWeight.Bold)
                        Text("Escolha entre ir à barbearia ou receber o barbeiro em casa.", color = Color.Black.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController.navigate("barbers") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("BUSCAR BARBEIRO", color = PrimaryGold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (role == "BARBER") "Solicitações Pendentes" else "Seus Compromissos",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).background(SurfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum registro encontrado", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(appointments) { appt ->
                        AppointmentCard(
                            appointment = appt,
                            role = role,
                            onStatusChange = { newStatus ->
                                coroutineScope.launch {
                                    // AQUI: Usando o nome correto da função
                                    viewModel.updateStatus(appt, newStatus)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppointmentCard(appointment: Appointment, role: String, onStatusChange: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (appointment.isAtHome) Icons.Default.HomeWork else Icons.Default.Store,
                    contentDescription = null,
                    tint = PrimaryGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Horário: ${appointment.timeSlot}", fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "Status: ${appointment.status}",
                        color = when(appointment.status) {
                            "ACCEPTED" -> StatusGreen
                            "REJECTED", "CANCELLED" -> StatusRed
                            else -> Color.Gray
                        },
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "R$ ${String.format("%.2f", appointment.totalPrice)}", color = PrimaryGold, fontWeight = FontWeight.Bold)
            }

            if (role == "BARBER" && appointment.status == "PENDING") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStatusChange("REJECTED") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusRed.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("RECUSAR", color = StatusRed, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { onStatusChange("ACCEPTED") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ACEITAR", color = Color.Black, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}