package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Reminder;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.ReminderChannel;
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
class ReminderRepositoryTest {

    @Autowired
    private ReminderRepository repository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Appointment appointment;
    private User recipient;

    @BeforeEach
    void setUp() {
        var organizer = userRepository.save(user("organizer"));
        recipient = userRepository.save(user("recipient"));
        var calendar = calendarRepository.save(calendar(organizer));
        appointment = appointmentRepository.save(appointment(calendar, organizer));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 30})
    void ensureSaveAndReReadWorksIncludingZeroMinutes(int minutesBeforeStart) {
        var reminder = reminder();
        reminder.setMinutesBeforeStart(minutesBeforeStart);
        reminder.setEnabled(minutesBeforeStart == 0);
        var saved = repository.saveAndFlush(reminder);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(reminder);
        assertThat(loaded.getAppointment().getId()).isEqualTo(appointment.getId());
        assertThat(loaded.getRecipient().getId()).isEqualTo(recipient.getId());
        assertThat(loaded.getMinutesBeforeStart()).isEqualTo(minutesBeforeStart);
        assertThat(loaded.getChannel()).isEqualTo(ReminderChannel.EMAIL);
        assertThat(loaded.isEnabled()).isEqualTo(reminder.isEnabled());
    }

    @Test
    void ensureAppointmentCanPersistMultipleReminderChannelsForSameRecipient() {
        var email = reminder();
        var push = reminder();
        push.setChannel(ReminderChannel.PUSH);
        appointment.addReminder(email);
        appointment.addReminder(email);
        appointment.addReminder(push);
        appointmentRepository.flush();
        entityManager.clear();

        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getReminders()).hasSize(2);
        assertThat(loaded.getReminders()).extracting(Reminder::getChannel)
                .containsExactlyInAnyOrder(ReminderChannel.EMAIL, ReminderChannel.PUSH);
        assertThat(loaded.getReminders()).allSatisfy(reminder -> {
            assertThat(reminder.getId()).isNotNull();
            assertThat(reminder.getAppointment().getId()).isEqualTo(loaded.getId());
            assertThat(reminder.getRecipient().getId()).isEqualTo(recipient.getId());
        });
    }

    @Test
    void ensureRemovingReminderKeepsAppointmentAndRecipient() {
        var reminder = reminder();
        appointment.addReminder(reminder);
        appointmentRepository.flush();
        var id = reminder.getId();
        entityManager.clear();
        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();
        loaded.removeReminder(loaded.getReminders().getFirst());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(id)).isEmpty();
        assertThat(appointmentRepository.findById(appointment.getId()).orElseThrow().getReminders()).isEmpty();
        assertThat(userRepository.existsById(recipient.getId())).isTrue();
    }

    @Test
    void ensureDeletingAppointmentDeletesRemindersAndKeepsUsersAndCalendar() {
        var reminder = reminder();
        appointment.addReminder(reminder);
        appointmentRepository.flush();
        var id = reminder.getId();
        var calendarId = appointment.getCalendar().getId();
        var organizerId = appointment.getOrganizer().getId();
        entityManager.clear();

        appointmentRepository.deleteById(appointment.getId());
        appointmentRepository.flush();
        entityManager.clear();

        assertThat(repository.findById(id)).isEmpty();
        assertThat(userRepository.existsById(recipient.getId())).isTrue();
        assertThat(userRepository.existsById(organizerId)).isTrue();
        assertThat(calendarRepository.existsById(calendarId)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"appointment", "recipient", "minutesBeforeStart", "channel"})
    void ensureRequiredFieldsAreValidated(String field) {
        var reminder = reminder();
        switch (field) {
            case "appointment" -> reminder.setAppointment(null);
            case "recipient" -> reminder.setRecipient(null);
            case "minutesBeforeStart" -> reminder.setMinutesBeforeStart(null);
            case "channel" -> reminder.setChannel(null);
            default -> throw new IllegalArgumentException(field);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(reminder))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureNegativeMinutesAreRejected() {
        var reminder = reminder();
        reminder.setMinutesBeforeStart(-1);

        assertThatThrownBy(() -> repository.saveAndFlush(reminder))
                .isInstanceOf(ConstraintViolationException.class);
    }

    private Reminder reminder() {
        return Reminder.builder()
                .appointment(appointment)
                .recipient(recipient)
                .minutesBeforeStart(15)
                .channel(ReminderChannel.EMAIL)
                .enabled(true)
                .build();
    }
}
