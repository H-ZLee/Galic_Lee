package at.spengergasse.galic.kalender.domain.richtypes;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MeetingLinkTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "https://meet.example.at/room?token=abc%20123#join",
            "http://localhost:8080/meeting",
            "https://teams.microsoft.com/l/meetup-join/example",
            "ftp://example.at/meeting.ics"
    })
    void ensureValidUrlIsPreserved(String value) {
        assertThat(new MeetingLink(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "meeting", "/meeting", "https://", "https:meeting", "https:///meeting",
            "https://example.at/meeting room", "https://example.at/%zz", "unknown-protocol://example.at/meeting"})
    void ensureInvalidUrlIsRejected(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new MeetingLink(value));
    }
}
