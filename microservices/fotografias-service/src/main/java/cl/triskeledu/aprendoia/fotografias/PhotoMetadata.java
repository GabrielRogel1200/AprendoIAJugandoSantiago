package cl.triskeledu.aprendoia.fotografias;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="fotografias")
public class PhotoMetadata {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long usuarioId;
 @Column(nullable=false) public Long puntoId;
 @Column(nullable=false) public String filename;
 @Column(nullable=false) public String contentType;
 @Column(nullable=false) public long bytes;
 @Column(nullable=false) public Instant creadaEn;
 public PhotoMetadata(){}
}
