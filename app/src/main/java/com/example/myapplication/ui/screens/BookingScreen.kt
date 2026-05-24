package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.ui.theme.PrimaryGold
import com.example.myapplication.viewmodel.BarberViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(barberId: Long, clientId: Long, navController: NavController, viewModel: BarberViewModel) {
    val barberUser by viewModel.getUser(barberId).collectAsState(initial = null)
    val coroutineScope = rememberCoroutineScope()

    var hasHaircut by remember { mutableStateOf(false) }
    var hasBeard by remember { mutableStateOf(false) }
    var hasEyebrow by remember { mutableStateOf(false) }
    var isAtHome by remember { mutableStateOf(false) }
    var selectedTime by remember { mutableStateOf("") }
    var clientAddress by remember { mutableStateOf("") }

    val totalPrice = viewModel.calculateFinalPrice(hasHaircut, hasBeard, hasEyebrow, isAtHome)
    val timeSlots = listOf("09:00", "10:00", "11:00", "14:00", "15:00", "16:00", "17:00", "18:00")

    Scaffold(
        bottomBar = {
            Button(
                onClick = {
                    coroutineScope.launch {
                        viewModel.bookAppointment(clientId, barberId, System.currentTimeMillis(), selectedTime, isAtHome, clientAddress, hasHaircut, hasBeard, hasEyebrow)
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(24.dp).height(56.dp),
                enabled = (hasHaircut || hasBeard || hasEyebrow) && selectedTime.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold)
            ) {
                Text("CONFIRMAR R$ ${String.format("%.2f", totalPrice)}", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            Text("Barbeiro: ${barberUser?.name ?: "Carregando..."}", color = PrimaryGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Text("Selecione os Serviços:", color = Color.White)

            // Aqui eu chamo a função ServiceItem que adicionei lá embaixo
            ServiceItem("Corte de Cabelo", "R$ 40,00", hasHaircut) { hasHaircut = it }
            ServiceItem("Barba Completa", "R$ 35,00", hasBeard) { hasBeard = it }
            ServiceItem("Sobrancelha", "R$ 15,00", hasEyebrow) { hasEyebrow = it }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Local do Atendimento:", color = Color.White)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isAtHome,
                    onCheckedChange = { isAtHome = it },
                    colors = CheckboxDefaults.colors(checkedColor = PrimaryGold, checkmarkColor = Color.Black)
                )
                Text("Atendimento em Domicílio (+ R$ 10,00)", color = Color.Gray)
            }

            if (isAtHome) {
                OutlinedTextField(
                    value = clientAddress,
                    onValueChange = { clientAddress = it },
                    label = { Text("Seu Endereço") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGold,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Horários:", color = Color.White)
            FlowRow {
                timeSlots.forEach { slot ->
                    FilterChip(
                        selected = selectedTime == slot,
                        onClick = { selectedTime = slot },
                        label = { Text(slot) },
                        modifier = Modifier.padding(4.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryGold,
                            labelColor = Color.White,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }
        }
    }
}

// ESTA FUNÇÃO PRECISA ESTAR AQUI FORA PARA O CÓDIGO FUNCIONAR
@Composable
fun ServiceItem(name: String, price: String, isSelected: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onChecked,
                colors = CheckboxDefaults.colors(checkedColor = PrimaryGold, checkmarkColor = Color.Black)
            )
            Text(name, color = Color.White)
        }
        Text(price, color = PrimaryGold)
    }
}