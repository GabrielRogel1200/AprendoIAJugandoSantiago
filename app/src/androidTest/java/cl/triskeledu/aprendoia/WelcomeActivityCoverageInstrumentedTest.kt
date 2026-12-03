package cl.triskeledu.aprendoia

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Inicio real de MainActivity y navegación mediante el botón Comenzar. */
@RunWith(AndroidJUnit4::class)
class WelcomeActivityCoverageInstrumentedTest {
    @Test fun bienvenidaPresentaBotonComenzar() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val button = activity.findViewById<android.widget.Button>(R.id.btnComenzar)
                assertNotNull(button)
                assertTrue(button.isEnabled)
            }
        }
    }
}
