package cl.triskeledu.aprendoia.usuarios;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api/v1/users")
public class UserController {
 private final UserProfileRepository repo;
 public UserController(UserProfileRepository repo) {this.repo=repo;}
 @GetMapping public List<UserProfile> all() {return repo.findAll();}
 @GetMapping("/{id}") public UserProfile one(@PathVariable Long id) {return get(id);}
 @PostMapping public ResponseEntity<UserProfile> create(@Valid @RequestBody UserProfile input) {
   input.id=null;
   if(repo.findByAliasIgnoreCase(input.alias).isPresent()) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"Alias duplicado");
   UserProfile saved=repo.save(input);
   return ResponseEntity.created(URI.create("/api/v1/users/"+saved.id)).body(saved);
 }
 @PutMapping("/{id}") public UserProfile update(@PathVariable Long id,@Valid @RequestBody UserProfile input) {
   UserProfile old=get(id);
   if(repo.findByAliasIgnoreCase(input.alias).filter(u->!u.id.equals(id)).isPresent()) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"Alias duplicado");
   old.nombre=input.nombre;old.alias=input.alias;old.email=input.email;old.rol=input.rol;return repo.save(old);
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {get(id);repo.deleteById(id);return ResponseEntity.noContent().build();}
 private UserProfile get(Long id) {return repo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado"));}
}
