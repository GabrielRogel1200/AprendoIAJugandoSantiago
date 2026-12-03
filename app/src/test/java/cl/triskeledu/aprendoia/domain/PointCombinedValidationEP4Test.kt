package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Combina entradas válidas y errores simultáneos sin depender de Android SDK. */
@RunWith(Parameterized::class)
class PointCombinedValidationEP4Test(
    private val title: String, private val lat: String, private val lon: String,
    private val qr: String, private val rejectedFields: Set<String>
) {
    @Test fun checkAllPointFieldsTogether() {
        val actual = FormValidators.point(title, lat, lon, qr).keys
        assertEquals(rejectedFields, actual)
    }
    companion object {
        @JvmStatic @Parameterized.Parameters(name = "Punto combinado [{index}]")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("Santiago", "-33.44", "-70.66", "QR-01", emptySet<String>()),
            arrayOf("Lugar", "-90", "-180", "QR-02", emptySet<String>()),
            arrayOf("Lugar", "90", "180", "QR-03", emptySet<String>()),
            arrayOf("L", "0", "0", "Q", emptySet<String>()),
            arrayOf("  Lugar  ", "12.5", "-22.5", "  QR  ", emptySet<String>()),
            arrayOf("", "-33", "-70", "QR", setOf("title")),
            arrayOf("   ", "-33", "-70", "QR", setOf("title")),
            arrayOf("Lugar", "", "-70", "QR", setOf("latitude")),
            arrayOf("Lugar", "abc", "-70", "QR", setOf("latitude")),
            arrayOf("Lugar", "90.01", "-70", "QR", setOf("latitude")),
            arrayOf("Lugar", "-90.01", "-70", "QR", setOf("latitude")),
            arrayOf("Lugar", "-33", "", "QR", setOf("longitude")),
            arrayOf("Lugar", "-33", "abc", "QR", setOf("longitude")),
            arrayOf("Lugar", "-33", "180.01", "QR", setOf("longitude")),
            arrayOf("Lugar", "-33", "-180.01", "QR", setOf("longitude")),
            arrayOf("Lugar", "-33", "-70", "", setOf("qr")),
            arrayOf("Lugar", "-33", "-70", "   ", setOf("qr")),
            arrayOf("", "abc", "-70", "QR", setOf("title", "latitude")),
            arrayOf("Lugar", "abc", "abc", "QR", setOf("latitude", "longitude")),
            arrayOf("Lugar", "-33", "abc", "", setOf("longitude", "qr")),
            arrayOf("", "-33", "-70", "", setOf("title", "qr")),
            arrayOf("", "abc", "abc", "QR", setOf("title", "latitude", "longitude")),
            arrayOf("Lugar", "abc", "abc", "", setOf("latitude", "longitude", "qr")),
            arrayOf("", "abc", "abc", "", setOf("title", "latitude", "longitude", "qr"))
        )
    }
}
