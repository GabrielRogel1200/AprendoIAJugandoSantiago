package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Comprueba límites y entradas inválidas para coordenadas usadas en el mapa. */
@RunWith(Parameterized::class)
class CoordinatesParameterizedTest(
    private val axis: String,
    private val value: String,
    private val shouldReject: Boolean
) {
    @Test fun validatesCoordinate() {
        val latitude = if (axis == "latitude") value else "-33.44"
        val longitude = if (axis == "longitude") value else "-70.65"
        val errors = FormValidators.point("Lugar", latitude, longitude, "QR-PRUEBA")
        assertEquals("$axis=$value", shouldReject, errors.containsKey(axis))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}={1} rechaza={2}")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("latitude", "-90", false),
            arrayOf("latitude", "90", false),
            arrayOf("latitude", "-89.999", false),
            arrayOf("latitude", "89.999", false),
            arrayOf("latitude", "0", false),
            arrayOf("latitude", "-0.0", false),
            arrayOf("latitude", "33.5", false),
            arrayOf("latitude", "-90.0001", true),
            arrayOf("latitude", "90.0001", true),
            arrayOf("latitude", "-180", true),
            arrayOf("latitude", "180", true),
            arrayOf("latitude", "NaN", true),
            arrayOf("latitude", "Infinity", true),
            arrayOf("latitude", "-Infinity", true),
            arrayOf("latitude", "abc", true),
            arrayOf("latitude", "", true),
            arrayOf("latitude", "   ", true),
            arrayOf("longitude", "-180", false),
            arrayOf("longitude", "180", false),
            arrayOf("longitude", "-179.999", false),
            arrayOf("longitude", "179.999", false),
            arrayOf("longitude", "0", false),
            arrayOf("longitude", "-0.0", false),
            arrayOf("longitude", "70.5", false),
            arrayOf("longitude", "-180.0001", true),
            arrayOf("longitude", "180.0001", true),
            arrayOf("longitude", "-181", true),
            arrayOf("longitude", "181", true),
            arrayOf("longitude", "NaN", true),
            arrayOf("longitude", "Infinity", true),
            arrayOf("longitude", "-Infinity", true),
            arrayOf("longitude", "abc", true),
            arrayOf("longitude", "", true),
            arrayOf("longitude", "   ", true)
        )
    }
}
