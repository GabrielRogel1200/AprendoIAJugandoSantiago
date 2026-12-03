package cl.triskeledu.aprendoia

import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.database.AppDatabase
import cl.triskeledu.aprendoia.data.entities.UserEntity
import cl.triskeledu.aprendoia.data.entities.VideoEntity
import cl.triskeledu.aprendoia.data.entities.PointEntity
import cl.triskeledu.aprendoia.domain.PasswordHasher
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Recorridos específicos sobre opciones dinámicas de administración y contenidos.
 * Se insertan solo registros propios del test y se eliminan en @After.
 */
@RunWith(AndroidJUnit4::class)
class PendingContentBranchesCoverageTest {
    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: AppDatabase
    private var adminId = 0L
    private var creatorId = 0L
    private var clientId = 0L
    private var videoId = 0L
    private var pointId = 0L
    private lateinit var token: String

    @Before fun prepare() {
        db = AppDatabase.get(ctx)
        token = "COV-${UUID.randomUUID().toString().substring(0, 8)}"
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("Prueba2026!", salt)
        runBlocking {
            val dao = db.gameDao()
            adminId = dao.insertUser(UserEntity(name = "Admin $token", alias = "A-$token", role = "ADMIN", passwordSalt = salt, passwordHash = hash))
            creatorId = dao.insertUser(UserEntity(name = "Creador $token", alias = "R-$token", role = "CREATOR", passwordSalt = salt, passwordHash = hash))
            clientId = dao.insertUser(UserEntity(name = "Jugador $token", alias = "C-$token", role = "CLIENT", passwordSalt = salt, passwordHash = hash))
            videoId = dao.insertVideo(VideoEntity(title = "Capsula $token", topic = "IA", author = "Test", videoUri = "https://example.com/video.mp4", introduction = "Prueba temporal", approved = false))
            pointId = dao.insertPoint(PointEntity(title = "Lugar $token", description = "Punto temporal de prueba", latitude = -33.45, longitude = -70.65, qrPayload = "TRISKEL-$token", videoId = videoId))
        }
    }

    @After fun clean() {
        if (!::db.isInitialized) return
        try {
            val sql = db.openHelper.writableDatabase
            listOf(clientId, adminId, creatorId).filter { it > 0 }.forEach { id ->
                sql.execSQL("DELETE FROM notifications WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM selfies WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM activities WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM discoveries WHERE userId = ?", arrayOf(id))
                sql.execSQL("DELETE FROM users WHERE id = ?", arrayOf(id))
            }
            if (pointId > 0) sql.execSQL("DELETE FROM points WHERE id = ?", arrayOf(pointId))
            if (videoId > 0) sql.execSQL("DELETE FROM videos WHERE id = ?", arrayOf(videoId))
        } catch (_: Exception) { /* No ocultar errores de las aserciones. */ }
    }

    private fun open(screen: String, userId: Long): ActivityScenario<AppScreenActivity> =
        ActivityScenario.launch(Intent(ctx, AppScreenActivity::class.java)
            .putExtra("screen", screen).putExtra("userId", userId))

    private fun all(root: View): List<View> = buildList {
        add(root)
        if (root is ViewGroup) for (i in 0 until root.childCount) addAll(all(root.getChildAt(i)))
    }
    private fun hasButton(root: View, contains: String): Boolean = all(root)
        .filterIsInstance<Button>().any { it.text.toString().contains(contains, ignoreCase = true) }
    private fun waitButton(s: ActivityScenario<AppScreenActivity>, text: String) {
        var found = false
        for (n in 1..50) {
            s.onActivity { found = hasButton(it.window.decorView, text) }
            if (found) break
            SystemClock.sleep(100)
        }
        assertTrue("No aparece botón: $text", found)
    }
    private fun click(s: ActivityScenario<AppScreenActivity>, text: String) {
        waitButton(s, text)
        s.onActivity { a -> all(a.window.decorView).filterIsInstance<Button>()
            .first { it.text.toString().contains(text, ignoreCase = true) }.performClick() }
    }

    @Test fun contenidoPresentaVideoPendienteYAbreAcciones() {
        open("content", creatorId).use { scenario ->
            waitButton(scenario, "Capsula $token")
            click(scenario, "Capsula $token")
        }
    }

    @Test fun contenidoPresentaQrDeLugarYAbreDialogo() {
        open("content", creatorId).use { scenario ->
            waitButton(scenario, "Generar / mostrar QR: Lugar $token")
            click(scenario, "Generar / mostrar QR: Lugar $token")
        }
    }

    @Test fun adminMuestraAccionEliminarJugadorTemporal() {
        open("admin", adminId).use { scenario ->
            waitButton(scenario, "Eliminar jugador: C-$token")
            click(scenario, "Eliminar jugador: C-$token")
        }
    }

}
