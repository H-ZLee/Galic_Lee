package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.enums.Frequency;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;

@Embeddable
public record RecurrenceRule(
        @NotNull @Column(name = "recurrence_frequency", length = 1) Frequency frequency,
        @NotNull @Min(1) @Column(name = "recurrence_interval") Integer interval,
        @Column(name = "recurrence_until") LocalDateTime until) {

    public RecurrenceRule {
        ensureNotNull(frequency);
        ensureNotNull(interval);
        if (interval < 1) {
            throw new IllegalArgumentException("Recurrence interval must be at least one!");
        }
    }
}
