package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.enums.Visibility;
import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue
    private Long id;

    @Valid
    @NotNull
    @Column(name = "appointment_name", nullable = false, length = AppointmentName.MAX_LENGTH)
    private AppointmentName name;

    @Valid
    @Column(name = "description", length = Description.MAX_LENGTH)
    private Description description;

    @NotNull
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @NotNull
    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(name = "important", nullable = false)
    private boolean important;

    @NotNull
    @Column(name = "visibility", nullable = false, length = 1)
    private Visibility visibility;

    @Column(name = "team_appointment", nullable = false)
    private boolean teamAppointment;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;

    @Valid
    @Embedded
    private Coordinates coordinate;

    @NotNull
    @Column(name = "creation_ts", nullable = false)
    private LocalDateTime creationTS;

    @Transient
    public Duration getDuration() {
        return startsAt == null || endsAt == null ? null : Duration.between(startsAt, endsAt);
    }

    @AssertTrue(message = "Appointment must end after it starts!")
    public boolean isPeriodValid() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
