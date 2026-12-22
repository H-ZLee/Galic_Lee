package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.enums.Visibility;
import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.richtypes.MeetingLink;
import at.spengergasse.galic.kalender.domain.valueobjects.Location;
import at.spengergasse.galic.kalender.domain.valueobjects.RecurrenceRule;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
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
import java.util.ArrayList;
import java.util.List;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;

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
    private Location location;

    @Valid
    @Embedded
    private RecurrenceRule recurrence;

    @Valid
    @Lob
    @Column(name = "meeting_link")
    private MeetingLink meetingLink;

    @NotNull
    @Column(name = "creation_ts", nullable = false)
    private LocalDateTime creationTS;

    @Builder.Default
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Participation> invitations = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reminder> reminders = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Attachment> attachments = new ArrayList<>();

    public void addAttachment(Attachment attachment) {
        ensureNotNull(attachment);
        if (attachment.getAppointment() != null && attachment.getAppointment() != this) {
            throw new IllegalArgumentException("Attachment already belongs to another appointment!");
        }
        attachment.setAppointment(this);
        if (!attachments.contains(attachment)) {
            attachments.add(attachment);
        }
    }

    public void removeAttachment(Attachment attachment) {
        if (attachments.remove(ensureNotNull(attachment))) {
            attachment.setAppointment(null);
        }
    }

    public void addReminder(Reminder reminder) {
        ensureNotNull(reminder);
        if (reminder.getAppointment() != null && reminder.getAppointment() != this) {
            throw new IllegalArgumentException("Reminder already belongs to another appointment!");
        }
        reminder.setAppointment(this);
        if (!reminders.contains(reminder)) {
            reminders.add(reminder);
        }
    }

    public void removeReminder(Reminder reminder) {
        if (reminders.remove(ensureNotNull(reminder))) {
            reminder.setAppointment(null);
        }
    }

    public void addInvitation(Participation participation) {
        ensureNotNull(participation);
        if (participation.getAppointment() != null && participation.getAppointment() != this) {
            throw new IllegalArgumentException("Invitation already belongs to another appointment!");
        }
        participation.setAppointment(this);
        if (!invitations.contains(participation)) {
            invitations.add(participation);
        }
    }

    public void removeInvitation(Participation participation) {
        if (invitations.remove(ensureNotNull(participation))) {
            participation.setAppointment(null);
        }
    }

    @Transient
    public List<User> getMandatoryInvitees() {
        return invitations.stream()
                .filter(invitation -> invitation.getRequirement() == ParticipationRequirement.MANDATORY)
                .map(Participation::getInvitee)
                .toList();
    }

    @Transient
    public List<User> getOptionalInvitees() {
        return invitations.stream()
                .filter(invitation -> invitation.getRequirement() == ParticipationRequirement.OPTIONAL)
                .map(Participation::getInvitee)
                .toList();
    }

    @Transient
    public Duration getDuration() {
        return startsAt == null || endsAt == null ? null : Duration.between(startsAt, endsAt);
    }

    @AssertTrue(message = "Appointment must end after it starts!")
    public boolean isPeriodValid() {
        return startsAt == null || endsAt == null || endsAt.isAfter(startsAt);
    }
}
