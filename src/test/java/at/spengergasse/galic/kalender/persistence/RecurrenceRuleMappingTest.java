package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.Frequency;
import at.spengergasse.galic.kalender.domain.valueobjects.RecurrenceRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RecurrenceRuleMappingTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Calendar calendar;
    private User organizer;

    @BeforeEach
    void setUp() {
        organizer = userRepository.save(user("organizer"));
        calendar = calendarRepository.save(calendar(organizer));
    }

    @Test
    void ensureRuleCanBeSavedAndReRead() {
        var rule = new RecurrenceRule(Frequency.WEEKLY, 2, STARTS_AT.plusMonths(3));
        var appointment = appointment(calendar, organizer);
        appointment.setRecurrence(rule);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded).isNotSameAs(appointment);
        assertThat(loaded.getRecurrence()).isEqualTo(rule);
    }

    @Test
    void ensureRuleWithoutEndCanBeSavedAndReRead() {
        var rule = new RecurrenceRule(Frequency.DAILY, 1, null);
        var appointment = appointment(calendar, organizer);
        appointment.setRecurrence(rule);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getRecurrence()).isEqualTo(rule);
        assertThat(loaded.getRecurrence().until()).isNull();
    }

    @Test
    void ensureAppointmentWithoutRecurrenceCanBeSavedAndReRead() {
        var appointment = appointment(calendar, organizer);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getRecurrence()).isNull();
    }
}
