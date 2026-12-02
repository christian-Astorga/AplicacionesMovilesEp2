
package cl.duoc.vitairos

import android.content.SharedPreferences
import cl.duoc.vitairos.VitairosApp
import cl.duoc.vitairos.data.UserEntity
import cl.duoc.vitairos.data.VitairosRepository
import cl.duoc.vitairos.ui.viewmodels.AuthViewModel
import cl.duoc.vitairos.ui.viewmodels.AuthUiState
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val app = mockk<VitairosApp>(relaxed = true)
    private val repo = mockk<VitairosRepository>(relaxed = true)
    private val prefs = mockk<SharedPreferences>(relaxed = true)
    private val editor = mockk<SharedPreferences.Editor>(relaxed = true)

    private val demoUser = UserEntity(
        id = 1,
        email = "demo@vitairos.cl",
        passHash = "hash",
        alias = "Alex",
        role = "USER"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)

        every { app.repo } returns repo
        every { app.prefs } returns prefs

        every { prefs.edit() } returns editor
        every { editor.putInt(any(), any()) } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.putBoolean(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor

        every { prefs.getInt("uid", 0) } returns 0
        every { prefs.getBoolean("onboarded", false) } returns false
        every { prefs.getString("role", "USER") } returns "USER"
        every { repo.observeUser(any()) } returns flowOf(demoUser)
    }

    @After
    fun cleanup() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): AuthViewModel {
        return AuthViewModel(app) { email ->
            Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                .matches(email)
        }
    }

    private fun fillValidForm(vm: AuthViewModel) {
        vm.edit("email") {
            it.copy(email = "demo@vitairos.cl")
        }
        vm.edit("password") {
            it.copy(password = "demo1234")
        }
        vm.edit("alias") {
            it.copy(alias = "Alex")
        }
        vm.edit("phone") {
            it.copy(phone = "912345678")
        }
        vm.edit("accepted") {
            it.copy(accepted = true)
        }
    }

    @Test
    fun initialRoutes() = runTest(dispatcher) {
        val vm = createViewModel()

        assertEquals("onboarding", vm.startRoute())

        every {
            prefs.getBoolean("onboarded", false)
        } returns true

        assertEquals("login", vm.startRoute())

        every { prefs.getInt("uid", 0) } returns 1

        assertEquals("home", vm.startRoute())

        every {
            prefs.getString("role", "USER")
        } returns "PRO"

        assertEquals("pro_home", vm.startRoute())

        advanceUntilIdle()
    }

    @Test
    fun onboardingAndPin() = runTest(dispatcher) {
        val vm = createViewModel()

        assertFalse(vm.onboarded())

        vm.setOnboarded()

        verify {
            editor.putBoolean("onboarded", true)
        }

        every {
            prefs.getString("pin", null)
        } returns "1234"

        assertEquals("1234", vm.storedPin())

        advanceUntilIdle()
    }

    @Test
    fun invalidLogin() = runTest(dispatcher) {
        val vm = createViewModel()

        vm.login {
            fail("No debe iniciar sesion")
        }

        advanceUntilIdle()

        assertTrue(vm.ui.value.errors.containsKey("email"))
        assertTrue(vm.ui.value.errors.containsKey("password"))

        coVerify(exactly = 0) {
            repo.login(any(), any())
        }

        vm.edit("email") {
            it.copy(email = "demo@vitairos.cl")
        }

        assertFalse(vm.ui.value.errors.containsKey("email"))
    }

    @Test
    fun incorrectCredentials() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        coEvery {
            repo.login(any(), any())
        } returns null

        vm.login {
            fail("Credenciales incorrectas")
        }

        advanceUntilIdle()

        assertEquals(
            "Correo o contraseña incorrectos",
            vm.ui.value.errors["form"]
        )
    }

    @Test
    fun successfulLogin() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        coEvery {
            repo.login("demo@vitairos.cl", "demo1234")
        } returns demoUser

        var role: String? = null

        vm.login {
            role = it
        }

        advanceUntilIdle()

        assertEquals("USER", role)
        assertEquals(demoUser, vm.user.value)

        verify {
            editor.putInt("uid", 1)
            editor.putString("role", "USER")
        }
    }

    @Test
    fun invalidRegistration() = runTest(dispatcher) {
        val vm = createViewModel()

        vm.register {
            fail("No debe registrar datos invalidos")
        }

        advanceUntilIdle()

        val errors = vm.ui.value.errors

        assertTrue(errors.containsKey("email"))
        assertTrue(errors.containsKey("password"))
        assertTrue(errors.containsKey("alias"))
        assertTrue(errors.containsKey("phone"))
        assertTrue(errors.containsKey("accepted"))

        coVerify(exactly = 0) {
            repo.register(any())
        }
    }

    @Test
    fun duplicateRegistration() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        every { repo.hash(any()) } returns "hash"

        coEvery {
            repo.register(any())
        } returns null

        vm.register {
            fail("No debe registrar correo duplicado")
        }

        advanceUntilIdle()

        assertEquals(
            "Este correo ya está registrado",
            vm.ui.value.errors["email"]
        )
    }

    @Test
    fun successfulRegistration() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        vm.edit("email") {
            it.copy(email = " DEMO@vitairos.cl ")
        }

        every { repo.hash(any()) } returns "hash"

        coEvery {
            repo.register(any())
        } returns 1

        var role: String? = null

        vm.register {
            role = it
        }

        advanceUntilIdle()

        assertEquals("USER", role)

        coVerify {
            repo.register(match {
                it.email == "demo@vitairos.cl" &&
                        it.alias == "Alex" &&
                        it.trustedPhone == "912345678"
            })
        }

        verify {
            editor.putInt("uid", 1)
        }
    }

    @Test
    fun professionalRegistration() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        vm.edit("role") {
            it.copy(role = "PRO", phone = "")
        }

        every { repo.hash(any()) } returns "hash"

        coEvery {
            repo.register(any())
        } returns 2

        var role: String? = null

        vm.register {
            role = it
        }

        advanceUntilIdle()

        assertEquals("PRO", role)

        coVerify {
            repo.register(match {
                it.role == "PRO" &&
                        it.trustedPhone.isEmpty()
            })
        }
    }

    @Test
    fun demoUserAndProfessional() = runTest(dispatcher) {
        val vm = createViewModel()

        val professional = demoUser.copy(
            id = 2,
            email = "pro@vitairos.cl",
            role = "PRO"
        )

        coEvery {
            repo.login("demo@vitairos.cl", "demo1234")
        } returns demoUser

        coEvery {
            repo.login("pro@vitairos.cl", "demo1234")
        } returns professional

        var role: String? = null

        vm.demo("USER") {
            role = it
        }

        advanceUntilIdle()

        assertEquals("USER", role)

        vm.demo("PRO") {
            role = it
        }

        advanceUntilIdle()

        assertEquals("PRO", role)
    }

    @Test
    fun logoutClearsSession() = runTest(dispatcher) {
        val vm = createViewModel()
        fillValidForm(vm)

        vm.logout()

        advanceUntilIdle()

        assertEquals(AuthUiState(), vm.ui.value)
        assertNull(vm.user.value)

        verify {
            editor.remove("uid")
            editor.remove("role")
            editor.remove("pin")
            editor.remove("pending_title")
            editor.remove("pending_route")
        }
    }

    @Test
    fun updateUserProfile() = runTest(dispatcher) {
        every {
            prefs.getInt("uid", 0)
        } returns 1

        val vm = createViewModel()

        advanceUntilIdle()

        vm.updateUser {
            it.copy(alias = "Nuevo alias")
        }

        advanceUntilIdle()

        coVerify {
            repo.updateUser(match {
                it.id == 1 &&
                        it.alias == "Nuevo alias"
            })
        }
    }

    @Test
    fun updateWithoutSession() = runTest(dispatcher) {
        val vm = createViewModel()

        advanceUntilIdle()

        vm.updateUser {
            it.copy(alias = "Nuevo alias")
        }

        advanceUntilIdle()

        coVerify(exactly = 0) {
            repo.updateUser(any())
        }
    }
}
