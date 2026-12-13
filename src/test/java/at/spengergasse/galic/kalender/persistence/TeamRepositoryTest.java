package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.Team;
import at.spengergasse.galic.kalender.domain.TeamMembership;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.Category;
import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class TeamRepositoryTest {

    @Autowired
    private TeamRepository repository;

    @Autowired
    private TeamMembershipRepository membershipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(user("owner"));
    }

    @Test
    void ensureSaveAndReReadCascadesMemberships() {
        var member = userRepository.save(user("member"));
        var team = team(owner);
        var membership = membership(member, TeamRole.MEMBER);
        team.addMembership(membership);
        team.addMembership(membership);
        var saved = repository.saveAndFlush(team);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(team);
        assertThat(loaded.getName()).isEqualTo(team.getName());
        assertThat(loaded.getDescription()).isEqualTo(team.getDescription());
        assertThat(loaded.getMemberships()).hasSize(2);
        assertThat(loaded.getMemberships()).extracting(TeamMembership::getRole)
                .containsExactlyInAnyOrder(TeamRole.ADMIN, TeamRole.MEMBER);
        assertThat(loaded.getMemberships()).allSatisfy(entry -> {
            assertThat(entry.getId()).isNotNull();
            assertThat(entry.getTeam().getId()).isEqualTo(id);
        });
    }

    @Test
    void ensureTeamNeedsAtLeastOneMembership() {
        var team = Team.builder().name("Leeres Team").build();

        assertThatThrownBy(() -> repository.saveAndFlush(team))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureRemovingMembershipKeepsUserAndOtherMembership() {
        var member = userRepository.save(user("member"));
        var team = team(owner);
        var membership = membership(member, TeamRole.MEMBER);
        team.addMembership(membership);
        repository.saveAndFlush(team);
        var membershipId = membership.getId();
        entityManager.clear();
        var loaded = repository.findById(team.getId()).orElseThrow();
        var toRemove = loaded.getMemberships().stream()
                .filter(entry -> entry.getId().equals(membershipId)).findFirst().orElseThrow();
        loaded.removeMembership(toRemove);
        repository.flush();
        entityManager.clear();

        assertThat(membershipRepository.findById(membershipId)).isEmpty();
        assertThat(userRepository.existsById(member.getId())).isTrue();
        assertThat(repository.findById(team.getId()).orElseThrow().getMemberships()).hasSize(1);
    }

    @Test
    void ensureTeamCalendarAndAppointmentsSurviveMovingCalendarAndDeletingOldTeam() {
        var original = repository.save(team(owner));
        var target = repository.save(team(owner));
        target.setName("Neues Team");
        var calendar = Calendar.builder()
                .name(new CalendarName("Teamkalender"))
                .category(Category.WORK)
                .build();
        original.addCalendar(calendar);
        calendarRepository.save(calendar);
        var appointment = appointmentRepository.save(appointment(calendar, owner));
        appointment.setTeamAppointment(true);
        entityManager.flush();
        var originalMembershipId = original.getMemberships().getFirst().getId();
        entityManager.clear();

        var loadedCalendar = calendarRepository.findById(calendar.getId()).orElseThrow();
        assertThat(loadedCalendar.getOwnerUser()).isNull();
        assertThat(loadedCalendar.getOwnerTeam().getId()).isEqualTo(original.getId());
        var loadedTarget = repository.findById(target.getId()).orElseThrow();
        loadedTarget.addCalendar(loadedCalendar);
        loadedTarget.addCalendar(loadedCalendar);
        repository.deleteById(original.getId());
        repository.flush();
        entityManager.clear();

        assertThat(repository.findById(original.getId())).isEmpty();
        assertThat(membershipRepository.findById(originalMembershipId)).isEmpty();
        assertThat(userRepository.existsById(owner.getId())).isTrue();
        assertThat(calendarRepository.findById(calendar.getId()).orElseThrow().getOwnerTeam().getId())
                .isEqualTo(target.getId());
        assertThat(repository.findById(target.getId()).orElseThrow().getCalendars())
                .extracting(Calendar::getId).containsExactly(calendar.getId());
        assertThat(appointmentRepository.findById(appointment.getId()).orElseThrow().isTeamAppointment()).isTrue();
    }
}
