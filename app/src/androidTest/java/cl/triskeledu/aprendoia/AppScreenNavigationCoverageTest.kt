package cl.triskeledu.aprendoia

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** UI instrumentada: prueba las pantallas reales sin persistir datos nuevos.
 * Las interacciones de registro se limitan a entradas inválidas.
 */
@RunWith(AndroidJUnit4::class)
class AppScreenNavigationCoverageTest {
    private fun screen(route: String, userId: Long = 0L, pointId: Long = 0L, score: Int = 0): ActivityScenario<AppScreenActivity> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(context, AppScreenActivity::class.java)
            .putExtra("screen", route)
            .putExtra("userId", userId)
            .putExtra("pointId", pointId)
            .putExtra("score", score)
        return ActivityScenario.launch(intent)
    }

    private fun allViews(root: View): List<View> =
        listOf(root) + if (root is ViewGroup) (0 until root.childCount).flatMap { allViews(root.getChildAt(it)) } else emptyList()

    private fun assertText(route: String, expected: String, score: Int = 0) {
        screen(route, score = score).use { scenario ->
            scenario.onActivity { activity ->
                val texts = allViews(activity.window.decorView).filterIsInstance<TextView>()
                    .map { it.text.toString() }
                assertTrue("La pantalla '$route' no muestra '$expected'. Textos: $texts",
                    texts.any { it.contains(expected, ignoreCase = true) })
            }
        }
    }

    private fun assertButton(route: String, label: String) {
        screen(route).use { scenario ->
            scenario.onActivity { activity ->
                val labels = allViews(activity.window.decorView).filterIsInstance<Button>()
                    .map { it.text.toString() }
                assertTrue("No aparece botón '$label' en '$route': $labels",
                    labels.any { it.contains(label, ignoreCase = true) })
            }
        }
    }

    @Test fun registroMuestraFormulario() = assertText("register", "Crear nuevo jugador")
    @Test fun registroMuestraCrearJugador() = assertButton("register", "Crear jugador")
    @Test fun loginMuestraPantalla() = assertText("login", "Iniciar sesión")
    @Test fun loginMuestraIngresar() = assertButton("login", "Ingresar")
    @Test fun escanerMuestraTitulo() = assertText("scan", "Escáner QR")
    @Test fun escanerMuestraEntradaManual() = assertButton("scan", "Validar código de prueba")
    @Test fun resultadoQrRepetidoSinPuntos() = assertText("qrresult", "QR ya registrado", score = 0)
    @Test fun resultadoQrNuevoConPuntos() = assertText("qrresult", "+10 puntos", score = 10)
    @Test fun selfieMuestraAvisoDeValidacion() = assertText("selfie", "Selfie turística")
    @Test fun selfieMuestraBotonCamara() = assertButton("selfie", "Abrir cámara")
    @Test fun detallePuntoMuestraTitulo() = assertText("point", "Detalle del punto")
    @Test fun videoMuestraTitulo() = assertText("video", "Video educativo")
    @Test fun coleccionMuestraTitulo() = assertText("collection", "Mi colección")
    @Test fun progresoMuestraTitulo() = assertText("progress", "Mi puntaje y progreso")
    @Test fun historialMuestraTitulo() = assertText("history", "Historial de actividades")
    @Test fun notificacionesMuestraTitulo() = assertText("notifications", "Notificaciones")
    @Test fun administradorMuestraPanel() = assertText("admin", "Panel Administrador")
    @Test fun administradorMuestraGestionBackend() = assertButton("admin", "Gestionar lugares en Spring Boot")
    @Test fun creadorMuestraPanel() = assertText("content", "Gestión de contenidos")
    @Test fun creadorMuestraGuardarCapsula() = assertButton("content", "Guardar cápsula")
    @Test fun remotoMuestraTitulo() = assertText("remote", "Lugares en el servidor")
    @Test fun remotoMuestraBotonConsultar() = assertButton("remote", "Consultar lugares")
    @Test fun climaMuestraTitulo() = assertText("weather", "Clima de Santiago")
    @Test fun climaMuestraActualizar() = assertButton("weather", "Actualizar clima")

    @Test fun registroVacioMarcaErroresSinCrearCuenta() {
        screen("register").use { scenario ->
            scenario.onActivity { activity ->
                val views = allViews(activity.window.decorView)
                val button = views.filterIsInstance<Button>().first { it.text.toString() == "Crear jugador" }
                button.performClick()
                val fields = allViews(activity.window.decorView).filterIsInstance<EditText>()
                assertTrue("El formulario vacío debe mostrar validaciones", fields.any { it.error != null })
            }
        }
    }

    @Test fun loginVacioSolicitaContrasena() {
        screen("login").use { scenario ->
            scenario.onActivity { activity ->
                val views = allViews(activity.window.decorView)
                val button = views.filterIsInstance<Button>().first { it.text.toString() == "Ingresar" }
                button.performClick()
                val password = allViews(activity.window.decorView).filterIsInstance<EditText>().first()
                assertNotNull("El acceso sin contraseña debe mostrar error", password.error)
            }
        }
    }
}
