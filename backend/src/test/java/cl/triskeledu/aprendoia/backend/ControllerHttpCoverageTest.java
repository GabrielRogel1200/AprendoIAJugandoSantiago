package cl.triskeledu.aprendoia.backend;

import cl.triskeledu.aprendoia.backend.api.PointInput;
import cl.triskeledu.aprendoia.backend.model.Point;
import cl.triskeledu.aprendoia.backend.service.PointService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * HTTP integration tests covering the real REST controllers and validation.
 * Uses the in-memory H2 test datasource, never the local application database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ControllerHttpCoverageTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PointService points;

    private PointInput data(String qr, String title) {
        return new PointInput(title, "Descripción válida", -33.44, -70.65, qr, 10);
    }

    private String json(Object value) throws Exception {
        return json.writeValueAsString(value);
    }

    @Test void listReturnsJsonCollection() throws Exception {
        mvc.perform(get("/api/v1/points"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test void detailsReturnPlaceAndMissingPlaceReturns404() throws Exception {
        Point point = points.create(data("HTTP-DETAIL-" + UUID.randomUUID(), "Detalle HTTP"));
        try {
            mvc.perform(get("/api/v1/points/{id}", point.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Detalle HTTP"))
                .andExpect(jsonPath("$.qrPayload").value(point.getQrPayload()));
        } finally {
            points.remove(point.getId());
        }
        mvc.perform(get("/api/v1/points/{id}", point.getId()))
            .andExpect(status().isNotFound());
    }

    @Test void createEditDeleteThroughHttp() throws Exception {
        String qr = "HTTP-CRUD-" + UUID.randomUUID();
        Point point = points.create(data(qr, "Original"));
        mvc.perform(put("/api/v1/points/{id}", point.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(data(qr, "Editado por HTTP"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Editado por HTTP"));
        mvc.perform(delete("/api/v1/points/{id}", point.getId()))
            .andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/points/{id}", point.getId()))
            .andExpect(status().isNotFound());
    }

    @Test void postCreatesAndReturns201() throws Exception {
        String qr = "HTTP-POST-" + UUID.randomUUID();
        mvc.perform(post("/api/v1/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(data(qr, "Creado desde HTTP"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Creado desde HTTP"))
            .andExpect(jsonPath("$.qrPayload").value(qr));
    }

    @Test void invalidPointIsRejectedWith400() throws Exception {
        mvc.perform(post("/api/v1/points")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("title", "", "description", "", "latitude", 95,
                    "longitude", -190, "qrPayload", "", "points", 0))))
            .andExpect(status().isBadRequest());
    }

    @Test void duplicateQrIsRejectedWith409() throws Exception {
        String qr = "HTTP-DUP-" + UUID.randomUUID();
        Point existing = points.create(data(qr, "Primer lugar"));
        try {
            mvc.perform(post("/api/v1/points")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json(data(qr, "Segundo lugar"))))
                .andExpect(status().isConflict());
        } finally {
            points.remove(existing.getId());
        }
    }

    @Test void updateWithDuplicateQrIsRejectedWith409() throws Exception {
        Point first = points.create(data("HTTP-A-" + UUID.randomUUID(), "Uno"));
        Point second = points.create(data("HTTP-B-" + UUID.randomUUID(), "Dos"));
        try {
            mvc.perform(put("/api/v1/points/{id}", second.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json(data(first.getQrPayload(), "Intento duplicado"))))
                .andExpect(status().isConflict());
        } finally {
            points.remove(first.getId());
            points.remove(second.getId());
        }
    }

    @Test void historyAndScanEndpointsWorkAndPreventDuplicatePoints() throws Exception {
        Point place = points.create(data("HTTP-SCAN-" + UUID.randomUUID(), "QR de prueba"));
        long playerId = 800000000L + Math.abs(UUID.randomUUID().getLeastSignificantBits() % 100000000L);
        Map<String,Object> scan = Map.of("playerId", playerId, "qrPayload", place.getQrPayload());
        mvc.perform(post("/api/v1/discoveries/scan")
                .contentType(MediaType.APPLICATION_JSON).content(json(scan)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstScan").value(true))
            .andExpect(jsonPath("$.earnedPoints").value(10));
        mvc.perform(post("/api/v1/discoveries/scan")
                .contentType(MediaType.APPLICATION_JSON).content(json(scan)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstScan").value(false))
            .andExpect(jsonPath("$.earnedPoints").value(0));
        mvc.perform(get("/api/v1/discoveries/player/{playerId}", playerId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].pointId").value(place.getId()))
            .andExpect(jsonPath("$[0].title").value("QR de prueba"));
    }

    @Test void unknownQrReturns404AndInvalidScanReturns400() throws Exception {
        mvc.perform(post("/api/v1/discoveries/scan")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("playerId", 4, "qrPayload", "UNKNOWN-" + UUID.randomUUID()))))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/discoveries/scan")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("playerId", -1, "qrPayload", ""))))
            .andExpect(status().isBadRequest());
    }
}
