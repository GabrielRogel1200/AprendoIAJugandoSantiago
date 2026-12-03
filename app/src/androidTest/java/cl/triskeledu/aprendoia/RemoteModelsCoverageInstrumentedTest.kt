package cl.triskeledu.aprendoia

import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.triskeledu.aprendoia.data.remote.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Comprueba los modelos reales usados al serializar respuestas HTTP. */
@RunWith(AndroidJUnit4::class)
class RemoteModelsCoverageInstrumentedTest {
    @Test fun modeloDePuntoConservaDatosYPermiteCopias() {
        val original = ServerPoint(1,"Plaza", "Patrimonio",-33.4,-70.6,"QR",10)
        assertEquals(1L,original.id)
        assertEquals("Plaza",original.title)
        assertEquals("Patrimonio",original.description)
        assertEquals(-33.4,original.latitude,0.000001)
        assertEquals(-70.6,original.longitude,0.000001)
        assertEquals("QR",original.qrPayload)
        assertEquals(10,original.points)
        assertEquals(original, original.copy())
        assertEquals(original.hashCode(),original.copy().hashCode())
        assertTrue(original.toString().contains("Plaza"))
        assertNotEquals(original, original.copy(id=2))
        assertNotEquals(original, original.copy(title="Parque"))
        assertNotEquals(original, original.copy(description="Otra"))
        assertNotEquals(original, original.copy(latitude=0.0))
        assertNotEquals(original, original.copy(longitude=0.0))
        assertNotEquals(original, original.copy(qrPayload="Q2"))
        assertNotEquals(original, original.copy(points=0))
    }

    @Test fun modeloDeCreacionPermiteEditarDatosSinModificarOriginal() {
        val original = ServerPointInput("Plaza", "Historia",-33.4,-70.6,"QR",10)
        val edited = original.copy(title="Museo", description="Arte", latitude=-34.0, longitude=-71.0, qrPayload="QR-2",points=20)
        assertEquals("Plaza",original.title)
        assertEquals("Museo",edited.title)
        assertEquals("Arte",edited.description)
        assertEquals(-34.0,edited.latitude,0.001)
        assertEquals(-71.0,edited.longitude,0.001)
        assertEquals("QR-2",edited.qrPayload)
        assertEquals(20,edited.points)
        assertEquals(original,original.copy())
        assertEquals(original.hashCode(),original.copy().hashCode())
        assertTrue(edited.toString().contains("Museo"))
    }

    @Test fun datosDeFotografiaCorrespondenAlArchivo() {
        val response=PhotoUploadResponse(1,2,3,"foto.jpg","image/jpeg",2500)
        assertEquals(1L,response.id)
        assertEquals(2L,response.usuarioId)
        assertEquals(3L,response.puntoId)
        assertEquals("foto.jpg",response.filename)
        assertEquals("image/jpeg",response.contentType)
        assertEquals(2500L,response.bytes)
        assertEquals(response,response.copy())
        assertEquals(response.hashCode(),response.copy().hashCode())
        assertTrue(response.toString().contains("foto.jpg"))
        assertNotEquals(response,response.copy(bytes=0))
    }

    @Test fun modelosDePuntajesYNotificacionesConservanIdentificadores() {
        val scoreRequest=ServerScoreRequest("user1","QR-1",10)
        assertEquals("user1",scoreRequest.playerId)
        assertEquals("QR-1",scoreRequest.pointCode)
        assertEquals(10,scoreRequest.points)
        assertEquals(scoreRequest,scoreRequest.copy())
        assertTrue(scoreRequest.toString().contains("QR-1"))
        val scoreResult=ServerScoreResult(false,10)
        assertFalse(scoreResult.alreadyScanned)
        assertEquals(10,scoreResult.awardedPoints)
        assertNotEquals(scoreResult,scoreResult.copy(alreadyScanned=true))
        val record=ServerScoreRecord(4,"user1","QR-1",10)
        assertEquals(4L,record.id)
        assertEquals("user1",record.playerId)
        assertEquals("QR-1",record.pointCode)
        assertEquals(10,record.awardedPoints)
        assertEquals(record.hashCode(),record.copy().hashCode())
        assertTrue(record.toString().contains("user1"))
        val notification=ServerNotificationRequest("user1","Aviso","Hola")
        assertEquals("user1",notification.recipientId)
        assertEquals("Aviso",notification.title)
        assertEquals("Hola",notification.message)
        assertEquals(notification,notification.copy())
        val noticeRecord=ServerNotificationRecord(9,"user1","Aviso","Hola")
        assertEquals(9L,noticeRecord.id)
        assertEquals("user1",noticeRecord.recipientId)
        assertEquals("Aviso",noticeRecord.title)
        assertEquals("Hola",noticeRecord.message)
        assertEquals(noticeRecord,noticeRecord.copy())
        assertEquals(noticeRecord.hashCode(),noticeRecord.copy().hashCode())
        assertTrue(noticeRecord.toString().contains("Aviso"))
    }

    @Test fun modelosDeClimaAdmitenValoresNulos() {
        val empty=WeatherResponse(null)
        assertNull(empty.current)
        assertEquals(empty,empty.copy())
        val current=CurrentConditions("2026-12-03T12:00",23.5,45,1,11.0)
        val weather=WeatherResponse(current)
        assertEquals(current,weather.current)
        assertEquals("2026-12-03T12:00",current.time)
        assertEquals(23.5,current.temperatureCelsius!!,0.001)
        assertEquals(45,current.humidityPercent)
        assertEquals(1,current.weatherCode)
        assertEquals(11.0,current.windSpeedKmh!!,0.001)
        assertEquals(current,current.copy())
        assertEquals(current.hashCode(),current.copy().hashCode())
        assertTrue(current.toString().contains("2026-12-03"))
        assertNotEquals(current,current.copy(temperatureCelsius=null))
        assertEquals(WeatherResponse(CurrentConditions(null,null,null,null,null)),WeatherResponse(CurrentConditions(null,null,null,null,null)))
    }
}
