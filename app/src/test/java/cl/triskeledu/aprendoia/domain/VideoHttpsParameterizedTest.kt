package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Verifica la regla implementada: exigir prefijo HTTPS (no valida URL completa). */
@RunWith(Parameterized::class)
class VideoHttpsParameterizedTest(private val uri: String, private val shouldReject: Boolean) {
    @Test fun checksHttpsRequirement() {
        val errors = FormValidators.video("Video turístico", "Educación", uri)
        assertEquals("URI=$uri", shouldReject, errors.containsKey("uri"))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "URI {0} rechaza={1}")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("https://example.org", false),
            arrayOf("HTTPS://example.org", false),
            arrayOf("hTtPs://example.org", false),
            arrayOf(" https://example.org ", false),
            arrayOf("https://", false),
            arrayOf("https://localhost", false),
            arrayOf("https://ejemplo.cl/video?id=1", false),
            arrayOf("http://example.org", true),
            arrayOf("ftp://example.org", true),
            arrayOf("file:///tmp/file", true),
            arrayOf("example.org", true),
            arrayOf("", true),
            arrayOf(" ", true),
            arrayOf("javascript:alert(1)", true),
            arrayOf("www.example.org", true),
            arrayOf("httpS:/example.org", true),
            arrayOf("://example.org", true)
        )
    }
}
