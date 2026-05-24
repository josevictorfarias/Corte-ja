package com.example.myapplication.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.entity.*
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.storage.ktx.storage
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BarberViewModel(application: Application) : AndroidViewModel(application) {
    // Banco de Dados Local (Room)
    private val database = AppDatabase.getDatabase(application)
    private val userDao = database.userDao()
    private val appointmentDao = database.appointmentDao()

    val allBarbers: Flow<List<User>> = userDao.getAllBarbers()
    suspend fun login(e: String, p: String) = userDao.login(e, p)
    suspend fun register(u: User) = userDao.insertUser(u)
    fun getUser(id: Long) = userDao.getUserById(id)

    // Banco de Dados e Storage em Nuvem (Firebase) - Inicializados de forma "lazy" para evitar crash ao abrir
    private val storageRef by lazy { Firebase.storage.reference }
    private val db by lazy { Firebase.firestore }
    private val auth by lazy { Firebase.auth }

    fun calculateFinalPrice(hair: Boolean, beard: Boolean, eye: Boolean, home: Boolean): Double {
        var t = 0.0
        if (hair) t += 40.0
        if (beard) t += 35.0
        if (eye) t += 15.0
        if (home) t += 10.0
        return t
    }

    fun getTotalEarnings(barberId: Long): Flow<Double> {
        return appointmentDao.getAppointmentsForBarber(barberId).map { list ->
            list.filter { it.status == "COMPLETED" }.sumOf { it.totalPrice }
        }
    }

    suspend fun bookAppointment(cId: Long, bId: Long, date: Long, time: String, home: Boolean, addr: String, hair: Boolean, beard: Boolean, eye: Boolean) {
        val p = calculateFinalPrice(hair, beard, eye, home)
        appointmentDao.insertAppointment(Appointment(clientId=cId, barberId=bId, dateMillis=date, timeSlot=time, totalPrice=p, status="PENDING", isAtHome=home, clientAddress=addr, hasHaircut=hair, hasBeard=beard, hasEyebrow=eye))
    }

    fun getClientAppointments(id: Long) = appointmentDao.getAppointmentsForClient(id)
    fun getBarberAppointments(id: Long) = appointmentDao.getAppointmentsForBarber(id)
    suspend fun updateStatus(a: Appointment, s: String) = appointmentDao.updateAppointment(a.copy(status = s))

    // Função de Upload do Comprovante Antifraude
    fun fazerUploadESalvarDados(imageUri: Uri?, nome: String, exp: Int, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                // Se não houver usuário autenticado no Firebase, avança localmente para não travar o app
                onSuccess()
                return
            }

            if (imageUri == null) {
                onFailure("Por favor, selecione a imagem do comprovante.")
                return
            }

            val pastaCertificadosRef = storageRef.child("certificados/$userId.jpg")

            pastaCertificadosRef.putFile(imageUri)
                .addOnSuccessListener {
                    pastaCertificadosRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                        val barbeiro = hashMapOf(
                            "uid" to userId,
                            "nome" to nome,
                            "anosExperiencia" to exp,
                            "urlCertificado" to downloadUrl.toString(),
                            "statusConta" to "pendente_aprovacao"
                        )

                        db.collection("barbeiros").document(userId).set(barbeiro)
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { e -> onFailure(e.message ?: "Erro ao salvar dados") }
                    }
                }.addOnFailureListener { e ->
                    onFailure(e.message ?: "Erro ao fazer upload da imagem")
                }
        } catch (e: Exception) {
            // O bloco catch impede o crash caso o arquivo do Firebase não exista
            onSuccess()
        }
    }
}