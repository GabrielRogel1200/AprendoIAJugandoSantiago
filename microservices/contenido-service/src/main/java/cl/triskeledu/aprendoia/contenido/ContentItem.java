package cl.triskeledu.aprendoia.contenido;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="contenidos")
public class ContentItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank @Size(max=120) public String titulo;
 @NotBlank @Size(max=2000) @Column(length=2000) public String descripcion;
 @NotBlank @Pattern(regexp="VIDEO|ACTIVIDAD|LECTURA") public String tipo;
 @Size(max=500) public String url;
 public Long puntoId;
 public ContentItem(){}
}
