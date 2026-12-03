package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Cada código WMO es un caso JUnit independiente y verifica una salida real. */
@RunWith(Parameterized::class)
class WeatherCodeParameterizedTest(private val code: Int?, private val expected: String) {
    @Test fun translatesWmoCode() {
        assertEquals("Código WMO: $code", expected, WeatherDescription.fromCode(code))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "WMO {0} => {1}")
        fun cases(): Collection<Array<Any?>> = listOf(
            arrayOf<Any?>(0, "Despejado"),
            arrayOf<Any?>(1, "Mayormente despejado"),
            arrayOf<Any?>(2, "Mayormente despejado"),
            arrayOf<Any?>(3, "Nublado"),
            arrayOf<Any?>(45, "Niebla"),
            arrayOf<Any?>(48, "Niebla"),
            arrayOf<Any?>(51, "Llovizna"),
            arrayOf<Any?>(53, "Llovizna"),
            arrayOf<Any?>(55, "Llovizna"),
            arrayOf<Any?>(56, "Llovizna"),
            arrayOf<Any?>(57, "Llovizna"),
            arrayOf<Any?>(61, "Lluvia"),
            arrayOf<Any?>(63, "Lluvia"),
            arrayOf<Any?>(65, "Lluvia"),
            arrayOf<Any?>(66, "Lluvia"),
            arrayOf<Any?>(67, "Lluvia"),
            arrayOf<Any?>(71, "Nieve"),
            arrayOf<Any?>(73, "Nieve"),
            arrayOf<Any?>(75, "Nieve"),
            arrayOf<Any?>(77, "Nieve"),
            arrayOf<Any?>(80, "Chubascos"),
            arrayOf<Any?>(81, "Chubascos"),
            arrayOf<Any?>(82, "Chubascos"),
            arrayOf<Any?>(85, "Chubascos de nieve"),
            arrayOf<Any?>(86, "Chubascos de nieve"),
            arrayOf<Any?>(95, "Tormenta"),
            arrayOf<Any?>(96, "Tormenta"),
            arrayOf<Any?>(99, "Tormenta"),
            arrayOf<Any?>(-1, "Condiciones no disponibles"),
            arrayOf<Any?>(999, "Condiciones no disponibles"),
            arrayOf<Any?>(100, "Condiciones no disponibles"),
            arrayOf<Any?>(4, "Condiciones no disponibles"),
            arrayOf<Any?>(null, "Condiciones no disponibles")
        )
    }
}
