package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.Category;
import at.spengergasse.galic.kalender.domain.enums.Visibility;
import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.richtypes.EmailAddress;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CalendarRepositoryTest {

    @Autowired
    private CalendarRepository repository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void ensureSaveAndReReadWorksWithMaximumNameLength() {
        var name = new CalendarName("K".repeat(CalendarName.MAX_LENGTH));
        var calendar = Calendar.builder()
                .name(name)
                .description(new Description("Mein privater Kalender"))
                .category(Category.PRIVATE)
                .build();

        var saved = repository.saveAndFlush(calendar);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(calendar);
        assertThat(loaded.getId()).isEqualTo(id);
        assertThat(loaded.getName()).isEqualTo(name);
        assertThat(loaded.getDescription()).isEqualTo(calendar.getDescription());
        assertThat(loaded.getCategory()).isEqualTo(Category.PRIVATE);
        assertThat(loaded.getOwnerUser()).isNull();
        assertThat(loaded.getAppointments()).isEmpty();
    }

    @Test
    void ensureCalendarOwnerAndMultipleAppointmentsAreLoaded() {
        var owner = userRepository.save(user("Louis", "louis@example.at"));
        var organizer = userRepository.save(user("Lee", "lee@example.at"));
        var calendar = repository.save(Calendar.builder()
                .name(new CalendarName("Schulkalender"))
                .category(Category.SCHOOL)
                .ownerUser(owner)
                .build());
        var first = appointment("POS Besprechung", organizer);
        var second = appointment("Lerngruppe", organizer);
        calendar.addAppointment(first);
        calendar.addAppointment(second);
        appointmentRepository.save(first);
        appointmentRepository.save(second);
        entityManager.flush();
        entityManager.clear();

        var loaded = repository.findById(calendar.getId()).orElseThrow();

        assertThat(loaded.getOwnerUser().getId()).isEqualTo(owner.getId());
        assertThat(loaded.getAppointments()).extracting(Appointment::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
        assertThat(loaded.getAppointments()).allSatisfy(appointment -> {
            assertThat(appointment.getCalendar().getId()).isEqualTo(loaded.getId());
            assertThat(appointment.getOrganizer().getId()).isEqualTo(organizer.getId());
        });
        assertThat(entityManager.getEntityManager()
                .createNativeQuery("select category from calendars where id = :id", String.class)
                .setParameter("id", calendar.getId())
                .getSingleResult()).isEqualTo("S");
    }

    @Test
    void ensureAppointmentCanMoveBeforeOriginalCalendarIsDeleted() {
        var owner = userRepository.save(user("Louis", "louis@example.at"));
        var original = repository.save(Calendar.builder()
                .name(new CalendarName("Alter Kalender"))
                .category(Category.PRIVATE)
                .ownerUser(owner)
                .build());
        var target = repository.save(Calendar.builder()
                .name(new CalendarName("Neuer Kalender"))
                .category(Category.WORK)
                .ownerUser(owner)
                .build());
        var appointment = appointment("Termin bleibt erhalten", owner);
        original.addAppointment(appointment);
        appointmentRepository.saveAndFlush(appointment);

        target.addAppointment(appointment);
        target.addAppointment(appointment);
        assertThat(original.getAppointments()).isEmpty();
        assertThat(target.getAppointments()).containsExactly(appointment);
        repository.delete(original);
        repository.flush();
        entityManager.clear();

        var loaded = appointmentRepository.findById(appointment.getId()).orElseThrow();

        assertThat(repository.findById(original.getId())).isEmpty();
        assertThat(loaded.getCalendar().getId()).isEqualTo(target.getId());
        assertThat(userRepository.existsById(owner.getId())).isTrue();
        assertThat(repository.findById(target.getId()).orElseThrow().getAppointments())
                .extracting(Appointment::getId).containsExactly(loaded.getId());
    }

    private User user(String name, String email) {
        return User.builder()
                .name(name)
                .email(new EmailAddress(email))
                .passwordHash("test-password-hash")
                .build();
    }

    private Appointment appointment(String name, User organizer) {
        var startsAt = LocalDateTime.of(2026, 12, 12, 9, 0);
        return Appointment.builder()
                .name(new AppointmentName(name))
                .creationTS(LocalDateTime.of(2026, 12, 11, 10, 0))
                .startsAt(startsAt)
                .endsAt(startsAt.plusHours(1))
                .visibility(Visibility.PARTICIPANTS)
                .organizer(organizer)
                .build();
    }
}
