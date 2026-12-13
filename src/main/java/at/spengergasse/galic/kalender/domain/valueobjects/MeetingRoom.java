package at.spengergasse.galic.kalender.domain.valueobjects;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static at.spengergasse.galic.kalender.foundation.Ensurer.*;

@Embeddable
@DiscriminatorValue("ROOM")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(callSuper = false)
public class MeetingRoom extends Location {

    public static final int MAX_NAME_LENGTH = 128;

    @NotBlank
    @Size(max = MAX_NAME_LENGTH)
    @Column(name = "room_building", length = MAX_NAME_LENGTH)
    private String building;

    @NotBlank
    @Size(max = MAX_NAME_LENGTH)
    @Column(name = "room_name", length = MAX_NAME_LENGTH)
    private String roomName;

    @NotNull
    @Column(name = "room_floor")
    private Integer floor;

    @NotNull
    @Min(1)
    @Column(name = "room_capacity")
    private Integer capacity;

    @Builder
    public MeetingRoom(String building, String roomName, Integer floor, Integer capacity) {
        this.building = ensureMaxLength(ensureNotBlank(building), MAX_NAME_LENGTH);
        this.roomName = ensureMaxLength(ensureNotBlank(roomName), MAX_NAME_LENGTH);
        this.floor = ensureNotNull(floor);
        this.capacity = ensureNotNull(capacity);
        if (capacity < 1) {
            throw new IllegalArgumentException("Meeting room capacity must be at least one!");
        }
    }
}
