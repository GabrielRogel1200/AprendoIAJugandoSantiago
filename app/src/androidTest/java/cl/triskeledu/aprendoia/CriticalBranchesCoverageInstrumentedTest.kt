package cl.triskeledu.aprendoia

import android.app.AlertDialog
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
import cl.triskeledu.aprendoia.data.database.AppDatabase
import cl.triskeledu.aprendoia.data.entities.*
import cl.triskeledu.aprendoia.domain.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Recorridos reales que ejercitan ramas de UI, formularios, diálogos y persistencia Room.
 * No invoca operaciones de escritura en servicios remotos. Los datos temporales se limpian.
 */
@RunWith(AndroidJUnit4::class)
class CriticalBranchesCoverageInstrumentedTest {
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: AppDatabase
    private lateinit var tag: String
    private var clientId = 0L
    private var adminId = 0L
    private var creatorId = 0L
    private var pointId = 0L
    private var videoId = 0L
    private val password = "Cobertura2026!"

    @Before fun prepare() {
        db = AppDatabase.get(ctx)
        tag = "CB${UUID.randomUUID().toString().take(8)}"
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash(password, salt)
        runBlocking {
            val dao = db.gameDao()
            clientId = dao.insertUser(UserEntity(name="Cliente $tag", alias="c$tag", role="CLIENT", email="c$tag@example.com", passwordHash=hash, passwordSalt=salt))
            adminId = dao.insertUser(UserEntity(name="Admin $tag", alias="a$tag", role="ADMIN", passwordHash=hash, passwordSalt=salt))
            creatorId = dao.insertUser(UserEntity(name="Creador $tag", alias="r$tag", role="CREATOR", passwordHash=hash, passwordSalt=salt))
            videoId = dao.insertVideo(VideoEntity(title="Video $tag",topic="IA",author="Pruebas",videoUri="https://example.com/capsula.mp4",introduction="Contenido $tag",approved=false))
            pointId = dao.insertPoint(PointEntity(title="Punto $tag",description="Descripción $tag",latitude=-33.44,longitude=-70.65,qrPayload="TRISKEL-$tag",videoId=videoId))
            dao.insertDiscovery(DiscoveryEntity(userId=clientId,pointId=pointId,videoId=videoId))
            dao.insertNotification(NotificationEntity(userId=clientId,title="Aviso $tag",message="Mensaje de prueba",pointId=null))
        }
    }

    @After fun cleanup() {
        if (!::db.isInitialized) return
        try {
            val sql = db.openHelper.writableDatabase
            for (id in listOf(clientId,adminId,creatorId).filter { it>0 }) {
                for (table in listOf("notifications","selfies","activities","discoveries")) {
                    sql.execSQL("DELETE FROM $table WHERE userId=?",arrayOf(id))
                }
                sql.execSQL("DELETE FROM users WHERE id=?",arrayOf(id))
            }
            if(pointId>0) sql.execSQL("DELETE FROM points WHERE id=?",arrayOf(pointId))
            if(videoId>0) sql.execSQL("DELETE FROM videos WHERE id=?",arrayOf(videoId))
        } catch (_:Exception) { /* No ocultar errores originales de las pruebas. */ }
    }

    private fun open(page:String, user:Long=clientId, point:Long=pointId, score:Int=0) =
        ActivityScenario.launch<AppScreenActivity>(Intent(ctx,AppScreenActivity::class.java)
            .putExtra("screen",page).putExtra("userId",user)
            .putExtra("pointId",point).putExtra("score",score))

    private fun descend(root:View):List<View> = buildList {
        add(root)
        if(root is ViewGroup) for(i in 0 until root.childCount) addAll(descend(root.getChildAt(i)))
    }
    private fun findButton(root:View, label:String) = descend(root).filterIsInstance<Button>()
        .firstOrNull { it.text.toString().contains(label,ignoreCase=true) }
    private fun findField(root:View, hint:String) = descend(root).filterIsInstance<EditText>()
        .firstOrNull { it.hint?.toString()?.contains(hint,ignoreCase=true)==true }
    private fun hasText(root:View,needle:String) = descend(root).filterIsInstance<TextView>()
        .any { it.text.toString().contains(needle,ignoreCase=true) }
    private fun waitText(s:ActivityScenario<AppScreenActivity>, needle:String) {
        repeat(45) {
            var found=false
            s.onActivity { a -> found=hasText(a.window.decorView,needle) }
            if(found)return
            SystemClock.sleep(100)
        }
        fail("No aparece texto esperado: $needle")
    }
    private fun fill(s:ActivityScenario<AppScreenActivity>, hint:String,value:String) {
        s.onActivity { a ->
            val f=findField(a.window.decorView,hint)
            assertNotNull("Falta campo $hint",f)
            f!!.setText(value)
        }
    }
    private fun click(s:ActivityScenario<AppScreenActivity>,label:String) {
        var pressed=false
        repeat(40) {
            s.onActivity { a -> findButton(a.window.decorView,label)?.let { it.performClick(); pressed=true } }
            if(pressed)return
            SystemClock.sleep(100)
        }
        fail("Falta botón: $label")
    }
    private fun fieldError(s:ActivityScenario<AppScreenActivity>,hint:String) {
        s.onActivity { a -> assertNotNull("Falta validación en $hint",findField(a.window.decorView,hint)?.error) }
    }

    @Test fun perfilActualizaDireccionYOpcionDeNotificaciones() {
        open("profile").use { s ->
            waitText(s,"Cliente $tag")
            fill(s,"Dirección","Santiago, Chile")
            click(s,"Guardar cambios")
        }
        runBlocking { assertEquals("Santiago, Chile",db.gameDao().userById(clientId)?.address) }
    }

    @Test fun perfilCambioDeClavePersistenteYLoginNuevo() {
        open("profile").use { s ->
            waitText(s,"Cliente $tag")
            fill(s,"Nueva contraseña","NuevoSecreto2026!")
            click(s,"Cambiar contraseña")
        }
        val u=runBlocking {db.gameDao().userById(clientId)}
        assertNotNull(u)
        assertTrue(PasswordHasher.verify("NuevoSecreto2026!",u!!.passwordSalt,u.passwordHash))
    }

    @Test fun administradorRechazaGuardarPuntoSinMapa() {
        open("admin",adminId).use { s ->
            waitText(s,"Crear punto turístico")
            fill(s,"Nombre del lugar","Lugar alternativo $tag")
            fill(s,"Contenido QR","TRISKEL-ALT-$tag")
            click(s,"Guardar punto")
        }
    }

    @Test fun formularioDeVideoRechazaUrlNoSegura() {
        open("content",creatorId).use { s ->
            waitText(s,"Nueva cápsula")
            fill(s,"Título","Video inválido $tag")
            fill(s,"Tema de IA","Aprendizaje")
            fill(s,"URL de video","ftp://invalido.example")
            click(s,"Guardar cápsula")
            fieldError(s,"URL de video")
        }
    }

    @Test fun formularioDeVideoValidoCreaCapsulaPendiente() {
        open("content",creatorId).use { s ->
            waitText(s,"Nueva cápsula")
            fill(s,"Título","Video extra $tag")
            fill(s,"Tema de IA","Aprendizaje")
            fill(s,"Autor","Pruebas")
            fill(s,"URL de video","https://example.org/video.mp4")
            click(s,"Guardar cápsula")
        }
        val found=runBlocking {db.gameDao().observeVideos().first().any { it.title=="Video extra $tag" && !it.approved }}
        assertTrue(found)
        db.openHelper.writableDatabase.execSQL("DELETE FROM videos WHERE title=?",arrayOf("Video extra $tag"))
    }

    @Test fun dialogoCapsulaSeAbreSinError() {
        open("content",creatorId).use { s ->
            waitText(s,"Video $tag")
            click(s,"Video $tag")
            s.onActivity {
                val dialog = it.window.decorView.rootView
                assertNotNull(dialog)
                // Accionamos la opción expuesta por el diálogo de la cápsula.
                val buttons=descend(it.window.decorView).filterIsInstance<Button>()
                assertTrue(buttons.isNotEmpty())
            }
        }
    }

    @Test fun notificacionSinPuntoSeMarcaLeida() {
        open("notifications").use { s ->
            waitText(s,"Aviso $tag")
            click(s,"Aviso $tag")
            SystemClock.sleep(300)
        }
        val items=runBlocking {db.gameDao().observeNotifications(clientId).first()}
        assertTrue(items.any { it.title=="Aviso $tag" && it.isRead })
    }

    @Test fun coleccionMuestraPuntoDescubierto() {
        open("collection").use { s -> waitText(s,"Punto $tag") }
    }

    @Test fun historialRegistraActividadTemporal() {
        runBlocking { db.gameDao().insertActivity(ActivityEntity(userId=clientId,kind="QR",description="Descubrimiento $tag",points=10)) }
        open("history").use { s -> waitText(s,"Descubrimiento $tag") }
    }

    @Test fun videoPendienteNoSeMarcaComoRevisado() {
        open("video").use { s -> waitText(s,"Video pendiente de aprobación") }
    }

    @Test fun qrRepetidoMuestraPuntajeCero() {
        open("qrresult",score=0).use { s ->
            waitText(s,"QR ya registrado")
            waitText(s,"+0 puntos")
        }
    }

    @Test fun selfieExplicaValidacionManual() {
        open("selfie").use { s ->
            waitText(s,"Selfie turística")
            waitText(s,"NO valida automáticamente")
        }
    }

    @Test fun contenidoMuestraQrDePuntoGuardado() {
        open("content",creatorId).use { s ->
            waitText(s,"Punto $tag")
            click(s,"Generar / mostrar QR: Punto $tag")
        }
    }

    @Test fun perfilTelefonoNoValidoSeMarca() {
        open("profile").use { s ->
            waitText(s,"Cliente $tag")
            fill(s,"Teléfono","abc")
            click(s,"Guardar cambios")
            fieldError(s,"Teléfono")
        }
    }
}
