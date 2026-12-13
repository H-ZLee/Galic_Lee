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
import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import at.spengergasse.galic.kalender.domain.valueobjects.Address;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class AppointmentRepositoryTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void ensureSaveAndReReadWorks() {
        var appointment = appointment("Name 1");
        var saved = repository.saveAndFlush(appointment);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(appointment);
        assertThat(loaded.getId()).isEqualTo(id);
        assertThat(loaded.getName()).isEqualTo(appointment.getName());
        assertThat(loaded.getDescription()).isEqualTo(appointment.getDescription());
        assertThat(loaded.getCreationTS()).isEqualTo(appointment.getCreationTS());
        assertThat(loaded.getLocation()).isEqualTo(appointment.getLocation());
        assertThat(loaded.getStartsAt()).isEqualTo(appointment.getStartsAt());
        assertThat(loaded.getEndsAt()).isEqualTo(appointment.getEndsAt());
        assertThat(loaded.getDuration()).isEqualTo(Duration.ofMinutes(90));
        assertThat(loaded.isImportant()).isTrue();
        assertThat(loaded.isTeamAppointment()).isFalse();
        assertThat(loaded.getVisibility()).isEqualTo(Visibility.PARTICIPANTS);
        assertThat(loaded.getCalendar().getId()).isEqualTo(appointment.getCalendar().getId());
        assertThat(loaded.getOrganizer().getId()).isEqualTo(appointment.getOrganizer().getId());
        assertThat(entityManager.getEntityManager()
                .createNativeQuery("select visibility from appointments where id = :id", String.class)
                .setParameter("id", id)
                .getSingleResult()).isEqualTo("I");
    }

    @Test
    void ensureNameLikeQueryOnlyReturnsMatchingAppointments() {
        var matching = repository.save(appointment("Name 1"));
        repository.save(appointment("Besprechung"));
        repository.flush();
        entityManager.clear();

        var appointments = repository.findAllByNameLike(new AppointmentName("N%"));

        assertThat(appointments).extracting(Appointment::getId).containsExactly(matching.getId());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -15})
    void ensureEndAtOrBeforeStartIsRejected(int minutesAfterStart) {
        var appointment = appointment("Ungültiger Zeitraum");
        appointment.setEndsAt(appointment.getStartsAt().plusMinutes(minutesAfterStart));

        assertThatThrownBy(() -> repository.saveAndFlush(appointment))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureMissingOrganizerIsRejected() {
        var appointment = appointment("Termin ohne Organisator");
        appointment.setOrganizer(null);

        assertThatThrownBy(() -> repository.saveAndFlush(appointment))
                .isInstanceOf(ConstraintViolationException.class);
    }

    private Appointment appointment(String name) {
        var organizer = userRepository.save(User.builder()
                .name("Louis Galic")
                .email(new EmailAddress("louis@example.at"))
                .passwordHash("test-password-hash")
                .build());
        var calendar = calendarRepository.save(Calendar.builder()
                .name(new CalendarName("Schulkalender"))
                .category(Category.SCHOOL)
                .ownerUser(organizer)
                .build());
        var startsAt = LocalDateTime.of(2026, 12, 12, 23, 30);

        return Appointment.builder()
                .name(new AppointmentName(name))
                .description(new Description("Besprechung im Kalender"))
                .creationTS(LocalDateTime.of(2026, 12, 11, 10, 0))
                .startsAt(startsAt)
                .endsAt(startsAt.plusMinutes(90))
                .important(true)
                .visibility(Visibility.PARTICIPANTS)
                .organizer(organizer)
                .calendar(calendar)
                .location(Address.builder()
                        .street("Spengergasse")
                        .houseNumber("20")
                        .postalCode("1050")
                        .city("Wien")
                        .country("Österreich")
                        .coordinates(new Coordinates(new Longitude(16.37), new Latitude(48.21)))
                        .build())
                .build();
    }
}
