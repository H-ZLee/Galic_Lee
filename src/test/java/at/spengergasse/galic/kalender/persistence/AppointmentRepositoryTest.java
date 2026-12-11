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
import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest(showSql = true)
class AppointmentRepositoryTest {

    private @Autowired AppointmentRepository appointmentRepository;

    @Test
    void ensureSaveAndReReadWorks() {
        // give / arrange
        var appointment = Appointment.builder()
                .name(new AppointmentName("Name 1"))
                .description(new Description("Bla Bla Bla"))
                .creationTS(java.time.LocalDateTime.now())
                .coordinate(new Coordinates(new Longitude(67.7), new Latitude(48.5)))
                .build();

        // when / act
        var saved = appointmentRepository.save(appointment);

        // then / assert
        assertThat(saved).isSameAs(appointment);
        assertThat(saved.getId()).isNotNull();

        //and
        var read = appointmentRepository.findById(saved.getId());

        //then
        assertThat(read).contains(saved);



        var appointments = appointmentRepository.findAllByNameLike(new AppointmentName("N%"));

        assertThat(appointments).isNotNull();
        assertThat(appointments).contains(saved);
    }

}