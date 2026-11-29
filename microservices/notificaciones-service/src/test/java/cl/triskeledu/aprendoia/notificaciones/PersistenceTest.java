package cl.triskeledu.aprendoia.notificaciones;
 import org.junit.jupiter.api.Test;
 import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
 import org.springframework.beans.factory.annotation.Autowired;
 import static org.assertj.core.api.Assertions.assertThat;
 @DataJpaTest
 class PersistenceTest {
   @Autowired NotificationRepository repository;
   @Test void persistsAndFindsByOwner() {
       repository.save(new NotificationRecord("jugador-1","Bienvenido","Hola")); assertThat(repository.findByRecipientId("jugador-1")).hasSize(1);
   }
 }