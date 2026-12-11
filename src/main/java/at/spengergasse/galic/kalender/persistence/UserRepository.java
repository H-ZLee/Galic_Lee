package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
