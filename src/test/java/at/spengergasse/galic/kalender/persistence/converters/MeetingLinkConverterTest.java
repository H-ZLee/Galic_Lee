package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.MeetingLink;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MeetingLinkConverterTest {

    private final MeetingLinkConverter converter = new MeetingLinkConverter();

    @Test
    void ensureNullIsMappedInBothDirections() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void ensureMeetingLinkRoundTripWorks() {
        var link = new MeetingLink("https://meet.example.at/room");

        assertThat(converter.convertToDatabaseColumn(link)).isEqualTo(link.value());
        assertThat(converter.convertToEntityAttribute(link.value())).isEqualTo(link);
    }

    @Test
    void ensureInvalidDatabaseValueIsRejected() {
        assertThatIllegalArgumentException().isThrownBy(() -> converter.convertToEntityAttribute("invalid"));
    }
}
