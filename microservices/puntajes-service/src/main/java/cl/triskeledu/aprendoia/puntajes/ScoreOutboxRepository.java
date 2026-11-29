package cl.triskeledu.aprendoia.puntajes;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ScoreOutboxRepository extends JpaRepository<ScoreOutboxEvent,String> {
    List<ScoreOutboxEvent> findTop50ByDeliveredFalseOrderByIdAsc();
}
