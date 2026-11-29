package cl.triskeledu.aprendoia.notificaciones;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<NotificationRecord,Long> {
java.util.List<NotificationRecord> findByRecipientId(String recipientId);
boolean existsBySourceEventId(String sourceEventId);
}
