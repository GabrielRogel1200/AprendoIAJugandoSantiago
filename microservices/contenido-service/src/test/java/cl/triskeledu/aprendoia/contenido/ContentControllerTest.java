package cl.triskeledu.aprendoia.contenido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class ContentControllerTest {
 @Autowired MockMvc mvc;
 @Test void createAndFilter() throws Exception {
 mvc.perform(post("/api/v1/content").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"Paseo\",\"descripcion\":\"Ruta educativa\",\"tipo\":\"ACTIVIDAD\",\"puntoId\":4}")) .andExpect(status().isCreated());
 mvc.perform(get("/api/v1/content?puntoId=4")).andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").value("Paseo"));
 }
 @Test void invalidTypeRejected() throws Exception {mvc.perform(post("/api/v1/content").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":\"T\",\"descripcion\":\"D\",\"tipo\":\"OTRO\"}")) .andExpect(status().isBadRequest());}
}
