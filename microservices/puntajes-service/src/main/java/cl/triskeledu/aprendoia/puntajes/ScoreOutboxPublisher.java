package cl.triskeledu.aprendoia.puntajes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Configuration
@EnableScheduling
class ScoreKafkaConfiguration {
    @Bean
    NewTopic qrScoreTopic(@Value("${app.kafka.topic}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}

@Component
public class ScoreOutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(ScoreOutboxPublisher.class);
    private final ScoreOutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;
    private final String topic;

    public ScoreOutboxPublisher(ScoreOutboxRepository outbox,
                                KafkaTemplate<String, String> kafka,
                                ObjectMapper mapper,
                                @Value("${app.kafka.topic}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.mapper = mapper;
        this.topic = topic;
    }

    /** Si Kafka falla, el evento queda pendiente en H2 y se reintenta. */
    @Scheduled(initialDelay = 3000, fixedDelay = 5000)
    public void publishPending() {
        for (ScoreOutboxEvent event : outbox.findTop50ByDeliveredFalseOrderByIdAsc()) {
            try {
                String json = mapper.writeValueAsString(new QrScoreEvent(
                    event.getId(), event.getPlayerId(), event.getPointCode(), event.getPoints()));
                kafka.send(topic, event.getPlayerId(), json).get(5, TimeUnit.SECONDS);
                event.markDelivered();
                outbox.save(event);
                log.info("Kafka: QR publicado, eventId={}", event.getId());
            } catch (Exception e) {
                log.warn("Kafka no disponible; evento {} sigue pendiente: {}", event.getId(), e.toString());
                break; // evita una tormenta de reintentos si el broker está apagado
            }
        }
    }
}
