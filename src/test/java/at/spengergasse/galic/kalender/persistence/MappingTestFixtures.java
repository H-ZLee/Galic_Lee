package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Appointment;
import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.Participation;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.Team;
import at.spengergasse.galic.kalender.domain.TeamMembership;
import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import at.spengergasse.galic.kalender.domain.enums.Category;
import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import at.spengergasse.galic.kalender.domain.enums.Status;
import at.spengergasse.galic.kalender.domain.enums.Visibility;
import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import at.spengergasse.galic.kalender.domain.richtypes.EmailAddress;

import java.time.LocalDateTime;

final class MappingTestFixtures {

    static final LocalDateTime INVITED_AT = LocalDateTime.of(2026, 12, 13, 10, 0);
    static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 12, 14, 14, 0);

    private MappingTestFixtures() {
    }

    static User user(String name) {
        return User.builder()
                .name(name)
                .email(new EmailAddress(name + "@example.at"))
                .passwordHash("test-password-hash")
                .build();
    }

    static Calendar calendar(User owner) {
        return Calendar.builder()
                .name(new CalendarName("Schulkalender"))
                .category(Category.SCHOOL)
                .ownerUser(owner)
                .build();
    }

    static Appointment appointment(Calendar calendar, User organizer) {
        return Appointment.builder()
                .name(new AppointmentName("POS Besprechung"))
                .startsAt(STARTS_AT)
                .endsAt(STARTS_AT.plusHours(1))
                .creationTS(INVITED_AT)
                .visibility(Visibility.PARTICIPANTS)
                .calendar(calendar)
                .organizer(organizer)
                .build();
    }

    static Team team(User member) {
        var team = Team.builder()
                .name("POS Team")
                .description(new Description("Unser Schulprojekt"))
                .build();
        team.addMembership(membership(member, TeamRole.ADMIN));
        return team;
    }

    static TeamMembership membership(User member, TeamRole role) {
        return TeamMembership.builder()
                .member(member)
                .role(role)
                .joinedAt(INVITED_AT)
                .build();
    }

    static Participation participation(User invitee, ParticipationRequirement requirement) {
        return Participation.builder()
                .invitee(invitee)
                .requirement(requirement)
                .status(Status.PENDING)
                .attendanceMode(AttendanceMode.ON_SITE)
                .invitedAt(INVITED_AT)
                .build();
    }
}
