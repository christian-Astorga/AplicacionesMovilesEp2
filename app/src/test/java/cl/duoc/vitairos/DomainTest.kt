package cl.duoc.vitairos

import cl.duoc.vitairos.domain.*
import org.junit.Assert.*
import org.junit.Test

class DomainTest {

    @Test
    fun `normalize elimina tildes y pasa a minusculas`() {
        assertEquals("estres academico y sueno", normalize("Estrés Académico y Sueño"))
    }

    @Test
    fun `CrisisDetector detecta frases criticas con y sin tildes`() {
        assertTrue(CrisisDetector.isCritical("A veces pienso en quitarme la vida"))
        assertTrue(CrisisDetector.isCritical("Quiero hacerme daño hoy"))
        assertTrue(CrisisDetector.isCritical("NO QUIERO VIVIR mas"))
        assertFalse(CrisisDetector.isCritical("Hoy tuve un día cansado pero tranquilo"))
    }

    @Test
    fun `NextSteps retorna sugerencia correcta segun animo`() {
        assertEquals("pause", NextSteps.forMood(1).route)
        assertEquals("pause", NextSteps.forMood(2).route)
        assertEquals("pause", NextSteps.forMood(3).route)
        assertEquals("history", NextSteps.forMood(4).route)
        assertEquals("history", NextSteps.forMood(5).route)
    }

    @Test
    fun `ChatEngine responde adecuadamente a cada categoria`() {
        assertEquals("pause", ChatEngine.reply("Me siento muy ansioso y sobrepasado").nextStep?.route)
        assertEquals("pause", ChatEngine.reply("Tengo insomnio y no puedo dormir").nextStep?.route)
        assertEquals("pause", ChatEngine.reply("Mucho estrés por la entrega del examen").nextStep?.route)
        assertEquals("professionals", ChatEngine.reply("Necesito hablar con un psicólogo").nextStep?.route)
        assertTrue(ChatEngine.reply("Hola, solo quiero conversar").chips.isNotEmpty())
        assertEquals("checkin?id=-1", ChatEngine.reply("Hoy caminé por el parque").nextStep?.route)
    }

    @Test
    fun `Catalogs contiene categorias, moods y limite de nota`() {
        assertEquals(5, Catalogs.MOODS.size)
        assertEquals(280, Catalogs.NOTE_MAX)
        assertTrue(Catalogs.CATEGORIES.isNotEmpty())
        assertEquals("Solicitada", Status.REQUESTED)
    }
}
