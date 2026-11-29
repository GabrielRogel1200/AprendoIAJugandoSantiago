package cl.triskeledu.aprendoia.usuarios;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc class UserControllerTest {
 @Autowired MockMvc mvc;
 @Test void createAndList() throws Exception {
 mvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Prueba\",\"alias\":\"test-client\",\"email\":\"test@example.org\",\"rol\":\"CLIENT\"}"))
 .andExpect(status().isCreated()).andExpect(jsonPath("$.alias").value("test-client"));
 mvc.perform(get("/api/v1/users")).andExpect(status().isOk()).andExpect(jsonPath("$[0].alias").value("test-client"));
 }
 @Test void invalidRoleRejected() throws Exception {mvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Prueba\",\"alias\":\"otro\",\"rol\":\"SUPERUSER\"}")) .andExpect(status().isBadRequest());}
}
