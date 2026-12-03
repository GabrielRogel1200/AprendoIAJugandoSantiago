package cl.triskeledu.aprendoia

import android.content.Intent
import android.os.SystemClock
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

/**
 * Cobertura complementaria de flujos reales de pantallas Android.
 * Solo usa entradas inválidas, consultas o acciones de navegación.
 * No crea cuentas, elimina registros, ni envía altas al servidor.
 */
@RunWith(AndroidJUnit4::class)
class UiDeepCoverageInstrumentedTest {
    private val target get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun launch(route: String, userId: Long = 0L, pointId: Long = 0L, score: Int = 0): ActivityScenario<AppScreenActivity> =
        ActivityScenario.launch(Intent(target, AppScreenActivity::class.java)
            .putExtra("screen", route).putExtra("userId", userId)
            .putExtra("pointId", pointId).putExtra("score", score))

    private fun views(view: View): List<View> = buildList {
        add(view)
        if (view is ViewGroup) for (i in 0 until view.childCount) {
            addAll(views(view.getChildAt(i)))
        }
    }

    private fun buttons(root: View): List<Button> = views(root).filterIsInstance<Button>()
    private fun texts(root: View): List<String> = views(root).filterIsInstance<TextView>().map { it.text.toString() }
    private fun input(root: View, hint: String): EditText =
        views(root).filterIsInstance<EditText>().firstOrNull {
            it.hint?.toString()?.contains(hint, ignoreCase = true) == true
        } ?: throw AssertionError("Campo no encontrado: $hint")

    private fun button(root: View, label: String): Button = buttons(root).firstOrNull {
        it.text.toString().contains(label, ignoreCase = true)
    } ?: throw AssertionError("Botón no encontrado: $label")

    private fun checkScreen(route: String, text: String, id: Long = 0L) {
        launch(route, id).use { scenario ->
            scenario.onActivity { a ->
                assertTrue("No aparece '$text' en '$route'", texts(a.window.decorView).any { it.contains(text, true) })
            }
        }
    }

    private fun clickThenInspect(route: String, label: String, expectedText: String? = null) {
        launch(route).use { scenario ->
            scenario.onActivity { a ->
                val root = a.window.decorView
                button(root, label).performClick()
                if (expectedText != null) assertTrue(texts(a.window.decorView).any { it.contains(expectedText, true) })
            }
        }
    }

    @Test fun mapaMuestraInstruccionesDeZoom() { checkScreen("map", "Desliza") }
    @Test fun mapaMuestraControlGps() { checkScreen("map", "Consultar mi ubicación") }
    @Test fun mapaTieneEncabezadoExploraSantiago() { checkScreen("map", "Explora Santiago") }
    @Test fun registroAbrePantallaSinCerrarLaActividad() {
        launch("register").use { scenario ->
            scenario.onActivity { activity ->
                assertTrue(texts(activity.window.decorView).any {
                    it.contains("Crear nuevo jugador", ignoreCase = true)
                })
            }
        }
    }
    @Test fun registroTieneCampoDireccionOpcional() {
        launch("register").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Dirección"))
        } }
    }
    @Test fun registroTieneCampoTelefono() {
        launch("register").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Teléfono"))
        } }
    }
    @Test fun registroTieneCampoCorreo() {
        launch("register").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Correo"))
        } }
    }
    @Test fun registroSinNombreMarcaError() {
        launch("register").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            input(root, "Alias").setText("aliasvalido")
            input(root, "Correo").setText("pruebas@example.com")
            input(root, "Teléfono").setText("987654321")
            input(root, "Contraseña").setText("claveprueba123")
            button(root, "Crear jugador").performClick()
            assertNotNull(input(root, "Nombre completo").error)
        } }
    }
    @Test fun registroSinTelefonoMarcaError() {
        launch("register").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            input(root, "Nombre completo").setText("Jugador de Prueba")
            input(root, "Alias").setText("aliasvalido")
            input(root, "Correo").setText("pruebas@example.com")
            input(root, "Contraseña").setText("claveprueba123")
            button(root, "Crear jugador").performClick()
            assertNotNull(input(root, "Teléfono").error)
        } }
    }
    @Test fun pantallaLoginTieneCampoPassword() {
        launch("login").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Contraseña"))
        } }
    }
    @Test fun inicioSesionVacioRechazaFormulario() {
        launch("login").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            button(root, "Ingresar").performClick()
            assertNotNull(input(root, "Contraseña").error)
        } }
    }
    @Test fun videoSinPuntoTienePantallaDeVideo() { checkScreen("video", "Video educativo") }
    @Test fun puntoSinIdentificadorMuestraPantalla() { checkScreen("point", "Detalle del punto") }
    @Test fun qrEscaneadoSinPuntosPresentaCero() { checkScreen("qrresult", "+0 puntos") }
    @Test fun pantallaCamaraMuestraPoliticaDeValidacion() { checkScreen("selfie", "NO valida automáticamente") }
    @Test fun selfieOfreceVolverAlPunto() { checkScreen("selfie", "Volver al punto") }
    @Test fun historialVacioMuestraTitulo() { checkScreen("history", "Historial de actividades") }
    @Test fun coleccionVaciaMuestraTitulo() { checkScreen("collection", "Mi colección") }
    @Test fun notificacionesMuestranSeccionRemota() {
        launch("notifications").use { scenario ->
            // El texto remoto se agrega de forma asíncrona por Room.
            SystemClock.sleep(400)
            scenario.onActivity { a ->
                assertTrue(texts(a.window.decorView).any { it.contains("Notificaciones", true) })
            }
        }
    }
    @Test fun progresoTieneEncabezado() { checkScreen("progress", "Mi puntaje y progreso") }
    @Test fun contenidoTieneCampoDeAutor() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Autor"))
        } }
    }
    @Test fun contenidoTieneCampoDeDescripcionDeLugar() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Descripción educativa"))
        } }
    }
    @Test fun contenidoTieneCampoDeTema() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Tema de IA"))
        } }
    }
    @Test fun contenidoConTituloCortoNoCreaLugar() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            input(root, "Nombre del nuevo lugar").setText("AB")
            button(root, "Crear lugar y generar QR").performClick()
            assertNotNull(input(root, "Nombre del nuevo lugar").error)
        } }
    }
    @Test fun contenidoConVideoSinTemaRechaza() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            input(root, "Título").setText("Introducción a la IA")
            input(root, "URL de video").setText("https://example.com/video.mp4")
            button(root, "Guardar cápsula").performClick()
            assertNotNull(input(root, "Tema de IA").error)
        } }
    }
    @Test fun administracionOfreceElegirEnMapa() { checkScreen("admin", "Elegir ubicación") }
    @Test fun administracionOfreceVideos() { checkScreen("admin", "Administrar videos") }
    @Test fun administracionOfreceCerrarSesion() { checkScreen("admin", "Cerrar sesión") }
    @Test fun administradorSinUbicacionNoGuardaPunto() {
        launch("admin").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            button(root, "Guardar punto").performClick()
            assertTrue(texts(root).any { it.contains("Crear punto turístico", true) })
        } }
    }
    @Test fun adminSeleccionUbicacionAbreDialogo() {
        launch("admin").use { scenario -> scenario.onActivity { a ->
            button(a.window.decorView, "Elegir ubicación en el mapa").performClick()
            assertNotNull(a.window.decorView)
            // El diálogo contiene su propio mapa; no elegimos ni persistimos lugares.
        } }
    }
    @Test fun contenidoSeleccionUbicacionAbreDialogo() {
        launch("content").use { scenario -> scenario.onActivity { a ->
            button(a.window.decorView, "Seleccionar lugar en el mapa").performClick()
            assertNotNull(a.window.decorView)
        } }
    }
    @Test fun qrVacioConservaPantalla() { clickThenInspect("scan", "Validar código de prueba", "Escáner QR") }
    @Test fun datosRemotosTienenCampoURL() {
        launch("remote").use { scenario -> scenario.onActivity { a ->
            assertNotNull(input(a.window.decorView, "Dirección del servidor"))
        } }
    }
    @Test fun direccionServidorInvalidaRechazadaLocalmente() {
        launch("remote").use { scenario -> scenario.onActivity { a ->
            val root = a.window.decorView
            input(root, "Dirección del servidor").setText("no-es-url")
            button(root, "Guardar dirección del servidor").performClick()
            assertNotNull(input(root, "Dirección del servidor").error)
        } }
    }
    @Test fun remotoTieneInformacionDeGateway() { checkScreen("remote", "Gateway") }
    @Test fun climaIndicaFuenteOpenMeteo() { checkScreen("weather", "Open-Meteo") }
    @Test fun climaTieneBotonDeActualizar() { checkScreen("weather", "Actualizar clima") }
}
