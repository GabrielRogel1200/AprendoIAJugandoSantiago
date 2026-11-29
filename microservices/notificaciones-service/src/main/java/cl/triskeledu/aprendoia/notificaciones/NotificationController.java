package cl.triskeledu.aprendoia.notificaciones;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
  private final NotificationRepository repository;
  public NotificationController(NotificationRepository repository){this.repository=repository;}
  public record NewNotification(String recipientId,String title,String message) {}
  @GetMapping("/{recipientId}")
  public List<NotificationRecord> list(@PathVariable String recipientId){return repository.findByRecipientId(recipientId);}
  @PostMapping
  public ResponseEntity<?> create(@RequestBody NewNotification item){
     if(item.recipientId()==null || item.recipientId().isBlank() || item.title()==null || item.title().isBlank() || item.message()==null || item.message().isBlank())return ResponseEntity.badRequest().body("Datos invalidos");
     return ResponseEntity.ok(repository.save(new NotificationRecord(item.recipientId(),item.title(),item.message())));
  }
}
