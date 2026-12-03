package br.edu.unasp.granaflow

import br.edu.unasp.granaflow.data.repository.AuthRepository
import br.edu.unasp.granaflow.presentation.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var session: FakeSession
    private lateinit var vm: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        session = FakeSession()
        vm = AuthViewModel(AuthRepository(FakeUserDao(), session, dispatcher))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun invalidEmailShowsError() = runTest(dispatcher) {
        vm.onEmail("beatriz")
        vm.onPassword("123456")
        vm.submit()
        assertEquals("Informe um e-mail válido.", vm.state.value.error)
        assertNull(session.userId.value)
    }

    @Test
    fun registerLogsIn() = runTest(dispatcher) {
        vm.toggleMode()
        vm.onName("Beatriz")
        vm.onEmail("Beatriz@Email.com")
        vm.onPassword("123456")
        vm.submit()
        advanceUntilIdle()
        assertNull(vm.state.value.error)
        assertFalse(vm.state.value.loading)
        assertEquals(1L, session.userId.value)
    }

    @Test
    fun wrongPasswordFails() = runTest(dispatcher) {
        vm.toggleMode()
        vm.onName("Beatriz")
        vm.onEmail("beatriz@email.com")
        vm.onPassword("123456")
        vm.submit()
        advanceUntilIdle()
        session.logout()
        vm.toggleMode()
        vm.onPassword("errada1")
        vm.submit()
        advanceUntilIdle()
        assertEquals("E-mail ou senha incorretos.", vm.state.value.error)
        assertNull(session.userId.value)
    }

    @Test
    fun duplicateEmailFails() = runTest(dispatcher) {
        vm.toggleMode()
        vm.onName("Beatriz")
        vm.onEmail("beatriz@email.com")
        vm.onPassword("123456")
        vm.submit()
        advanceUntilIdle()
        session.logout()
        vm.onPassword("123456")
        vm.submit()
        advanceUntilIdle()
        assertNotNull(vm.state.value.error)
        assertEquals("Este e-mail já está cadastrado.", vm.state.value.error)
    }
}
