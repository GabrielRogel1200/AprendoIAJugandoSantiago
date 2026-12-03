package cl.triskeledu.aprendoia

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.triskeledu.aprendoia.data.remote.BackendRepository
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException

/** Pruebas ejecutadas en el teléfono, usando un servidor de PRUEBA controlado.
 * No modifican ni dependen de los datos reales del backend.
 */
@RunWith(AndroidJUnit4::class)
class BackendInstrumentedTest {
    private lateinit var mockServer: MockWebServer
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var previousUrl: String

    @Before fun setUp() {
        previousUrl = BackendRepository.savedUrl(context)
        mockServer = MockWebServer()
        mockServer.start()
        BackendRepository.saveUrl(context, mockServer.url("/").toString())
    }

    @After fun tearDown() {
        BackendRepository.saveUrl(context, previousUrl)
        mockServer.shutdown()
    }

    @Test fun serverUnavailableReturnsErrorNotFakePoints() = runBlocking {
        mockServer.enqueue(MockResponse().setResponseCode(503).setBody("Servicio no disponible"))
        try {
            BackendRepository(context).listPoints()
            fail("Un error HTTP 503 no puede convertirse en datos ficticios")
        } catch (e: HttpException) {
            assertEquals(503, e.code())
        }
        assertEquals("/api/v1/points", mockServer.takeRequest().path)
    }

    @Test fun emptyListMeansRealEmptyResponse() = runBlocking {
        mockServer.enqueue(MockResponse().setResponseCode(200)
            .setHeader("Content-Type", "application/json").setBody("[]"))
        assertTrue(BackendRepository(context).listPoints().isEmpty())
    }

    @Test fun getsActualResponseFromMockServer() = runBlocking {
        mockServer.enqueue(MockResponse().setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody("""[{"id":10,"title":"Lugar de prueba","description":"Prueba", "latitude":-33.4,"longitude":-70.6,"qrPayload":"TEST-10","points":10}]"""))
        val result = BackendRepository(context).listPoints()
        assertEquals(1, result.size)
        assertEquals("Lugar de prueba", result[0].title)
        assertEquals("TEST-10", result[0].qrPayload)
    }
}
