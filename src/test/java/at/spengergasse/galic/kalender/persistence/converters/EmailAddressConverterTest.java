package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.EmailAddress;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class EmailAddressConverterTest {

    private final EmailAddressConverter converter = new EmailAddressConverter();

    @Test
    void ensureNullIsMappedInBothDirections() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void ensureEmailAddressRoundTripWorks() {
        var email = new EmailAddress("louis@example.at");

        assertThat(converter.convertToDatabaseColumn(email)).isEqualTo(email.value());
        assertThat(converter.convertToEntityAttribute(email.value())).isEqualTo(email);
    }

    @Test
    void ensureInvalidDatabaseValueIsRejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> converter.convertToEntityAttribute("invalid"));
    }
}
