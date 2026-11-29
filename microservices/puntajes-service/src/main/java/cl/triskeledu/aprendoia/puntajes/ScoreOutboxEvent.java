package cl.triskeledu.aprendoia.puntajes;

import jakarta.persistence.*;
import java.util.UUID;

/** Evento pendiente durable: se crea en la misma transacción del puntaje. */
@Entity
@Table(name = "score_outbox")
public class ScoreOutboxEvent {
    @Id
    @Column(length = 36, nullable = false)
    private String id;
    @Column(nullable = false)
    private String playerId;
    @Column(nullable = false)
    private String pointCode;
    @Column(nullable = false)
    private int points;
    @Column(nullable = false)
    private boolean delivered;

    protected ScoreOutboxEvent() {}
    public ScoreOutboxEvent(String playerId, String pointCode, int points) {
        this.id = UUID.randomUUID().toString();
        this.playerId = playerId;
        this.pointCode = pointCode;
        this.points = points;
    }
    public String getId() { return id; }
    public String getPlayerId() { return playerId; }
    public String getPointCode() { return pointCode; }
    public int getPoints() { return points; }
    public boolean isDelivered() { return delivered; }
    public void markDelivered() { this.delivered = true; }
}
