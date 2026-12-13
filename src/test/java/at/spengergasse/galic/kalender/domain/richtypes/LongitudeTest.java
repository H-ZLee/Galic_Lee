package at.spengergasse.galic.kalender.domain.richtypes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class LongitudeTest {

    @ParameterizedTest
    @ValueSource(doubles = {-180.0, 0.0, 180.0})
    void ensureRangeIncludesBothBounds(double value) {
        assertThat(new Longitude(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-180.1, 180.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void ensureInvalidValueIsRejected(double value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Longitude(value));
    }

    @Test
    void ensureNullIsRejected() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Longitude(null));
    }
}
