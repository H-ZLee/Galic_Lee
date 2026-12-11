package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CategoryConverterTest {

    private final CategoryConverter converter = new CategoryConverter();

    @ParameterizedTest
    @CsvSource({"SCHOOL, S", "WORK, W", "PRIVATE, P", "FAMILY, F"})
    void ensureCategoryCodesMatchTheModel(Category category, String code) {
        assertThat(converter.convertToDatabaseColumn(category)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(category);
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
