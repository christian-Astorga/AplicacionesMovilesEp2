package cl.duoc.vitairos.data

import cl.duoc.vitairos.data.remote.*
import cl.duoc.vitairos.domain.Catalogs
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest

/**
 * Repositorio unificado:
 * - Persistencia local (Room / SQLite)
 * - Sincronización CRUD con microservicio propio (Spring Boot vía Retrofit)
 * - Consumo de API externa de bienestar (ZenQuotes vía Retrofit)
 */
class VitairosRepository(
    private val db: AppDatabase,
    private val api: VitairosApiService = RetrofitClient.vitairosApi,
    private val quoteApi: ExternalQuoteApi = RetrofitClient.externalQuoteApi
) {
    private val mutex = Mutex()

    fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    suspend fun seed() = mutex.withLock {
        if (db.professionalDao().count() == 0) {
            db.professionalDao().insertAll(
                ProfessionalEntity(name = "Dra. Camila Rojas (demo)", role = "Psicóloga", specialties = "Estrés académico, Ansiedad",
                    bio = "Perfil ficticio de demostración.", modality = "Online (simulada)", availability = "Lun a Vie · tarde"),
                ProfessionalEntity(name = "Ps. Mateo Fuentes (demo)", role = "Psicólogo", specialties = "Sueño, Estrés laboral",
                    bio = "Perfil ficticio de demostración.", modality = "Online (simulada)", availability = "Mar y Jue · mañana"),
                ProfessionalEntity(name = "Valentina Soto (demo)", role = "Tutora de bienestar", specialties = "Hábitos, Organización, Apoyo social",
                    bio = "Perfil ficticio de demostración.", modality = "Online (simulada)", availability = "Lun a Sáb · flexible"),
                ProfessionalEntity(name = "Dr. Andrés Paredes (demo)", role = "Psicólogo", specialties = "Relaciones, Familia",
                    bio = "Perfil ficticio de demostración.", modality = "Online (simulada)", availability = "Mié y Vie · tarde")
            )
        }
        if (db.userDao().byEmail("demo@vitairos.cl") == null) {
            val id = db.userDao().insert(
                UserEntity(email = "demo@vitairos.cl", passHash = hash("demo1234"), alias = "Alex", role = "USER",
                    trustedPhone = "912345678", goal = "Dormir mejor")
            ).toInt()

        }
        if (db.userDao().byEmail("pro@vitairos.cl") == null) {
            db.userDao().insert(UserEntity(email = "pro@vitairos.cl", passHash = hash("demo1234"), alias = "Dra. Demo", role = "PRO"))
        }
    }

    // Usuarios
    suspend fun login(email: String, pass: String): UserEntity? =
        db.userDao().byEmail(email.trim().lowercase())?.takeIf { it.passHash == hash(pass) }
    suspend fun register(u: UserEntity): Int? =
        if (db.userDao().byEmail(u.email) != null) null else db.userDao().insert(u).toInt()
    fun observeUser(id: Int) = db.userDao().observe(id)
    suspend fun getUser(id: Int) = db.userDao().get(id)
    suspend fun updateUser(u: UserEntity) = db.userDao().update(u)

    // Check-ins (Room + Sincronización CRUD con Spring Boot)
    fun observeCheckIns(uid: Int) = db.checkInDao().observe(uid)
    suspend fun getCheckIn(id: Int) = db.checkInDao().get(id)
    suspend fun lastCheckIns(uid: Int, n: Int) = db.checkInDao().last(uid, n)

    suspend fun insertCheckIn(c: CheckInEntity): Long = mutex.withLock {
        val saved = api.createCheckIn(c.copy(id = 0).toDto()).toEntity()
        require(saved.id > 0)
        db.checkInDao().insert(saved)
        saved.id.toLong()
    }
    suspend fun updateCheckIn(c: CheckInEntity) = mutex.withLock {
        db.checkInDao().update(api.updateCheckIn(c.id, c.toDto()).toEntity())
    }
    suspend fun deleteCheckIn(c: CheckInEntity) = mutex.withLock {
        val response = api.deleteCheckIn(c.id)
        check(response.isSuccessful) { "HTTP ${response.code()}" }
        db.checkInDao().delete(c)
    }
    fun observeProfessionals() = db.professionalDao().observeAll()
    suspend fun getProfessional(id: Int) = db.professionalDao().get(id)
    fun observeAppointments(uid: Int) = db.appointmentDao().observeByUser(uid)
    fun observeSharedAppointments() = db.appointmentDao().observeShared()
    suspend fun insertAppointment(a: AppointmentEntity): Long = mutex.withLock {
        val saved = api.createAppointment(a.copy(id = 0).toDto()).toEntity()
        require(saved.id > 0)
        db.appointmentDao().insert(saved)
        saved.id.toLong()
    }
    suspend fun updateAppointment(a: AppointmentEntity) = mutex.withLock {
        db.appointmentDao().update(api.updateAppointment(a.id, a.toDto()).toEntity())
    }
    suspend fun deleteAppointment(a: AppointmentEntity) = mutex.withLock {
        val response = api.deleteAppointment(a.id)
        check(response.isSuccessful) { "HTTP ${response.code()}" }
        db.appointmentDao().delete(a)
    }
    suspend fun syncWithBackend(uid: Int): Result<String> = runCatching {
        mutex.withLock {
            val checks = api.getCheckInsByUser(uid)
            val appointments = api.getAppointmentsByUser(uid)
            val pros = api.getProfessionals()
            db.checkInDao().clearUser(uid)
            checks.forEach { db.checkInDao().insert(it.toEntity()) }
            db.appointmentDao().clearUser(uid)
            appointments.forEach { db.appointmentDao().insert(it.toEntity()) }
            db.professionalDao().insertAll(*pros.map { it.toEntity() }.toTypedArray())
            "Servidor conectado · ${checks.size} check-ins, ${appointments.size} citas y ${pros.size} profesionales en Spring Boot"
        }
    }

    // Consumo de API externa (ZenQuotes)
    suspend fun fetchDailyQuote(): Result<QuoteDto> = runCatching {
        val list = quoteApi.getRandomQuote()
        list.firstOrNull() ?: throw IllegalStateException("Sin frase disponible")
    }
}
