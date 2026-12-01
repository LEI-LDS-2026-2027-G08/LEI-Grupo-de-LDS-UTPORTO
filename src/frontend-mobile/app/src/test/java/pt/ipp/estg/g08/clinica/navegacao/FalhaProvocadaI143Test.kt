package pt.ipp.estg.g08.clinica.navegacao

import org.junit.Assert.assertEquals
import org.junit.Test

/** I143 — FALHA PROVOCADA (não integrar): teste unitário que falha de propósito. */
class FalhaProvocadaI143Test {
    @Test
    fun `falha provocada da I143 na etapa de testes unitarios`() {
        assertEquals("rota errada de propósito", "animais/12", Rotas.animalDetalhe(13))
    }
}
