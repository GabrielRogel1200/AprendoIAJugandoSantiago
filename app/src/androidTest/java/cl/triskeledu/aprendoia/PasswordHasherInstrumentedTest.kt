package cl.triskeledu.aprendoia

import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.triskeledu.aprendoia.domain.PasswordHasher
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PasswordHasherInstrumentedTest {
    @Test fun validPasswordVerifies() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("ClaveDePrueba2026", salt)
        assertTrue(PasswordHasher.verify("ClaveDePrueba2026", salt, hash))
    }

    @Test fun wrongPasswordFails() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("ClaveDePrueba2026", salt)
        assertFalse(PasswordHasher.verify("ClaveIncorrecta", salt, hash))
    }

    @Test fun emptyPasswordFailsWithoutCrash() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("ClaveDePrueba2026", salt)
        assertFalse(PasswordHasher.verify("", salt, hash))
        assertFalse(PasswordHasher.verify("   ", salt, hash))
    }

    @Test fun malformedHashFailsWithoutCrash() {
        assertFalse(PasswordHasher.verify("texto", "no-es-base64", "hash-invalido"))
    }
}
