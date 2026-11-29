package cl.triskeledu.aprendoia.usuarios;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="perfiles",uniqueConstraints=@UniqueConstraint(columnNames="alias"))
public class UserProfile {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @NotBlank @Size(max=80) @Column(nullable=false) public String nombre;
 @NotBlank @Size(max=40) @Column(nullable=false) public String alias;
 @NotBlank @Email @Size(max=120) public String email;
 @NotBlank @Pattern(regexp="ADMIN|CREATOR|CLIENT") @Column(nullable=false) public String rol;
 public UserProfile() {}
}
