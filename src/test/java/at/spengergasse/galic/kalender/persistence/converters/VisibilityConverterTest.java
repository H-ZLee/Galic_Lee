package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Visibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class VisibilityConverterTest {

    private final VisibilityConverter converter = new VisibilityConverter();

    @ParameterizedTest
    @CsvSource({"PRIVATE, P", "PARTICIPANTS, I", "TEAM, T"})
    void ensureVisibilityCodesMatchTheModel(Visibility visibility, String code) {
        assertThat(converter.convertToDatabaseColumn(visibility)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(visibility);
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
