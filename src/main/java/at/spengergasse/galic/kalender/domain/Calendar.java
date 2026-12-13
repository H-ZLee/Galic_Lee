package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.enums.Category;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "calendars")
public class Calendar {

    @Id
    @GeneratedValue
    private Long id;

    @Valid
    @NotNull
    @Column(name = "calendar_name", nullable = false, length = CalendarName.MAX_LENGTH)
    private CalendarName name;

    @Valid
    @Column(name = "description", length = Description.MAX_LENGTH)
    private Description description;

    @NotNull
    @Column(name = "category", nullable = false, length = 1)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id")
    private User ownerUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_team_id")
    private Team ownerTeam;

    @Builder.Default
    @OneToMany(mappedBy = "calendar")
    private List<Appointment> appointments = new ArrayList<>();

    public void addAppointment(Appointment appointment) {
        ensureNotNull(appointment);
        var previousCalendar = appointment.getCalendar();
        if (previousCalendar != null && previousCalendar != this) {
            previousCalendar.getAppointments().remove(appointment);
        }
        appointment.setCalendar(this);
        if (!appointments.contains(appointment)) {
            appointments.add(appointment);
        }
    }
}
