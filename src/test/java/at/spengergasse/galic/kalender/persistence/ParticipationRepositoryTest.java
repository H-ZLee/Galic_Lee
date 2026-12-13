package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Participation;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import at.spengergasse.galic.kalender.domain.enums.Status;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ParticipationRepositoryTest {

    @Autowired
    private ParticipationRepository repository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Appointment appointment;
    private User invitee;

    @BeforeEach
    void setUp() {
        var organizer = userRepository.save(user("organizer"));
        invitee = userRepository.save(user("invitee"));
        var calendar = calendarRepository.save(calendar(organizer));
        appointment = appointmentRepository.save(appointment(calendar, organizer));
    }

    @Test
    void ensureSaveAndReReadWorksWithAllResponseFields() {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        participation.setAppointment(appointment);
        participation.setStatus(Status.CHANGE_REQUESTED);
        participation.setAttendanceMode(AttendanceMode.REMOTE);
        participation.setRespondedAt(INVITED_AT.plusHours(1));
        participation.setProposedStartsAt(STARTS_AT.plusDays(1));
        participation.setProposedEndsAt(STARTS_AT.plusDays(1).plusHours(1));
        participation.setChangeReason("Überschneidung mit einem anderen Termin");

        var saved = repository.saveAndFlush(participation);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(participation);
        assertThat(loaded.getAppointment().getId()).isEqualTo(appointment.getId());
        assertThat(loaded.getInvitee().getId()).isEqualTo(invitee.getId());
        assertThat(loaded.getRequirement()).isEqualTo(ParticipationRequirement.MANDATORY);
        assertThat(loaded.getStatus()).isEqualTo(Status.CHANGE_REQUESTED);
        assertThat(loaded.getAttendanceMode()).isEqualTo(AttendanceMode.REMOTE);
        assertThat(loaded.getInvitedAt()).isEqualTo(INVITED_AT);
        assertThat(loaded.getRespondedAt()).isEqualTo(participation.getRespondedAt());
        assertThat(loaded.getProposedStartsAt()).isEqualTo(participation.getProposedStartsAt());
        assertThat(loaded.getProposedEndsAt()).isEqualTo(participation.getProposedEndsAt());
        assertThat(loaded.getChangeReason()).isEqualTo(participation.getChangeReason());
        var row = (Object[]) entityManager.getEntityManager()
                .createNativeQuery("select participation_requirement, participation_status, attendance_mode from participations where id = :id")
                .setParameter("id", id).getSingleResult();
        assertThat(row).extracting(Object::toString).containsExactly("M", "C", "R");
    }

    @Test
    void ensureAppointmentCascadesInvitationsAndSeparatesMandatoryAndOptionalInvitees() {
        var optionalInvitee = userRepository.save(user("optional"));
        var mandatory = participation(invitee, ParticipationRequirement.MANDATORY);
        var optional = participation(optionalInvitee, ParticipationRequirement.OPTIONAL);
        appointment.addInvitation(mandatory);
        appointment.addInvitation(mandatory);
        appointment.addInvitation(optional);
        appointmentRepository.flush();
        entityManager.clear();

        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getInvitations()).hasSize(2);
        assertThat(loaded.getInvitations()).allSatisfy(invitation -> {
            assertThat(invitation.getId()).isNotNull();
            assertThat(invitation.getAppointment().getId()).isEqualTo(loaded.getId());
            assertThat(invitation.getStatus()).isEqualTo(Status.PENDING);
            assertThat(invitation.getRespondedAt()).isNull();
        });
        assertThat(loaded.getMandatoryInvitees()).extracting(User::getId).containsExactly(invitee.getId());
        assertThat(loaded.getOptionalInvitees()).extracting(User::getId).containsExactly(optionalInvitee.getId());
    }

    @Test
    void ensureRemovingInvitationDeletesOnlyParticipation() {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        appointment.addInvitation(participation);
        appointmentRepository.flush();
        var id = participation.getId();
        entityManager.clear();
        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();
        loaded.removeInvitation(loaded.getInvitations().getFirst());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(id)).isEmpty();
        assertThat(userRepository.existsById(invitee.getId())).isTrue();
        assertThat(appointmentRepository.findById(appointment.getId()).orElseThrow().getInvitations()).isEmpty();
    }

    @Test
    void ensureDeletingAppointmentDeletesInvitationsAndKeepsUsersAndCalendar() {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        appointment.addInvitation(participation);
        appointmentRepository.flush();
        var calendarId = appointment.getCalendar().getId();
        var organizerId = appointment.getOrganizer().getId();
        var participationId = participation.getId();
        entityManager.clear();

        appointmentRepository.deleteById(appointment.getId());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(participationId)).isEmpty();
        assertThat(userRepository.existsById(invitee.getId())).isTrue();
        assertThat(userRepository.existsById(organizerId)).isTrue();
        assertThat(calendarRepository.existsById(calendarId)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"requirement", "status", "attendanceMode", "invitedAt", "invitee", "appointment"})
    void ensureRequiredFieldsAreValidated(String field) {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        participation.setAppointment(appointment);
        switch (field) {
            case "requirement" -> participation.setRequirement(null);
            case "status" -> participation.setStatus(null);
            case "attendanceMode" -> participation.setAttendanceMode(null);
            case "invitedAt" -> participation.setInvitedAt(null);
            case "invitee" -> participation.setInvitee(null);
            case "appointment" -> participation.setAppointment(null);
            default -> throw new IllegalArgumentException(field);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(participation))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -30})
    void ensureInvalidProposedPeriodIsRejected(int minutesAfterStart) {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        participation.setAppointment(appointment);
        participation.setProposedStartsAt(STARTS_AT);
        participation.setProposedEndsAt(STARTS_AT.plusMinutes(minutesAfterStart));

        assertThatThrownBy(() -> repository.saveAndFlush(participation))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureIncompleteProposedPeriodIsRejected() {
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        participation.setAppointment(appointment);
        participation.setProposedStartsAt(STARTS_AT);

        assertThatThrownBy(() -> repository.saveAndFlush(participation))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureUserCanOnlyBeInvitedOncePerAppointment() {
        var first = participation(invitee, ParticipationRequirement.MANDATORY);
        first.setAppointment(appointment);
        repository.saveAndFlush(first);
        var duplicate = participation(invitee, ParticipationRequirement.OPTIONAL);
        duplicate.setAppointment(appointment);

        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
