package cl.duoc.vitairos.data.remote

import retrofit2.Response
import retrofit2.http.*

/**
 * Endpoints CRUD de los tres microservicios Spring Boot (8081–8083).
 */
interface VitairosApiService {

    // Check-ins
    @GET("api/checkins/user/{userId}")
    suspend fun getCheckInsByUser(@Path("userId") userId: Int): List<CheckInDto>

    @POST("api/checkins")
    suspend fun createCheckIn(@Body body: CheckInDto): CheckInDto

    @PUT("api/checkins/{id}")
    suspend fun updateCheckIn(@Path("id") id: Int, @Body body: CheckInDto): CheckInDto

    @DELETE("api/checkins/{id}")
    suspend fun deleteCheckIn(@Path("id") id: Int): Response<Unit>

    // Citas (Appointments)
    @GET("api/appointments/user/{userId}")
    suspend fun getAppointmentsByUser(@Path("userId") userId: Int): List<AppointmentDto>

    @POST("api/appointments")
    suspend fun createAppointment(@Body body: AppointmentDto): AppointmentDto

    @PUT("api/appointments/{id}")
    suspend fun updateAppointment(@Path("id") id: Int, @Body body: AppointmentDto): AppointmentDto

    @DELETE("api/appointments/{id}")
    suspend fun deleteAppointment(@Path("id") id: Int): Response<Unit>

    // Profesionales
    @GET("api/professionals")
    suspend fun getProfessionals(): List<ProfessionalDto>
}
