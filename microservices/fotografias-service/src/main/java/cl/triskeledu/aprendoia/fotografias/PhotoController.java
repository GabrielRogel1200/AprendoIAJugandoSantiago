package cl.triskeledu.aprendoia.fotografias;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.net.URI;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
@RestController @RequestMapping("/api/v1/photos")
public class PhotoController {
 private final PhotoRepository repo;private final Path storage;
 public PhotoController(PhotoRepository repo,@Value("${app.upload.dir:./uploads}") String folder) {this.repo=repo;this.storage=Path.of(folder).toAbsolutePath().normalize();}
 @GetMapping public List<PhotoMetadata> list(@RequestParam(required=false) Long usuarioId) {return usuarioId==null?repo.findAll():repo.findByUsuarioId(usuarioId);}
 @GetMapping("/{id}") public PhotoMetadata one(@PathVariable Long id) {return get(id);}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<PhotoMetadata> upload(@RequestParam Long usuarioId,@RequestParam Long puntoId,@RequestPart("file") MultipartFile file) throws IOException {
  if(usuarioId<=0 || puntoId<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"IDs invalidos");
  if(file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Foto vacia");
  String mime=file.getContentType();
  if(!"image/jpeg".equals(mime) && !"image/png".equals(mime)) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Solo JPEG o PNG");
  byte[] raw=file.getBytes();
  if(raw.length>5*1024*1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Maximo 5 MB");
  boolean jpg=raw.length>=3&&(raw[0]&255)==0xff&&(raw[1]&255)==0xd8&&(raw[2]&255)==0xff;
  boolean png=raw.length>=8&&(raw[0]&255)==137&&(raw[1]&255)==80&&(raw[2]&255)==78&&(raw[3]&255)==71&&(raw[4]&255)==13&&(raw[5]&255)==10&&(raw[6]&255)==26&&(raw[7]&255)==10;
  if(("image/jpeg".equals(mime)&&!jpg)||("image/png".equals(mime)&&!png)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Contenido no corresponde al formato");
  Files.createDirectories(storage);
  String newName=UUID.randomUUID()+(jpg?".jpg":".png");
  Path destination=storage.resolve(newName);
  Files.write(destination,raw,StandardOpenOption.CREATE_NEW);
  PhotoMetadata meta=new PhotoMetadata();meta.usuarioId=usuarioId;meta.puntoId=puntoId;meta.filename=newName;meta.contentType=mime;meta.bytes=raw.length;meta.creadaEn=Instant.now();
  try {PhotoMetadata saved=repo.save(meta);return ResponseEntity.created(URI.create("/api/v1/photos/"+saved.id)).body(saved);}
  catch(RuntimeException e) {Files.deleteIfExists(destination);throw e;}
 }
 @GetMapping("/{id}/file") public ResponseEntity<byte[]> download(@PathVariable Long id) throws IOException {
   PhotoMetadata meta=get(id);Path path=storage.resolve(meta.filename).normalize();
   if(!path.startsWith(storage)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
   if(!Files.exists(path)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Archivo no disponible");
   return ResponseEntity.ok().contentType(MediaType.parseMediaType(meta.contentType)).header(HttpHeaders.CACHE_CONTROL,"no-store").body(Files.readAllBytes(path));
 }
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) throws IOException {PhotoMetadata meta=get(id);repo.delete(meta);Files.deleteIfExists(storage.resolve(meta.filename));return ResponseEntity.noContent().build();}
 private PhotoMetadata get(Long id) {return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado"));}
}
