package at.spengergasse.galic.kalender.domain.valueobjects;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MeetingRoomTest {

    @Test
    void ensureBuilderCreatesValueObjectWithBasementAndMinimumCapacity() {
        var room = MeetingRoom.builder()
                .building("B-Trakt")
                .roomName("B-01")
                .floor(-1)
                .capacity(1)
                .build();

        assertThat(room.getBuilding()).isEqualTo("B-Trakt");
        assertThat(room.getRoomName()).isEqualTo("B-01");
        assertThat(room.getFloor()).isEqualTo(-1);
        assertThat(room.getCapacity()).isEqualTo(1);
        assertThat(room).isEqualTo(new MeetingRoom("B-Trakt", "B-01", -1, 1));
        assertThat(room.hashCode()).isEqualTo(new MeetingRoom("B-Trakt", "B-01", -1, 1).hashCode());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void ensureBuildingAndRoomNameAreRequired(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom(value, "B-01", 0, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom("B-Trakt", value, 0, 1));
    }

    @Test
    void ensureFloorAndCapacityAreRequired() {
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom("B-Trakt", "B-01", null, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom("B-Trakt", "B-01", 0, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void ensureCapacityMustBePositive(int capacity) {
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom("B-Trakt", "B-01", 0, capacity));
    }

    @Test
    void ensureNameLengthMatchesColumnLimit() {
        var maximum = "R".repeat(MeetingRoom.MAX_NAME_LENGTH);
        assertThat(new MeetingRoom(maximum, maximum, 0, 1).getRoomName()).isEqualTo(maximum);
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom(maximum + "R", "B-01", 0, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingRoom("B-Trakt", maximum + "R", 0, 1));
    }
}
