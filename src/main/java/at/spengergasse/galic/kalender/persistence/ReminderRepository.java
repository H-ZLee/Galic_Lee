package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
}
