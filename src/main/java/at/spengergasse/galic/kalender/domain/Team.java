package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.richtypes.Description;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue
    private Long id;

    @NotBlank
    @Size(max = 128)
    @Column(name = "team_name", nullable = false, length = 128)
    private String name;

    @Valid
    @Column(name = "description", length = Description.MAX_LENGTH)
    private Description description;

    @Builder.Default
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @NotEmpty
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TeamMembership> memberships = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "ownerTeam")
    private List<Calendar> calendars = new ArrayList<>();

    public List<TeamMembership> getMemberships() {
        return Collections.unmodifiableList(memberships);
    }

    public void addMembership(TeamMembership membership) {
        ensureNotNull(membership);
        if (membership.getTeam() != null && membership.getTeam() != this) {
            throw new IllegalArgumentException("Membership already belongs to another team!");
        }
        membership.setTeam(this);
        if (!memberships.contains(membership)) {
            memberships.add(membership);
        }
    }

    public void removeMembership(TeamMembership membership) {
        ensureNotNull(membership);
        if (memberships.contains(membership)) {
            if (memberships.size() == 1) {
                throw new IllegalArgumentException("Team must keep at least one member!");
            }
            memberships.remove(membership);
            membership.setTeam(null);
        }
    }

    public void addCalendar(Calendar calendar) {
        ensureNotNull(calendar);
        var previousTeam = calendar.getOwnerTeam();
        if (previousTeam != null && previousTeam != this) {
            previousTeam.getCalendars().remove(calendar);
        }
        calendar.setOwnerTeam(this);
        if (!calendars.contains(calendar)) {
            calendars.add(calendar);
        }
    }
}
