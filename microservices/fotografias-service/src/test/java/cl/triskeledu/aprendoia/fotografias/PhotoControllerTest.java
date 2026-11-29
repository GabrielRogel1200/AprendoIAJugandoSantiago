package cl.triskeledu.aprendoia.fotografias;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties="app.upload.dir=./target/test-uploads") @AutoConfigureMockMvc class PhotoControllerTest {
 @Autowired MockMvc mvc;
 @Test void rejectsUnsupportedMime() throws Exception {
 MockMultipartFile f=new MockMultipartFile("file","sample.txt","text/plain","texto".getBytes());
 mvc.perform(multipart("/api/v1/photos").file(f).param("usuarioId","1").param("puntoId","1")) .andExpect(status().isUnsupportedMediaType());
 }
 @Test void rejectsInvalidId() throws Exception {
 MockMultipartFile f=new MockMultipartFile("file","sample.png","image/png",new byte[]{(byte)137,80,78,71,13,10,26,10});
 mvc.perform(multipart("/api/v1/photos").file(f).param("usuarioId","-1").param("puntoId","1")) .andExpect(status().isBadRequest());
 }
}
