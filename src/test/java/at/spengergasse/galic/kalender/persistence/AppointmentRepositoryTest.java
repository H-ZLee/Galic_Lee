package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AppointmentRepositoryTest {

    @Autowired
    private AppointmentRepository repository;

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
        assertThat(loaded.getCoordinate()).isEqualTo(appointment.getCoordinate());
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

    private Appointment appointment(String name) {
        return Appointment.builder()
                .name(new AppointmentName(name))
                .description(new Description("Besprechung im Kalender"))
                .creationTS(LocalDateTime.of(2026, 12, 11, 10, 0))
                .coordinate(new Coordinates(new Longitude(16.37), new Latitude(48.21)))
                .build();
    }
}
