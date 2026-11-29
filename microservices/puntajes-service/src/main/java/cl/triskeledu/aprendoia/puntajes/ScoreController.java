package cl.triskeledu.aprendoia.puntajes;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/scores")
public class ScoreController {
  private final ScoreRepository repository;
  private final ScoreOutboxRepository outbox;
  public ScoreController(ScoreRepository repository, ScoreOutboxRepository outbox) {this.repository=repository;this.outbox=outbox;}
  public record ScoreRequest(String playerId,String pointCode,int points) {}
  public record ScoreResult(boolean alreadyScanned,int awardedPoints) {}
  @GetMapping("/{playerId}")
  public List<ScoreRecord> list(@PathVariable String playerId) {return repository.findByPlayerId(playerId);}
  @PostMapping("/scan")
  @org.springframework.transaction.annotation.Transactional
  public ResponseEntity<?> scan(@RequestBody ScoreRequest req) {
     if(req.playerId()==null || req.playerId().isBlank() || req.pointCode()==null || req.pointCode().isBlank() || req.points()<0 || req.points()>100) return ResponseEntity.badRequest().body("Datos invalidos");
     if(repository.existsByPlayerIdAndPointCode(req.playerId(),req.pointCode())) return ResponseEntity.ok(new ScoreResult(true,0));
     repository.save(new ScoreRecord(req.playerId(),req.pointCode(),req.points()));
     outbox.save(new ScoreOutboxEvent(req.playerId(),req.pointCode(),req.points()));
     return ResponseEntity.ok(new ScoreResult(false,req.points()));
  }
}
