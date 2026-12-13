package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
}
