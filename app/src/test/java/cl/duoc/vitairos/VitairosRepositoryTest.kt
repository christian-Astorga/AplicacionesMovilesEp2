package cl.duoc.vitairos

import cl.duoc.vitairos.data.*
import cl.duoc.vitairos.data.remote.*
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class VitairosRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var userDao: UserDao
    private lateinit var checkInDao: CheckInDao
    private lateinit var professionalDao: ProfessionalDao
    private lateinit var appointmentDao: AppointmentDao
    private lateinit var api: VitairosApiService
    private lateinit var quoteApi: ExternalQuoteApi
    private lateinit var repo: VitairosRepository

    @Before
    fun setUp() {
        db = mockk()
        userDao = mockk(relaxed = true)
        checkInDao = mockk(relaxed = true)
        professionalDao = mockk(relaxed = true)
        appointmentDao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        quoteApi = mockk(relaxed = true)

        every { db.userDao() } returns userDao
        every { db.checkInDao() } returns checkInDao
        every { db.professionalDao() } returns professionalDao
        every { db.appointmentDao() } returns appointmentDao

        repo = VitairosRepository(db, api, quoteApi)
    }

    @Test
    fun `hash genera SHA-256 deterministico de 64 caracteres`() {
        val h1 = repo.hash("demo1234")
        val h2 = repo.hash("demo1234")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertNotEquals(h1, repo.hash("otraClave"))
    }

    @Test
    fun `login retorna usuario si credenciales son validas y null si fallan`() = runTest {
        val user = UserEntity(id = 1, email = "demo@vitairos.cl", passHash = repo.hash("demo1234"), alias = "Alex", role = "USER")
        coEvery { userDao.byEmail("demo@vitairos.cl") } returns user

        val ok = repo.login("  DEMO@vitairos.cl ", "demo1234")
        val badPass = repo.login("demo@vitairos.cl", "wrong")

        assertNotNull(ok)
        assertEquals("Alex", ok?.alias)
        assertNull(badPass)
    }

    @Test
    fun `register impide correo duplicado y registra usuario nuevo`() = runTest {
        val existing = UserEntity(id = 1, email = "existe@vitairos.cl", passHash = "x", alias = "A", role = "USER")
        val fresh = UserEntity(email = "nuevo@vitairos.cl", passHash = "x", alias = "B", role = "USER")

        coEvery { userDao.byEmail("existe@vitairos.cl") } returns existing
        coEvery { userDao.byEmail("nuevo@vitairos.cl") } returns null
        coEvery { userDao.insert(fresh) } returns 42L

        assertNull(repo.register(existing))
        assertEquals(42, repo.register(fresh))
    }

    @Test
    fun `insertCheckIn guarda en Room y envia POST al microservicio Spring Boot`() = runTest {
        val entity = CheckInEntity(userId = 1, mood = 4, note = "Me siento bien")
        coEvery { checkInDao.insert(entity.copy(id = 10)) } returns 10L
        coEvery { api.createCheckIn(any()) } returns entity.copy(id = 10).toDto()

        val id = repo.insertCheckIn(entity)

        assertEquals(10L, id)
        coVerify(exactly = 1) { checkInDao.insert(entity.copy(id = 10)) }
        coVerify(exactly = 1) { api.createCheckIn(match { it.id == null && it.mood == 4 }) }
    }

    @Test
    fun `servidor caido no confirma guardado local`() = runTest {
        val entity = CheckInEntity(userId = 1, mood = 3)
        coEvery { api.createCheckIn(any()) } throws RuntimeException("Connection refused")
        assertTrue(runCatching { repo.insertCheckIn(entity) }.isFailure)
        coVerify(exactly = 0) { checkInDao.insert(any()) }
    }

    @Test
    fun `updateCheckIn y deleteCheckIn sincronizan con Room y API`() = runTest {
        val entity = CheckInEntity(id = 5, userId = 1, mood = 5, note = "Actualizado")
        coEvery { api.updateCheckIn(5, any()) } returns entity.toDto()
        coEvery { api.deleteCheckIn(5) } returns Response.success(Unit)

        repo.updateCheckIn(entity)
        repo.deleteCheckIn(entity)

        coVerify(exactly = 1) { checkInDao.update(entity) }
        coVerify(exactly = 1) { api.updateCheckIn(5, any()) }
        coVerify(exactly = 1) { checkInDao.delete(entity) }
        coVerify(exactly = 1) { api.deleteCheckIn(5) }
    }

    @Test
    fun `insertAppointment y updateAppointment sincronizan con Room y API`() = runTest {
        val appt = AppointmentEntity(
            id = 0, userId = 1, professionalId = 2, professionalName = "Dra. Camila",
            slot = "Lun 10:00", reason = "Ansiedad", shareContext = true, status = "Solicitada"
        )
        coEvery { appointmentDao.insert(appt) } returns 3L
        coEvery { api.createAppointment(any()) } returns appt.copy(id = 3).toDto()

        val id = repo.insertAppointment(appt)
        assertEquals(3L, id)
        coVerify(exactly = 1) { api.createAppointment(match { it.id == null }) }

        val updated = appt.copy(id = 3, status = "Confirmada")
        coEvery { api.updateAppointment(3, any()) } returns updated.toDto()
        repo.updateAppointment(updated)
        coVerify(exactly = 1) { appointmentDao.update(updated) }
        coVerify(exactly = 1) { api.updateAppointment(3, any()) }
    }

    @Test
    fun `syncWithBackend retorna resumen cuando Spring Boot responde`() = runTest {
        coEvery { api.getCheckInsByUser(1) } returns listOf(CheckInDto(id = 1, userId = 1, mood = 4))
        coEvery { api.getAppointmentsByUser(1) } returns emptyList()
        coEvery { api.getProfessionals() } returns listOf(
            ProfessionalDto(1, "Dra. Demo", "Psicóloga", "Ansiedad", "Bio", "Online", "Lun")
        )

        val result = repo.syncWithBackend(1)

        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().contains("1 check-ins"))
        coVerify { checkInDao.clearUser(1) }
        coVerify { checkInDao.insert(match { it.id == 1 && it.mood == 4 }) }
    }

    @Test
    fun `fetchDailyQuote retorna frase desde API externa y maneja errores`() = runTest {
        coEvery { quoteApi.getRandomQuote() } returns listOf(QuoteDto("Respira profundo", "Autor Demo"))

        val ok = repo.fetchDailyQuote()
        assertTrue(ok.isSuccess)
        assertEquals("Respira profundo", ok.getOrThrow().quote)

        coEvery { quoteApi.getRandomQuote() } throws RuntimeException("Timeout")
        val fail = repo.fetchDailyQuote()
        assertTrue(fail.isFailure)
    }
    @Test
    fun `delete appointment checks HTTP before deleting cache`() = runTest {
        val a = AppointmentEntity(id = 9, userId = 1, professionalId = 2, professionalName = "Demo", slot = "10:00", reason = "Demo test", shareContext = false, status = "Solicitada")
        coEvery { api.deleteAppointment(9) } returns Response.success(Unit)
        repo.deleteAppointment(a)
        coVerify { appointmentDao.delete(a) }
    }
    @Test
    fun `empty external response is failure`() = runTest {
        coEvery { quoteApi.getRandomQuote() } returns emptyList()
        assertTrue(repo.fetchDailyQuote().isFailure)
    }
    @Test
    fun `sync failure preserves cache`() = runTest {
        coEvery { api.getCheckInsByUser(1) } throws IllegalStateException("offline")
        assertTrue(repo.syncWithBackend(1).isFailure)
        coVerify(exactly = 0) { checkInDao.clearUser(any()) }
    }
    @Test
    fun `seed and user access delegate to DAO`() = runTest {
        coEvery { professionalDao.count() } returns 0
        coEvery { userDao.byEmail(any()) } returns null
        repo.seed()
        coVerify { professionalDao.count() }
        val u = UserEntity(id = 1, email = "a@b.cl", passHash = "x", alias = "A", role = "USER")
        coEvery { userDao.get(1) } returns u
        assertEquals(u, repo.getUser(1))
        repo.updateUser(u)
        coVerify { userDao.update(u) }
        repo.getCheckIn(1)
        repo.lastCheckIns(1, 5)
        repo.getProfessional(1)
    }
}
