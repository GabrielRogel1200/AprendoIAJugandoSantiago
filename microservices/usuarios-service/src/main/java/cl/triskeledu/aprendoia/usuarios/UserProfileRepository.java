package cl.triskeledu.aprendoia.usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserProfileRepository extends JpaRepository<UserProfile,Long> {Optional<UserProfile> findByAliasIgnoreCase(String alias);}
