package cl.duoc.vitairos.data.remote

import cl.duoc.vitairos.data.AppointmentEntity
import cl.duoc.vitairos.data.CheckInEntity
import cl.duoc.vitairos.data.ProfessionalEntity
import com.google.gson.annotations.SerializedName

data class CheckInDto(
    val id: Long? = null,
    val userId: Int,
    val mood: Int,
    val category: String? = null,
    val tags: String = "",
    val energy: Int? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long? = null
)

fun CheckInEntity.toDto() = CheckInDto(
    id = if (id == 0) null else id.toLong(),
    userId = userId,
    mood = mood,
    category = category,
    tags = tags,
    energy = energy,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun CheckInDto.toEntity() = CheckInEntity(
    id = (id ?: 0L).toInt(),
    userId = userId,
    mood = mood,
    category = category,
    tags = tags,
    energy = energy,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt
)

data class AppointmentDto(
    val id: Long? = null,
    val userId: Int,
    val professionalId: Int,
    val professionalName: String,
    val slot: String,
    val reason: String,
    val shareContext: Boolean,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)

fun AppointmentEntity.toDto() = AppointmentDto(
    id = if (id == 0) null else id.toLong(),
    userId = userId,
    professionalId = professionalId,
    professionalName = professionalName,
    slot = slot,
    reason = reason,
    shareContext = shareContext,
    status = status,
    createdAt = createdAt
)

fun AppointmentDto.toEntity() = AppointmentEntity(
    id = (id ?: 0L).toInt(),
    userId = userId,
    professionalId = professionalId,
    professionalName = professionalName,
    slot = slot,
    reason = reason,
    shareContext = shareContext,
    status = status,
    createdAt = createdAt
)

data class ProfessionalDto(
    val id: Long? = null,
    val name: String,
    val role: String,
    val specialties: String,
    val bio: String,
    val modality: String,
    val availability: String
)

fun ProfessionalDto.toEntity() = ProfessionalEntity(
    id = (id ?: 0L).toInt(),
    name = name,
    role = role,
    specialties = specialties,
    bio = bio,
    modality = modality,
    availability = availability
)

// DTO para API Externa (ZenQuotes: https://zenquotes.io/api/random)
data class QuoteDto(
    @SerializedName("q") val quote: String,
    @SerializedName("a") val author: String
)
