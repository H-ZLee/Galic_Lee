package at.spengergasse.galic.kalender.domain.richtypes;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CalendarNameTest {

    @Test
    void ensureMaximumLengthIsAccepted() {
        var value = "K".repeat(CalendarName.MAX_LENGTH);

        assertThat(new CalendarName(value).value()).isEqualTo(value);
    }

    @Test
    void ensureTooLongNameIsRejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new CalendarName("K".repeat(CalendarName.MAX_LENGTH + 1)));
    }

    @Test
    void ensureNullAndBlankNamesAreRejected() {
        assertThatIllegalArgumentException().isThrownBy(() -> new CalendarName(null));
        assertThatIllegalArgumentException().isThrownBy(() -> new CalendarName(" "));
    }
}
