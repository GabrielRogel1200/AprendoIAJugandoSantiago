package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** El email y teléfono vacíos evitan usar android.util.Patterns en pruebas JVM. */
@RunWith(Parameterized::class)
class ProfileNameParameterizedTest(private val name: String, private val shouldReject: Boolean) {
    @Test fun validatesProfileName() {
        val errors = FormValidators.profile(name, "", "")
        assertEquals("Nombre=$name", shouldReject, errors.containsKey("name"))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "Nombre {0} rechaza={1}")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("", true),
            arrayOf(" ", true),
            arrayOf("A", true),
            arrayOf(" A ", true),
            arrayOf("AB", false),
            arrayOf(" A B ", false),
            arrayOf("María", false),
            arrayOf("A.", false),
            arrayOf("  Pe  ", false)
        )
    }
}
