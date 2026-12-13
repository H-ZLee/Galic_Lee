package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import at.spengergasse.galic.kalender.domain.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "participations", uniqueConstraints = @UniqueConstraint(
        name = "uk_participation_appointment_invitee", columnNames = {"appointment_id", "invitee_id"}))
public class Participation {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitee_id", nullable = false)
    private User invitee;

    @NotNull
    @Column(name = "participation_requirement", nullable = false, length = 1)
    private ParticipationRequirement requirement;

    @NotNull
    @Column(name = "participation_status", nullable = false, length = 1)
    private Status status;

    @NotNull
    @Column(name = "attendance_mode", nullable = false, length = 1)
    private AttendanceMode attendanceMode;

    @NotNull
    @Column(name = "invited_at", nullable = false)
    private LocalDateTime invitedAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "proposed_starts_at")
    private LocalDateTime proposedStartsAt;

    @Column(name = "proposed_ends_at")
    private LocalDateTime proposedEndsAt;

    @Size(max = 4096)
    @Column(name = "change_reason", length = 4096)
    private String changeReason;

    @AssertTrue(message = "A proposed period needs both bounds and must end after it starts!")
    public boolean isProposedPeriodValid() {
        if (proposedStartsAt == null && proposedEndsAt == null) {
            return true;
        }
        return proposedStartsAt != null && proposedEndsAt != null && proposedEndsAt.isAfter(proposedStartsAt);
    }
}
