package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
}
