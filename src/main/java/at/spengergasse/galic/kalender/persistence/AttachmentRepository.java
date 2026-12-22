package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
}
