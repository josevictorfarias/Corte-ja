package com.example.myapplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.entity.User
import com.example.myapplication.ui.theme.PrimaryGold
import com.example.myapplication.viewmodel.BarberViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: BarberViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("CLIENT") }
    var isMobile by remember { mutableStateOf(false) }

    // Novos estados para a validação anti-fraude do Barbeiro
    var anosExperiencia by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Launcher para abrir a galeria de imagens do dispositivo
    val launcherImagem = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        // Alterado de Center para Top para fazer a rolagem funcionar corretamente quando cheia
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Espaçador inicial no topo para não colar na barra do sistema
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "CRIAR CONTA",
            style = MaterialTheme.typography.displaySmall.copy(
                color = PrimaryGold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nome Completo") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Telefone") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Endereço") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Eu sou:", color = Color.White)

        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = selectedRole == "CLIENT",
                onClick = { selectedRole = "CLIENT" },
                label = { Text("Cliente") }
            )

            Spacer(modifier = Modifier.width(8.dp))

            FilterChip(
                selected = selectedRole == "BARBER",
                onClick = { selectedRole = "BARBER" },
                label = { Text("Barbeiro") }
            )
        }

        // Se for Barbeiro, exibe os campos adicionais de validação exigidos pela regra de negócio
        if (selectedRole == "BARBER") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Checkbox(
                    checked = isMobile,
                    onCheckedChange = { isMobile = it },
                    colors = CheckboxDefaults.colors(checkedColor = PrimaryGold)
                )
                Text("Atendimento em Domicílio", color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = anosExperiencia,
                onValueChange = { anosExperiencia = it },
                label = { Text("Anos de Experiência") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { launcherImagem.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
            ) {
                Text(
                    text = if (imageUri == null) "Selecionar Comprovante Profissional" else "Comprovante Selecionado ✓",
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val expInt = anosExperiencia.toIntOrNull() ?: 0

                // Validação de negócio: Bloqueia cadastro se barbeiro tiver menos de 1 ano de experiência
                if (selectedRole == "BARBER" && expInt < 1) {
                    // Impede o fluxo de salvar os dados
                    return@Button
                }

                if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                    scope.launch {
                        try {
                            val newUser = User(
                                name = name,
                                email = email,
                                password = password,
                                phone = phone,
                                role = selectedRole,
                                address = address,
                                isMobile = isMobile
                            )

                            // Executa o registro local do Room
                            viewModel.register(newUser)

                            // Se for barbeiro e a validação passou, envia o comprovante para a nuvem (Firebase)
                            if (selectedRole == "BARBER" && imageUri != null) {
                                viewModel.fazerUploadESalvarDados(
                                    imageUri = imageUri,
                                    nome = name,
                                    exp = expInt,
                                    onSuccess = { onRegisterSuccess() },
                                    onFailure = { /* Tratar erro de upload se necessário */ }
                                )
                            } else {
                                onRegisterSuccess()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold)
        ) {
            Text("CADASTRAR", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = onBackToLogin) {
            Text("Já tenho uma conta. Entrar", color = Color.Gray)
        }

        // Espaçador final aumentado para garantir empurrar o layout acima da barra de navegação do Android
        Spacer(modifier = Modifier.height(64.dp))
    }
}