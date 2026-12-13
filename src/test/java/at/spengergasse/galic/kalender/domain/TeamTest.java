package at.spengergasse.galic.kalender.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamTest {

    @Test
    void ensureLastMembershipCannotBeRemoved() {
        var team = Team.builder().build();
        var membership = TeamMembership.builder().build();
        team.addMembership(membership);

        assertThatIllegalArgumentException().isThrownBy(() -> team.removeMembership(membership));
        assertThat(team.getMemberships()).containsExactly(membership);
        assertThat(membership.getTeam()).isSameAs(team);
        assertThatThrownBy(() -> team.getMemberships().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void ensureMembershipCannotBeSharedBetweenTeams() {
        var first = Team.builder().build();
        var second = Team.builder().build();
        var membership = TeamMembership.builder().build();
        first.addMembership(membership);

        assertThatIllegalArgumentException().isThrownBy(() -> second.addMembership(membership));
        assertThat(membership.getTeam()).isSameAs(first);
        assertThat(first.getMemberships()).containsExactly(membership);
        assertThat(second.getMemberships()).isEmpty();
    }
}
