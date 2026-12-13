package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class TeamRoleConverterTest {

    private final TeamRoleConverter converter = new TeamRoleConverter();

    @ParameterizedTest
    @CsvSource({"ADMIN, A", "MEMBER, M"})
    void ensureCodesMatchTheModel(TeamRole value, String code) {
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
