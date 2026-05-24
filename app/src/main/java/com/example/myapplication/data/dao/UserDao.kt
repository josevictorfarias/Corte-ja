package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // Insere um novo usuário (Registro)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    // Atualiza dados do usuário (O que estava dando erro no ViewModel!)
    @Update
    suspend fun updateUser(user: User)

    // Busca para o Login
    @Query("SELECT * FROM users WHERE email = :email AND password = :pass LIMIT 1")
    suspend fun login(email: String, pass: String): User?

    // Busca usuário por Email (útil para verificar se já existe)
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    // Busca usuário por ID (usado no perfil)
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: Long): Flow<User?>

    // Busca todos os barbeiros para a lista principal
    @Query("SELECT * FROM users WHERE role = 'BARBER'")
    fun getAllBarbers(): Flow<List<User>>
}