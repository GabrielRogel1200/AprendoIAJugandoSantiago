package cl.triskeledu.aprendoia.contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContentRepository extends JpaRepository<ContentItem,Long> {List<ContentItem> findByPuntoId(Long puntoId);}
