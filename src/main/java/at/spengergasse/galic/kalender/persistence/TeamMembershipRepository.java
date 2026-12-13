package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.TeamMembership;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMembershipRepository extends JpaRepository<TeamMembership, Long> {
}
