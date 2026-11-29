package cl.triskeledu.aprendoia.puntajes;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ScoreRepository extends JpaRepository<ScoreRecord,Long> {
long countByPlayerId(String playerId);
boolean existsByPlayerIdAndPointCode(String playerId,String pointCode);
java.util.List<ScoreRecord> findByPlayerId(String playerId);
}
