package com.example.myapplication.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.PrimaryGold
import com.example.myapplication.ui.theme.SurfaceDark
import com.example.myapplication.utils.LocationHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LocationScreen(onAddressSelected: (String, Double) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationHelper = remember { LocationHelper(context) }

    // Estados do Mapa
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(-23.5505, -46.6333), 15f)
    }

    // Gerenciamento de permissão de SMS usando o Accompanist
    val smsPermissionState = rememberPermissionState(permission = Manifest.permission.SEND_SMS)

    // Permissões de Localização
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            scope.launch {
                locationHelper.getLocationUpdates().collect { location ->
                    val newLatLng = LatLng(location.latitude, location.longitude)
                    userLocation = newLatLng
                    cameraPositionState.position = CameraPosition.fromLatLngZoom(newLatLng, 16f)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- GOOGLE MAPS REAL ---
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = userLocation != null),
            uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = true)
        )

        // --- PINO CENTRAL (MAXIM STYLE) ---
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = Color.Red,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.Center)
                .padding(bottom = 24.dp)
        )

        // --- BARRA SUPERIOR (ENDEREÇO ATUAL) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Arraste o mapa para o endereço",
                    color = Color.Black,
                    fontSize = 14.sp
                )
            }
        }

        // --- PAINEL INFERIOR (UBER/MAXIM STYLE) ---
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = SurfaceDark,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
                Text("Detalhes do Deslocamento", color = PrimaryGold, fontWeight = FontWeight.Bold)

                Spacer(Modifier.height(16.dp))

                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    InfoItem("Distância", "4.2 km")
                    InfoItem("Chegada", "12 min")
                    InfoItem("Taxa Uber", "R$ 10,50")
                }

                Spacer(Modifier.height(16.dp))

                // --- INTEGRADO: BOTÃO DE PÂNICO EM CASO DE EMERGÊNCIA ---
                Button(
                    onClick = {
                        if (smsPermissionState.status.isGranted) {
                            val lat = userLocation?.latitude ?: cameraPositionState.position.target.latitude
                            val lng = userLocation?.longitude ?: cameraPositionState.position.target.longitude
                            enviarSmsPanico(context, lat, lng)
                        } else {
                            smsPermissionState.launchPermissionRequest()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("ACIONAR BOTÃO DE PÂNICO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        onAddressSelected("Endereço Selecionado", 10.50)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CONFIRMAR LOCAL DE ATENDIMENTO", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = {
                        val gmmIntentUri = Uri.parse("google.navigation:q=${cameraPositionState.position.target.latitude},${cameraPositionState.position.target.longitude}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        context.startActivity(mapIntent)
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("ABRIR NO GOOGLE MAPS", color = Color.White)
                }
            }
        }
    }
}

fun enviarSmsPanico(context: Context, lat: Double, lng: Double) {
    val numeroEmergencia = "11999999999" // Número que receberá os alertas
    val mensagem = "ALERTA DE EMERGÊNCIA do Corte Já! Estou em atendimento e preciso de ajuda. Localização: https://www.google.com/maps/?q=$lat,$lng"

    try {
        val smsManager = context.getSystemService(SmsManager::class.java)
        smsManager.sendTextMessage(numeroEmergencia, null, mensagem, null, null)
        Toast.makeText(context, "Contatos de emergência alertados com sua localização!", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Erro ao enviar SMS: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}