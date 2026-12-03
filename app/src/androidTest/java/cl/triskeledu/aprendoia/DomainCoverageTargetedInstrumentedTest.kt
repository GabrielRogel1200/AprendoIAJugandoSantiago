package cl.triskeledu.aprendoia

import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.triskeledu.aprendoia.domain.AuthValidator
import cl.triskeledu.aprendoia.domain.FormValidators
import cl.triskeledu.aprendoia.domain.WeatherDescription
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Estas rutas se incluyen en el informe connectedAndroidTest, a diferencia de src/test. */
@RunWith(AndroidJUnit4::class)
class DomainCoverageTargetedInstrumentedTest {
    @Test fun codigosMeteorologicosWmoConocidos() {
        val casos = mapOf(
            0 to "Despejado", 1 to "Mayormente despejado", 2 to "Mayormente despejado",
            3 to "Nublado", 45 to "Niebla", 48 to "Niebla",
            51 to "Llovizna", 53 to "Llovizna", 55 to "Llovizna", 56 to "Llovizna", 57 to "Llovizna",
            61 to "Lluvia", 63 to "Lluvia", 65 to "Lluvia", 66 to "Lluvia", 67 to "Lluvia",
            71 to "Nieve", 73 to "Nieve", 75 to "Nieve", 77 to "Nieve",
            80 to "Chubascos", 81 to "Chubascos", 82 to "Chubascos",
            85 to "Chubascos de nieve", 86 to "Chubascos de nieve",
            95 to "Tormenta", 96 to "Tormenta", 99 to "Tormenta")
        casos.forEach { (codigo, descripcion) ->
            assertEquals("Codigo WMO $codigo", descripcion, WeatherDescription.fromCode(codigo))
        }
        assertEquals("Condiciones no disponibles", WeatherDescription.fromCode(null))
        assertEquals("Condiciones no disponibles", WeatherDescription.fromCode(-1))
        assertEquals("Condiciones no disponibles", WeatherDescription.fromCode(999))
    }

    @Test fun perfilValidaCadaCampoYCombinaciones() {
        assertTrue(FormValidators.profile("Usuario Valido", "usuario@example.com", "+56912345678").isEmpty())
        val all = FormValidators.profile(" ", "no-es-correo", "abc")
        assertEquals(setOf("name", "email", "phone"), all.keys)
        assertTrue(FormValidators.profile("Ab", "", "").isEmpty())
        assertTrue(FormValidators.profile(" Ab ", " prueba@example.com ", " 912345678 ").isEmpty())
        for (phone in listOf("1234567", "1234567890123456", "1-2-3", "++12345678")) {
            assertTrue(FormValidators.profile("Valido", "", phone).containsKey("phone"))
        }
    }

    @Test fun puntosValidaLatitudLongitudTituloQr() {
        assertTrue(FormValidators.point("Plaza", "-33.45", "-70.66", "QR-1").isEmpty())
        assertEquals(setOf("title", "latitude", "longitude", "qr"),
            FormValidators.point("", "abc", "181", "").keys)
        assertTrue(FormValidators.point("Lugar", "-90", "-180", "Q").isEmpty())
        assertTrue(FormValidators.point("Lugar", "90", "180", "Q").isEmpty())
        for ((lat,lon) in listOf("91" to "0", "-91" to "0", "0" to "181", "0" to "-181", "" to "")) {
            assertTrue(FormValidators.point("Lugar",lat,lon,"qr").isNotEmpty())
        }
    }

    @Test fun videosValidanTituloTemaYHttps() {
        assertTrue(FormValidators.video("Titulo", "Inteligencia artificial", "https://example.com/video").isEmpty())
        assertTrue(FormValidators.video("Titulo", "IA", "HTTPS://EXAMPLE.COM").isEmpty())
        assertEquals(setOf("title", "topic", "uri"), FormValidators.video("", "", "http://example.com").keys)
        assertEquals(setOf("uri"), FormValidators.video("Titulo", "Tema", "archivo.mp4").keys)
    }

    @Test fun registroEvaluaTodosLosCamposYFronteras() {
        assertTrue(AuthValidator.validate("Valido","user123","user@example.com","912345678","password123").isEmpty())
        val invalid = AuthValidator.validate(" ", "a", "mal", "abc", "123")
        assertEquals(setOf("name", "alias", "email", "phone", "password"), invalid.keys)
        assertTrue(AuthValidator.validate("Valido","abc","user@example.com","+56912345678","12345678").isEmpty())
        assertTrue(AuthValidator.validate("Valido","con espacios","user@example.com","912345678","12345678").containsKey("alias"))
        assertTrue(AuthValidator.validate("Valido","a".repeat(21),"user@example.com","912345678","12345678").containsKey("alias"))
    }
}
