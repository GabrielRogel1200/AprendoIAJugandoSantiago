package cl.triskeledu.aprendoia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Fronteras del largo mínimo del nombre, incluidas tildes y espacios. */
@RunWith(Parameterized::class)
class ProfileBoundaryValidationEP4Test(private val name: String, private val invalid: Boolean) {
    @Test fun profileNameBoundary() {
        assertEquals(invalid, FormValidators.profile(name, "", "").containsKey("name"))
    }
    companion object {
        @JvmStatic @Parameterized.Parameters(name = "Perfil [{index}] {0}")
        fun cases(): Collection<Array<Any>> = listOf(
            arrayOf("", true),
            arrayOf(" ", true),
            arrayOf("  ", true),
            arrayOf("\t", true),
            arrayOf("\n", true),
            arrayOf("A", true),
            arrayOf(" A ", true),
            arrayOf("Á", true),
            arrayOf("a", true),
            arrayOf("AB", false),
            arrayOf(" A B ", false),
            arrayOf("Ana", false),
            arrayOf("José", false),
            arrayOf("María José", false),
            arrayOf("  Lucas  ", false)
        )
    }
}
