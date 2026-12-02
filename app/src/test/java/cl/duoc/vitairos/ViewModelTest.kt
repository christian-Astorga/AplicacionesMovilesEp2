package cl.duoc.vitairos

import android.app.Application
import cl.duoc.vitairos.data.*
import cl.duoc.vitairos.data.remote.QuoteDto
import cl.duoc.vitairos.ui.viewmodels.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<VitairosRepository>(relaxed = true)
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { Dispatchers.resetMain() }

    @Test fun quoteSuccessAndFailure() = runTest(dispatcher) {
        coEvery { repo.fetchDailyQuote() } returns Result.success(QuoteDto("Demo", "Autor"))
        val vm = WellnessQuoteViewModel(app, repo)
        advanceUntilIdle()
        assertEquals("Demo", vm.ui.value.quote)
        assertFalse(vm.ui.value.loading)
        coEvery { repo.fetchDailyQuote() } returns Result.failure(IllegalStateException())
        vm.refreshQuote()
        advanceUntilIdle()
        assertNotNull(vm.ui.value.error)
        assertNull(vm.ui.value.quote)
        coEvery { repo.syncWithBackend(1) } returns Result.success("OK")
        vm.syncWithBackend(1)
        advanceUntilIdle()
        assertEquals("OK", vm.ui.value.syncMessage)
        coEvery { repo.syncWithBackend(1) } returns Result.failure(IllegalStateException())
        vm.syncWithBackend(1)
        advanceUntilIdle()
        assertTrue(vm.ui.value.syncMessage!!.contains("No se pudo"))
    }

    @Test fun checkInValidationAndSave() = runTest(dispatcher) {
        every { repo.observeCheckIns(1) } returns flowOf(emptyList())
        val vm = CheckInViewModel(app, repo, 1)
        vm.save()
        assertNotNull(vm.ui.value.moodError)
        vm.setMood(4)
        vm.setNote("x".repeat(10000))
        vm.save()
        assertNotNull(vm.ui.value.noteError)
        vm.setNote("Demo")
        vm.setCategory("Estudio")
        vm.toggleTag("Sueño")
        vm.setEnergy(3)
        coEvery { repo.insertCheckIn(any()) } returns 1L
        vm.save()
        advanceUntilIdle()
        assertTrue(vm.ui.value.saved)
        coVerify { repo.insertCheckIn(match { it.mood == 4 && it.note == "Demo" }) }
    }

    @Test fun agendaValidationAndOperations() = runTest(dispatcher) {
        every { repo.observeProfessionals() } returns flowOf(emptyList())
        every { repo.observeAppointments(1) } returns flowOf(emptyList())
        val vm = AgendaViewModel(app, repo, 1)
        assertNotNull(vm.reasonError("a"))
        assertNotNull(vm.reasonError("x".repeat(141)))
        assertNull(vm.reasonError("Motivo demo"))
        val ap = AppointmentEntity(id=2, userId=1, professionalId=1, professionalName="Demo", slot="10:00", reason="Motivo demo", shareContext=false, status="Solicitada")
        vm.reschedule(ap, "11:00")
        advanceUntilIdle()
        coVerify { repo.updateAppointment(match { it.slot == "11:00" }) }
        vm.delete(ap)
        advanceUntilIdle()
        coVerify { repo.deleteAppointment(ap) }
    }
}
