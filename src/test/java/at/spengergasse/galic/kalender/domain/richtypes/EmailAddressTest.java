package at.spengergasse.galic.kalender.domain.richtypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class EmailAddressTest {

    @Test
    void ensureValidEmailAddressIsAccepted() {
        var value = "louis.galic+calendar@example.at";

        assertThat(new EmailAddress(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "louis", "louis@", "@example.at", "louis@@example.at", "louis @example.at", "louis@example"})
    void ensureInvalidEmailAddressIsRejected(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new EmailAddress(value));
    }

    @Test
    void ensureTooLongEmailAddressIsRejected() {
        var value = "a".repeat(EmailAddress.MAX_LENGTH) + "@example.at";

        assertThatIllegalArgumentException().isThrownBy(() -> new EmailAddress(value));
    }
}
