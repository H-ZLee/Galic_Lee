package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.richtypes.MeetingLink;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MeetingLinkMappingTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, 6000})
    void ensureOptionalAndLongMeetingLinksCanBeSavedAndReRead(Integer tokenLength) {
        var organizer = userRepository.save(user("organizer"));
        var calendar = calendarRepository.save(calendar(organizer));
        var appointment = appointment(calendar, organizer);
        var link = tokenLength == null ? null
                : new MeetingLink("https://meet.example.at/room?token=" + "a".repeat(tokenLength));
        appointment.setMeetingLink(link);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded).isNotSameAs(appointment);
        assertThat(loaded.getMeetingLink()).isEqualTo(link);
    }
}
