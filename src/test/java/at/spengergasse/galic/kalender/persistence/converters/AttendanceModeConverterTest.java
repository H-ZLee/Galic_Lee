package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AttendanceModeConverterTest {

    private final AttendanceModeConverter converter = new AttendanceModeConverter();

    @ParameterizedTest
    @CsvSource({"ON_SITE, S", "REMOTE, R"})
    void ensureCodesMatchTheModel(AttendanceMode value, String code) {
        assertThat(converter.convertToDatabaseColumn(value)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(value);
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
