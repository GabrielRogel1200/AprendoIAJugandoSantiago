package cl.triskeledu.aprendoia.fotografias;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PhotoRepository extends JpaRepository<PhotoMetadata,Long> {List<PhotoMetadata> findByUsuarioId(Long usuarioId);}
