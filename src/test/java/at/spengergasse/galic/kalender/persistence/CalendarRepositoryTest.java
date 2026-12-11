package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CalendarRepositoryTest {

    @Autowired
    private CalendarRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void ensureSaveAndReReadWorksWithMaximumNameLength() {
        var name = new CalendarName("K".repeat(CalendarName.MAX_LENGTH));
        var calendar = Calendar.builder().name(name).build();

        var saved = repository.saveAndFlush(calendar);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(calendar);
        assertThat(loaded.getId()).isEqualTo(id);
        assertThat(loaded.getName()).isEqualTo(name);
    }
}
