package cl.triskeledu.aprendoia.contenido;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api/v1/content")
public class ContentController {
 private final ContentRepository repo;
 public ContentController(ContentRepository repo) {this.repo=repo;}
 @GetMapping public List<ContentItem> list(@RequestParam(required=false) Long puntoId) {return puntoId==null?repo.findAll():repo.findByPuntoId(puntoId);}
 @GetMapping("/{id}") public ContentItem one(@PathVariable Long id) {return get(id);}
 @PostMapping public ResponseEntity<ContentItem> create(@Valid @RequestBody ContentItem input) {input.id=null;ContentItem saved=repo.save(input);return ResponseEntity.created(URI.create("/api/v1/content/"+saved.id)).body(saved);}
 @PutMapping("/{id}") public ContentItem update(@PathVariable Long id,@Valid @RequestBody ContentItem input) {ContentItem item=get(id);item.titulo=input.titulo;item.descripcion=input.descripcion;item.tipo=input.tipo;item.url=input.url;item.puntoId=input.puntoId;return repo.save(item);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {get(id);repo.deleteById(id);return ResponseEntity.noContent().build();}
 private ContentItem get(Long id) {return repo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado"));}
}
