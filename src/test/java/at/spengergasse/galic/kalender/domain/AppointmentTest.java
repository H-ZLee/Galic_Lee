package at.spengergasse.galic.kalender.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AppointmentTest {

    @Test
    void ensureInvitationCannotBelongToTwoAppointments() {
        var first = Appointment.builder().build();
        var second = Appointment.builder().build();
        var participation = Participation.builder().build();
        first.addInvitation(participation);

        assertThatIllegalArgumentException().isThrownBy(() -> second.addInvitation(participation));
        assertThat(participation.getAppointment()).isSameAs(first);
        assertThat(first.getInvitations()).containsExactly(participation);
        assertThat(second.getInvitations()).isEmpty();
    }
}
