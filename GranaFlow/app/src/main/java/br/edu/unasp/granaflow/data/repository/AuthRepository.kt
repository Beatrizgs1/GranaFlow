package br.edu.unasp.granaflow.data.repository

import br.edu.unasp.granaflow.core.PasswordHasher
import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.data.local.UserDao
import br.edu.unasp.granaflow.data.local.UserEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

class AuthRepository(
    private val userDao: UserDao,
    private val session: Session,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = session.userId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observe(id)
    }

    suspend fun login(email: String, password: String): Result<Unit> = withContext(dispatcher) {
        val user = userDao.findByEmail(normalize(email))
        if (user == null || !PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            Result.failure(IllegalArgumentException("E-mail ou senha incorretos."))
        } else {
            session.login(user.id)
            Result.success(Unit)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<Unit> = withContext(dispatcher) {
        val normalized = normalize(email)
        if (userDao.findByEmail(normalized) != null) {
            return@withContext Result.failure(IllegalArgumentException("Este e-mail já está cadastrado."))
        }
        val salt = PasswordHasher.newSalt()
        val id = userDao.insert(
            UserEntity(
                name = name.trim(),
                email = normalized,
                passwordHash = PasswordHasher.hash(password, salt),
                salt = salt,
                createdAt = System.currentTimeMillis()
            )
        )
        session.login(id)
        Result.success(Unit)
    }

    suspend fun resetPassword(name: String, email: String, newPassword: String): Result<Unit> = withContext(dispatcher) {
        val user = userDao.findByEmail(normalize(email))
        if (user == null || !user.name.trim().equals(name.trim(), ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("Nome e e-mail não conferem."))
        }
        val salt = PasswordHasher.newSalt()
        userDao.update(user.copy(salt = salt, passwordHash = PasswordHasher.hash(newPassword, salt)))
        Result.success(Unit)
    }

    suspend fun changePassword(current: String, newPassword: String): Result<Unit> = withContext(dispatcher) {
        val id = session.userId.value ?: return@withContext Result.failure(IllegalStateException("Sessão expirada."))
        val user = userDao.get(id) ?: return@withContext Result.failure(IllegalStateException("Usuário não encontrado."))
        if (!PasswordHasher.verify(current, user.salt, user.passwordHash)) {
            return@withContext Result.failure(IllegalArgumentException("Senha atual incorreta."))
        }
        val salt = PasswordHasher.newSalt()
        userDao.update(user.copy(salt = salt, passwordHash = PasswordHasher.hash(newPassword, salt)))
        Result.success(Unit)
    }

    suspend fun updateName(name: String) {
        val id = session.userId.value ?: return
        val user = userDao.get(id) ?: return
        userDao.update(user.copy(name = name.trim()))
    }

    suspend fun updatePhoto(path: String) {
        val id = session.userId.value ?: return
        val user = userDao.get(id) ?: return
        userDao.update(user.copy(photoPath = path))
    }

    fun logout() = session.logout()

    private fun normalize(email: String) = email.trim().lowercase()
}
