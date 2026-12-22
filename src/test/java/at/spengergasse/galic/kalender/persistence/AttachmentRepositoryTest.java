package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Attachment;
import at.spengergasse.galic.kalender.domain.User;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AttachmentRepositoryTest {

    @Autowired
    private AttachmentRepository repository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Appointment appointment;
    private User uploader;

    @BeforeEach
    void setUp() {
        var organizer = userRepository.save(user("organizer"));
        uploader = userRepository.save(user("uploader"));
        var calendar = calendarRepository.save(calendar(organizer));
        appointment = appointmentRepository.save(appointment(calendar, organizer));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, 1234})
    void ensureSaveAndReReadWorksIncludingEmptyFiles(long sizeBytes) {
        var attachment = attachment("agenda.pdf");
        attachment.setSizeBytes(sizeBytes);
        attachment.setStorageReference("uploads/" + "a".repeat(6000));
        var saved = repository.saveAndFlush(attachment);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(attachment);
        assertThat(loaded.getAppointment().getId()).isEqualTo(appointment.getId());
        assertThat(loaded.getUploadedBy().getId()).isEqualTo(uploader.getId());
        assertThat(loaded.getFileName()).isEqualTo(attachment.getFileName());
        assertThat(loaded.getStorageReference()).isEqualTo(attachment.getStorageReference());
        assertThat(loaded.getMimeType()).isEqualTo(attachment.getMimeType());
        assertThat(loaded.getSizeBytes()).isEqualTo(sizeBytes);
        assertThat(loaded.getUploadedAt()).isEqualTo(attachment.getUploadedAt());
    }

    @Test
    void ensureAppointmentCanPersistMultipleAttachments() {
        var first = attachment("agenda.pdf");
        var second = attachment("notes.pdf");
        appointment.addAttachment(first);
        appointment.addAttachment(first);
        appointment.addAttachment(second);
        appointmentRepository.flush();
        entityManager.clear();

        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getAttachments()).extracting(Attachment::getFileName)
                .containsExactlyInAnyOrder("agenda.pdf", "notes.pdf");
        assertThat(loaded.getAttachments()).allSatisfy(attachment -> {
            assertThat(attachment.getId()).isNotNull();
            assertThat(attachment.getAppointment().getId()).isEqualTo(loaded.getId());
            assertThat(attachment.getUploadedBy().getId()).isEqualTo(uploader.getId());
        });
    }

    @Test
    void ensureRemovingAttachmentKeepsAppointmentAndUploader() {
        var attachment = attachment("agenda.pdf");
        appointment.addAttachment(attachment);
        appointmentRepository.flush();
        var id = attachment.getId();
        entityManager.clear();
        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();
        loaded.removeAttachment(loaded.getAttachments().getFirst());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(id)).isEmpty();
        assertThat(appointmentRepository.findById(appointment.getId()).orElseThrow().getAttachments()).isEmpty();
        assertThat(userRepository.existsById(uploader.getId())).isTrue();
    }

    @Test
    void ensureDeletingAppointmentDeletesAttachmentsAndKeepsUsersAndCalendar() {
        var attachment = attachment("agenda.pdf");
        appointment.addAttachment(attachment);
        appointmentRepository.flush();
        var id = attachment.getId();
        var calendarId = appointment.getCalendar().getId();
        var organizerId = appointment.getOrganizer().getId();
        entityManager.clear();

        appointmentRepository.deleteById(appointment.getId());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(id)).isEmpty();
        assertThat(userRepository.existsById(uploader.getId())).isTrue();
        assertThat(userRepository.existsById(organizerId)).isTrue();
        assertThat(calendarRepository.existsById(calendarId)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"appointment", "uploadedBy", "fileName", "storageReference", "mimeType", "sizeBytes", "uploadedAt"})
    void ensureRequiredFieldsAreValidated(String field) {
        var attachment = attachment("agenda.pdf");
        switch (field) {
            case "appointment" -> attachment.setAppointment(null);
            case "uploadedBy" -> attachment.setUploadedBy(null);
            case "fileName" -> attachment.setFileName(null);
            case "storageReference" -> attachment.setStorageReference(null);
            case "mimeType" -> attachment.setMimeType(null);
            case "sizeBytes" -> attachment.setSizeBytes(null);
            case "uploadedAt" -> attachment.setUploadedAt(null);
            default -> throw new IllegalArgumentException(field);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(attachment))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureNegativeSizeIsRejected() {
        var attachment = attachment("agenda.pdf");
        attachment.setSizeBytes(-1L);

        assertThatThrownBy(() -> repository.saveAndFlush(attachment))
                .isInstanceOf(ConstraintViolationException.class);
    }

    private Attachment attachment(String fileName) {
        return Attachment.builder()
                .appointment(appointment)
                .uploadedBy(uploader)
                .fileName(fileName)
                .storageReference("uploads/" + fileName)
                .mimeType("application/pdf")
                .sizeBytes(1234L)
                .uploadedAt(INVITED_AT.plusMinutes(5))
                .build();
    }
}
