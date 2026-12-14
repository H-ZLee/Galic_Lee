package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.enums.Frequency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class RecurrenceRuleTest {

    @Test
    void ensureValidRuleIsCreated() {
        var until = LocalDateTime.of(2027, 3, 1, 18, 0);
        var rule = new RecurrenceRule(Frequency.WEEKLY, 2, until);

        assertThat(rule.frequency()).isEqualTo(Frequency.WEEKLY);
        assertThat(rule.interval()).isEqualTo(2);
        assertThat(rule.until()).isEqualTo(until);
    }

    @Test
    void ensureMinimumIntervalAndAbsentEndAreAllowed() {
        var rule = new RecurrenceRule(Frequency.DAILY, 1, null);

        assertThat(rule.interval()).isEqualTo(1);
        assertThat(rule.until()).isNull();
    }

    @Test
    void ensureFrequencyIsRequired() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RecurrenceRule(null, 1, null));
    }

    @Test
    void ensureIntervalIsRequired() {
        assertThatIllegalArgumentException().isThrownBy(() -> new RecurrenceRule(Frequency.DAILY, null, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void ensureIntervalBelowOneIsRejected(int interval) {
        assertThatIllegalArgumentException().isThrownBy(() -> new RecurrenceRule(Frequency.DAILY, interval, null));
    }
}
