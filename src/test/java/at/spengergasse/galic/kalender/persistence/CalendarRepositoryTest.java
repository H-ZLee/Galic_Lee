package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.richtypes.*;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest(showSql = true)
class CalendarRepositoryTest {

    private @Autowired CalendarRepository repository;

    @Test
    void ensureSaveAndReReadWorks() {
        // give / arrange
        var entity = Calendar.builder()
                .name(new CalendarName("Name 1"))
              .build();

        // when / act
        var saved = repository.save(entity);

        // then / assert
        assertThat(saved).isSameAs(entity);
        assertThat(saved.getId()).isNotNull();

        //and
        var read = repository.findById(saved.getId());
    }

}