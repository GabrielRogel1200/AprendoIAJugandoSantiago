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

/** Pruebas de acciones que no alteran datos reales: formularios inválidos y navegación.
 * Se requiere el dispositivo Android y el permiso de ejecutar instrumentación.
 */
@RunWith(AndroidJUnit4::class)
class InteractionCoverageInstrumentedTest {
    private fun open(route: String): ActivityScenario<AppScreenActivity> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return ActivityScenario.launch(Intent(context, AppScreenActivity::class.java)
            .putExtra("screen", route).putExtra("userId", 0L))
    }

    private fun views(view: View): List<View> = buildList {
        add(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) addAll(views(view.getChildAt(i)))
    }

    private fun clickButton(route: String, label: String, check: (List<View>) -> Unit = {}) {
        open(route).use { scenario ->
            scenario.onActivity { activity ->
                val root = activity.window.decorView
                val found = views(root).filterIsInstance<Button>()
                    .firstOrNull { it.text.toString().contains(label, ignoreCase = true) }
                assertNotNull("No aparece botón '$label' en ruta '$route'", found)
                found!!.performClick()
                check(views(activity.window.decorView))
            }
        }
    }

    private fun textInputs(views: List<View>) = views.filterIsInstance<EditText>()
    private fun field(views: List<View>, hint: String): EditText = textInputs(views)
        .firstOrNull { it.hint?.toString()?.contains(hint, true) == true }
        ?: throw AssertionError("No hay campo '$hint'")

    @Test fun registroVacioActivaErrores() {
        clickButton("register", "Crear jugador") { v ->
        assertTrue(textInputs(v).any { it.error != null })
    }
    }

    @Test fun registroAliasInvalidoActivaError() {
        open("register").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "Nombre completo").setText("Nombre Prueba")
            field(v, "Alias").setText("x")
            field(v, "Correo").setText("persona@example.com")
            field(v, "Teléfono").setText("+56912345678")
            field(v, "Contraseña").setText("Contraseña123")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Crear jugador") }.performClick()
            assertNotNull(field(v, "Alias").error)
        }
    }
    }

    @Test fun registroCorreoIncorrectoActivaError() {
        open("register").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "Nombre completo").setText("Nombre Prueba")
            field(v, "Alias").setText("prueba_x")
            field(v, "Correo").setText("correo-sin-arroba")
            field(v, "Teléfono").setText("+56912345678")
            field(v, "Contraseña").setText("Contraseña123")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Crear jugador") }.performClick()
            assertNotNull(field(v, "Correo").error)
        }
    }
    }

    @Test fun registroContrasenaMuyCortaActivaError() {
        open("register").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "Nombre completo").setText("Nombre Prueba")
            field(v, "Alias").setText("prueba_x")
            field(v, "Correo").setText("persona@example.com")
            field(v, "Teléfono").setText("+56912345678")
            field(v, "Contraseña").setText("123")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Crear jugador") }.performClick()
            assertNotNull(field(v, "Contraseña").error)
        }
    }
    }

    @Test fun loginSinClaveMarcaError() {
        clickButton("login", "Ingresar") { v ->
        assertTrue(textInputs(v).any { it.error != null })
    }
    }

    @Test fun adminGuardarSinUbicacionNoCreaPunto() {
        clickButton("admin", "Guardar punto") { v ->
        assertTrue(v.filterIsInstance<TextView>().any { it.text.toString().contains("Crear punto turístico") })
    }
    }

    @Test fun contenidoCrearSinTituloMarcaError() {
        clickButton("content", "Crear lugar y generar QR") { v ->
        assertNotNull(field(v, "Nombre del nuevo lugar").error)
    }
    }

    @Test fun contenidoCrearTituloSinUbicacionNoGuarda() {
        open("content").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "Nombre del nuevo lugar").setText("Nuevo lugar de prueba")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Crear lugar y generar QR") }.performClick()
            assertTrue(v.filterIsInstance<TextView>().any { it.text.toString().contains("Gestión de contenidos") })
        }
    }
    }

    @Test fun contenidoCapsulaSinDatosMuestraErrores() {
        clickButton("content", "Guardar cápsula") { v ->
        assertTrue(textInputs(v).any { it.error != null })
    }
    }

    @Test fun contenidoCapsulaConUrlInvalidaMuestraError() {
        open("content").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "Título").setText("Cápsula de prueba")
            field(v, "Tema de IA").setText("Introducción a IA")
            field(v, "URL de video").setText("no-es-una-url")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Guardar cápsula") }.performClick()
            assertNotNull(field(v, "URL de video").error)
        }
    }
    }

    @Test fun escanerQrVacioNoRegistraDescubrimiento() {
        clickButton("scan", "Validar código de prueba") { v ->
        assertTrue(v.filterIsInstance<TextView>().any { it.text.toString().contains("Escáner QR") })
    }
    }

    @Test fun escanerCodigoDesconocidoNoRegistraPuntos() {
        open("scan").use { s ->
        s.onActivity { a ->
            val v = views(a.window.decorView)
            field(v, "TRISKEL-").setText("CODIGO-QUE-NO-EXISTE-TEST")
            v.filterIsInstance<Button>().first { it.text.toString().contains("Validar código de prueba") }.performClick()
            assertTrue(v.filterIsInstance<TextView>().any { it.text.toString().contains("Escáner QR") })
        }
    }
    }

    @Test fun administradorMuestraAccesoRemoto() {
        open("admin").use { s ->
        s.onActivity { a ->
            val buttons = views(a.window.decorView).filterIsInstance<Button>().map { it.text.toString() }
            assertTrue(buttons.any { it.contains("Spring Boot") })
        }
    }
    }

    @Test fun contenidoMuestraCrearQr() {
        open("content").use { s ->
        s.onActivity { a ->
            val buttons = views(a.window.decorView).filterIsInstance<Button>().map { it.text.toString() }
            assertTrue(buttons.any { it.contains("generar QR", ignoreCase = true) })
        }
    }
    }

    @Test fun pantallaRemotaMuestraConsultaGet() {
        open("remote").use { s ->
        s.onActivity { a ->
            val buttons = views(a.window.decorView).filterIsInstance<Button>().map { it.text.toString() }
            assertTrue(buttons.any { it.contains("Consultar lugares") })
        }
    }
    }

    @Test fun pantallaRemotaConservaCampoServidor() {
        open("remote").use { s ->
        s.onActivity { a ->
            val fields = textInputs(views(a.window.decorView))
            assertTrue(fields.any { it.hint?.toString()?.contains("Dirección del servidor") == true })
        }
    }
    }

}
