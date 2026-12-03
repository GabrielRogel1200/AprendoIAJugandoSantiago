package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Valida todos los errores de título, tema y prefijo HTTPS en una operación. */
@RunWith(Parameterized::class)
class VideoCombinedValidationEP4Test(
    private val title: String, private val topic: String,
    private val uri: String, private val rejectedFields: Set<String>
) {
    @Test fun verifyVideoErrorsTogether() {
        assertEquals(rejectedFields, FormValidators.video(title, topic, uri).keys)
    }
    companion object {
        @JvmStatic @Parameterized.Parameters(name = "Vídeo combinado [{index}]")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("Video", "Turismo", "https://example.org", emptySet<String>()),
            arrayOf("Video", "Turismo", "HTTPS://example.org", emptySet<String>()),
            arrayOf("Video", "Turismo", " https://example.org ", emptySet<String>()),
            arrayOf("", "Turismo", "https://example.org", setOf("title")),
            arrayOf("   ", "Turismo", "https://example.org", setOf("title")),
            arrayOf("Video", "", "https://example.org", setOf("topic")),
            arrayOf("Video", "  ", "https://example.org", setOf("topic")),
            arrayOf("Video", "Turismo", "http://example.org", setOf("uri")),
            arrayOf("Video", "Turismo", "example.org", setOf("uri")),
            arrayOf("Video", "Turismo", "", setOf("uri")),
            arrayOf("", "", "https://example.org", setOf("title", "topic")),
            arrayOf("", "Turismo", "http://example.org", setOf("title", "uri")),
            arrayOf("Video", "", "http://example.org", setOf("topic", "uri")),
            arrayOf("", "", "http://example.org", setOf("title", "topic", "uri")),
            arrayOf("    ", "    ", "  ", setOf("title", "topic", "uri"))
        )
    }
}
