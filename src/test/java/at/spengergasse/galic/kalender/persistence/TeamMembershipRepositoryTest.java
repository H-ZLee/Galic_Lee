package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Team;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class TeamMembershipRepositoryTest {

    @Autowired
    private TeamMembershipRepository repository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Team team;
    private User member;

    @BeforeEach
    void setUp() {
        var administrator = userRepository.save(user("administrator"));
        member = userRepository.save(user("member"));
        team = teamRepository.saveAndFlush(team(administrator));
    }

    @Test
    void ensureSaveAndReReadWorks() {
        var membership = membership(member, TeamRole.MEMBER);
        team.addMembership(membership);
        var saved = repository.saveAndFlush(membership);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(membership);
        assertThat(loaded.getTeam().getId()).isEqualTo(team.getId());
        assertThat(loaded.getMember().getId()).isEqualTo(member.getId());
        assertThat(loaded.getRole()).isEqualTo(TeamRole.MEMBER);
        assertThat(loaded.getJoinedAt()).isEqualTo(INVITED_AT);
        assertThat(entityManager.getEntityManager()
                .createNativeQuery("select team_role from team_memberships where id = :id", String.class)
                .setParameter("id", id).getSingleResult()).isEqualTo("M");
    }

    @ParameterizedTest
    @ValueSource(strings = {"team", "member", "role", "joinedAt"})
    void ensureRequiredFieldsAreValidated(String field) {
        var membership = membership(member, TeamRole.MEMBER);
        membership.setTeam(team);
        switch (field) {
            case "team" -> membership.setTeam(null);
            case "member" -> membership.setMember(null);
            case "role" -> membership.setRole(null);
            case "joinedAt" -> membership.setJoinedAt(null);
            default -> throw new IllegalArgumentException(field);
        }

        assertThatThrownBy(() -> repository.saveAndFlush(membership))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void ensureUserCanOnlyJoinSameTeamOnce() {
        var first = membership(member, TeamRole.MEMBER);
        first.setTeam(team);
        repository.saveAndFlush(first);
        var duplicate = membership(member, TeamRole.ADMIN);
        duplicate.setTeam(team);

        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
