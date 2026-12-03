package br.edu.unasp.granaflow

import br.edu.unasp.granaflow.core.Session
import br.edu.unasp.granaflow.data.local.UserDao
import br.edu.unasp.granaflow.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class FakeSession : Session {
    override val userId = MutableStateFlow<Long?>(null)
    override val darkTheme: StateFlow<Boolean> = MutableStateFlow(false)
    override fun login(id: Long) { userId.value = id }
    override fun logout() { userId.value = null }
    override fun setDarkTheme(enabled: Boolean) { (darkTheme as MutableStateFlow).value = enabled }
}

class FakeUserDao : UserDao {
    private val users = MutableStateFlow<Map<Long, UserEntity>>(emptyMap())
    private var nextId = 1L

    override suspend fun insert(user: UserEntity): Long {
        if (users.value.values.any { it.email == user.email }) error("UNIQUE constraint failed")
        val id = nextId++
        users.value = users.value + (id to user.copy(id = id))
        return id
    }

    override suspend fun update(user: UserEntity) {
        users.value = users.value + (user.id to user)
    }

    override suspend fun findByEmail(email: String): UserEntity? = users.value.values.firstOrNull { it.email == email }

    override suspend fun get(id: Long): UserEntity? = users.value[id]

    override fun observe(id: Long): Flow<UserEntity?> = users.map { it[id] }
}

