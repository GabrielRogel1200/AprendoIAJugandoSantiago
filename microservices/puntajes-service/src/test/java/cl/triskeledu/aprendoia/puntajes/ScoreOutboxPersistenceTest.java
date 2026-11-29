package cl.triskeledu.aprendoia.puntajes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ScoreOutboxPersistenceTest {
    @Autowired ScoreRepository scores;
    @Autowired ScoreOutboxRepository outbox;
    @Test void storesScoreAndPendingEvent() {
        scores.save(new ScoreRecord("3", "TRISKEL-PLAZA-ARMAS", 10));
        outbox.save(new ScoreOutboxEvent("3", "TRISKEL-PLAZA-ARMAS", 10));
        assertThat(scores.findByPlayerId("3")).hasSize(1);
        assertThat(outbox.findTop50ByDeliveredFalseOrderByIdAsc()).hasSize(1);
    }
    @Test void recordsDeliveredEvents() {
        ScoreOutboxEvent event = outbox.save(new ScoreOutboxEvent("4", "TRISKEL-SANTA-LUCIA", 10));
        event.markDelivered();
        outbox.saveAndFlush(event);
        assertThat(outbox.findTop50ByDeliveredFalseOrderByIdAsc()).isEmpty();
    }
}
