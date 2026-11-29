package cl.triskeledu.aprendoia.puntajes;
 import org.junit.jupiter.api.Test;
 import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
 import org.springframework.beans.factory.annotation.Autowired;
 import static org.assertj.core.api.Assertions.assertThat;
 @DataJpaTest
 class PersistenceTest {
   @Autowired ScoreRepository repository;
   @Test void persistsAndFindsByOwner() {
       repository.save(new ScoreRecord("jugador-1","TRISKEL-TEST",10)); assertThat(repository.findByPlayerId("jugador-1")).hasSize(1); assertThat(repository.existsByPlayerIdAndPointCode("jugador-1","TRISKEL-TEST")).isTrue();
   }
 }