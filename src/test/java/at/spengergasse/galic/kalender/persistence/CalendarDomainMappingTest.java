package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Attachment;
import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.Participation;
import at.spengergasse.galic.kalender.domain.Reminder;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import at.spengergasse.galic.kalender.domain.enums.Category;
import at.spengergasse.galic.kalender.domain.enums.Frequency;
import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import at.spengergasse.galic.kalender.domain.enums.ReminderChannel;
import at.spengergasse.galic.kalender.domain.enums.Status;
import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import at.spengergasse.galic.kalender.domain.enums.Visibility;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import at.spengergasse.galic.kalender.domain.richtypes.MeetingLink;
import at.spengergasse.galic.kalender.domain.valueobjects.Address;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import at.spengergasse.galic.kalender.domain.valueobjects.RecurrenceRule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CalendarDomainMappingTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void ensureCompleteCalendarDomainCanBeSavedAndReRead() {
        var organizer = userRepository.save(user("organizer"));
        var invitee = userRepository.save(user("invitee"));
        var team = team(organizer);
        team.addMembership(membership(invitee, TeamRole.MEMBER));
        teamRepository.saveAndFlush(team);
        var calendar = Calendar.builder()
                .name(new CalendarName("Projektkalender"))
                .category(Category.WORK)
                .build();
        team.addCalendar(calendar);
        calendarRepository.save(calendar);
        var appointment = appointment(calendar, organizer);
        var address = new Address("Spengergasse", "20", "1050", "Wien", "Österreich",
                new Coordinates(new Longitude(16.37), new Latitude(48.21)));
        var recurrence = new RecurrenceRule(Frequency.WEEKLY, 2, STARTS_AT.plusMonths(3));
        var meetingLink = new MeetingLink("https://meet.example.at/project");
        appointment.setLocation(address);
        appointment.setRecurrence(recurrence);
        appointment.setMeetingLink(meetingLink);
        appointment.setVisibility(Visibility.TEAM);
        appointment.setTeamAppointment(true);
        var participation = participation(invitee, ParticipationRequirement.MANDATORY);
        participation.setStatus(Status.ACCEPTED);
        participation.setAttendanceMode(AttendanceMode.REMOTE);
        participation.setRespondedAt(INVITED_AT.plusMinutes(10));
        appointment.addInvitation(participation);
        var reminder = Reminder.builder()
                .recipient(invitee)
                .minutesBeforeStart(15)
                .channel(ReminderChannel.EMAIL)
                .enabled(true)
                .build();
        appointment.addReminder(reminder);
        var attachment = Attachment.builder()
                .uploadedBy(organizer)
                .fileName("agenda.pdf")
                .storageReference("uploads/agenda.pdf")
                .mimeType("application/pdf")
                .sizeBytes(1234L)
                .uploadedAt(INVITED_AT.plusMinutes(5))
                .build();
        appointment.addAttachment(attachment);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded).isNotSameAs(appointment);
        assertThat(loaded.getOrganizer().getId()).isEqualTo(organizer.getId());
        assertThat(loaded.getCalendar().getId()).isEqualTo(calendar.getId());
        assertThat(loaded.getCalendar().getOwnerTeam().getId()).isEqualTo(team.getId());
        assertThat(loaded.getCalendar().getOwnerTeam().getMemberships()).hasSize(2);
        assertThat(loaded.getCalendar().getOwnerTeam().getMemberships()).allSatisfy(membership ->
                assertThat(membership.getTeam().getId()).isEqualTo(team.getId()));
        assertThat(loaded.getLocation()).isEqualTo(address);
        assertThat(loaded.getRecurrence()).isEqualTo(recurrence);
        assertThat(loaded.getMeetingLink()).isEqualTo(meetingLink);
        assertThat(loaded.getVisibility()).isEqualTo(Visibility.TEAM);
        assertThat(loaded.isTeamAppointment()).isTrue();
        assertThat(loaded.getMandatoryInvitees()).extracting(User::getId).containsExactly(invitee.getId());
        assertThat(loaded.getInvitations()).extracting(Participation::getStatus).containsExactly(Status.ACCEPTED);
        assertThat(loaded.getReminders()).hasSize(1);
        assertThat(loaded.getReminders().getFirst().getRecipient().getId()).isEqualTo(invitee.getId());
        assertThat(loaded.getReminders().getFirst().getChannel()).isEqualTo(ReminderChannel.EMAIL);
        assertThat(loaded.getAttachments()).hasSize(1);
        assertThat(loaded.getAttachments().getFirst().getUploadedBy().getId()).isEqualTo(organizer.getId());
        assertThat(loaded.getAttachments().getFirst().getStorageReference()).isEqualTo("uploads/agenda.pdf");
    }
}
