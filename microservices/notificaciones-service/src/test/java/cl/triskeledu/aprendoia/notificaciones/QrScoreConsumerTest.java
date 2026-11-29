package cl.triskeledu.aprendoia.notificaciones;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class QrScoreConsumerTest {
    @Autowired NotificationRepository notifications;
    private final ObjectMapper mapper = new ObjectMapper();

    @Test void kafkaEventCreatesOnlyOneNotificationOnRedelivery() throws Exception {
        QrScoreConsumer consumer = new QrScoreConsumer(notifications, mapper);
        String event = "{\"eventId\":\"e-123\",\"playerId\":\"3\",\"pointCode\":\"TRISKEL-SANTA-LUCIA\",\"awardedPoints\":10}";
        consumer.onQrScore(event);
        consumer.onQrScore(event);
        assertThat(notifications.findByRecipientId("3")).hasSize(1);
        assertThat(notifications.findByRecipientId("3").get(0).getMessage()).contains("Cerro Santa Lucía");
    }
}
