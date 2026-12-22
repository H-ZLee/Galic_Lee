package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.ReminderChannel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ReminderChannelConverterTest {

    private final ReminderChannelConverter converter = new ReminderChannelConverter();

    @ParameterizedTest
    @CsvSource({"EMAIL, E", "PUSH, P"})
    void ensureCodesMatchTheModel(ReminderChannel channel, String code) {
        assertThat(converter.convertToDatabaseColumn(channel)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(channel);
    }

    @Test
    void ensureNullIsMappedInBothDirections() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    void ensureUnknownCodeIsRejected() {
        assertThatIllegalArgumentException().isThrownBy(() -> converter.convertToEntityAttribute("X"));
    }
}
