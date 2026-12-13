package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.Calendar;
import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import at.spengergasse.galic.kalender.domain.valueobjects.Address;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import at.spengergasse.galic.kalender.domain.valueobjects.MeetingRoom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.List;

import static at.spengergasse.galic.kalender.persistence.MappingTestFixtures.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class LocationMappingTest {

    @Autowired
    private AppointmentRepository repository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Calendar calendar;
    private User organizer;

    @BeforeEach
    void setUp() {
        organizer = userRepository.save(user("organizer"));
        calendar = calendarRepository.save(calendar(organizer));
    }

    @Test
    void ensureRoomAddressAndAbsentLocationCanBeStoredTogether() {
        var room = new MeetingRoom("B-Trakt", "B-01", -1, 1);
        var coordinates = new Coordinates(new Longitude(16.37), new Latitude(48.21));
        var address = new Address("Spengergasse", "20", "1050", "Wien", "Österreich", coordinates);
        var atRoom = appointment(calendar, organizer);
        atRoom.setLocation(room);
        var atAddress = appointment(calendar, organizer);
        atAddress.setLocation(address);
        var withoutLocation = appointment(calendar, organizer);
        repository.saveAllAndFlush(List.of(atRoom, atAddress, withoutLocation));
        entityManager.clear();

        var loadedRoom = repository.findById(atRoom.getId()).orElseThrow().getLocation();
        var loadedAddress = repository.findById(atAddress.getId()).orElseThrow().getLocation();

        assertThat(loadedRoom).isInstanceOf(MeetingRoom.class).isEqualTo(room);
        assertThat(loadedAddress).isInstanceOf(Address.class).isEqualTo(address);
        assertThat(((Address) loadedAddress).getCoordinates()).isEqualTo(coordinates);
        assertThat(repository.findById(withoutLocation.getId()).orElseThrow().getLocation()).isNull();
        var addressColumnsForRoom = (Object[]) entityManager.getEntityManager()
                .createNativeQuery("select address_street, address_longitude, address_latitude from appointments where id = :id")
                .setParameter("id", atRoom.getId()).getSingleResult();
        assertThat(addressColumnsForRoom).containsOnlyNulls();
        var roomColumnsForAddress = (Object[]) entityManager.getEntityManager()
                .createNativeQuery("select room_name, room_floor, room_capacity from appointments where id = :id")
                .setParameter("id", atAddress.getId()).getSingleResult();
        assertThat(roomColumnsForAddress).containsOnlyNulls();
    }

    @Test
    void ensureAddressCanBeSavedWithoutCoordinates() {
        var address = new Address("Spengergasse", "20", "1050", "Wien", "Österreich", null);
        var appointment = appointment(calendar, organizer);
        appointment.setLocation(address);
        repository.saveAndFlush(appointment);
        entityManager.clear();

        var loaded = repository.findById(appointment.getId()).orElseThrow();

        assertThat(loaded.getLocation()).isInstanceOf(Address.class).isEqualTo(address);
        assertThat(((Address) loaded.getLocation()).getCoordinates()).isNull();
    }

    @Test
    void ensureReplacingAddressWithRoomClearsOldAddressColumns() {
        var appointment = appointment(calendar, organizer);
        appointment.setLocation(new Address("Spengergasse", "20", "1050", "Wien", "Österreich",
                new Coordinates(new Longitude(16.37), new Latitude(48.21))));
        repository.saveAndFlush(appointment);
        entityManager.clear();
        var loaded = repository.findById(appointment.getId()).orElseThrow();
        var room = new MeetingRoom("B-Trakt", "B-602", 6, 12);
        loaded.setLocation(room);
        repository.flush();
        entityManager.clear();

        assertThat(repository.findById(appointment.getId()).orElseThrow().getLocation()).isEqualTo(room);
        var oldColumns = (Object[]) entityManager.getEntityManager()
                .createNativeQuery("select address_street, address_city, address_longitude, address_latitude from appointments where id = :id")
                .setParameter("id", appointment.getId()).getSingleResult();
        assertThat(oldColumns).containsOnlyNulls();
    }

    @Test
    void ensureLocationCanBeRemovedWithoutDeletingAppointment() {
        var appointment = appointment(calendar, organizer);
        appointment.setLocation(new MeetingRoom("B-Trakt", "B-602", 6, 12));
        repository.saveAndFlush(appointment);
        entityManager.clear();
        repository.findById(appointment.getId()).orElseThrow().setLocation(null);
        repository.flush();
        entityManager.clear();

        assertThat(repository.findById(appointment.getId()).orElseThrow().getLocation()).isNull();
    }
}
