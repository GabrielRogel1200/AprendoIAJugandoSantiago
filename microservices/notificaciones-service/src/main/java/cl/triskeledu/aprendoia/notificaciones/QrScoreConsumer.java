package cl.triskeledu.aprendoia.notificaciones;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class QrScoreConsumer {
    private static final Logger log = LoggerFactory.getLogger(QrScoreConsumer.class);
    private final NotificationRepository repository;
    private final ObjectMapper mapper;

    public QrScoreConsumer(NotificationRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "${app.kafka.topic}")
    public void onQrScore(String json) throws Exception {
        QrScoreEvent event = mapper.readValue(json, QrScoreEvent.class);
        process(event);
    }

    /** Idempotencia ante reintentos/reentregas de Kafka por eventId. */
    public void process(QrScoreEvent event) {
        if (event == null || event.eventId() == null || event.eventId().isBlank()
            || event.playerId() == null || event.playerId().isBlank()
            || event.pointCode() == null || event.pointCode().isBlank()) {
            throw new IllegalArgumentException("Evento Kafka QR inválido");
        }
        if (repository.existsBySourceEventId(event.eventId())) return;
        String place = switch (event.pointCode()) {
            case "TRISKEL-PLAZA-ARMAS" -> "Plaza de Armas";
            case "TRISKEL-SANTA-LUCIA" -> "Cerro Santa Lucía";
            case "TRISKEL-PARQUE-FORESTAL" -> "Parque Forestal";
            case "TRISKEL-LA-MONEDA" -> "Palacio de La Moneda";
            default -> event.pointCode();
        };
        try {
            repository.saveAndFlush(new NotificationRecord(event.playerId(),
                "QR registrado en el servidor", "Descubriste: " + place, event.eventId()));
            log.info("Kafka: notificación creada para jugador {} / evento {}", event.playerId(), event.eventId());
        } catch (DataIntegrityViolationException race) {
            // La restricción única preserva idempotencia cuando dos entregas coinciden.
            if (!repository.existsBySourceEventId(event.eventId())) throw race;
        }
    }
}
