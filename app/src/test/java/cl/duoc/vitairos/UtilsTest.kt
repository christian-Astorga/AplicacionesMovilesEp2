package cl.duoc.vitairos

import cl.duoc.vitairos.utils.fakeSlots
import cl.duoc.vitairos.utils.streak
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class UtilsTest {

    @Test
    fun `streak calcula dias consecutivos correctamente`() {
        val today = LocalDate.now()
        val days = setOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, streak(days))
    }

    @Test
    fun `streak retorna cero cuando no hay registros recientes`() {
        val oldDays = setOf(LocalDate.now().minusDays(5))
        assertEquals(0, streak(oldDays))
        assertEquals(0, streak(emptySet()))
    }

    @Test
    fun `fakeSlots genera 9 bloques horarios para los proximos 3 dias`() {
        val slots = fakeSlots()
        assertEquals(9, slots.size)
    }
}
