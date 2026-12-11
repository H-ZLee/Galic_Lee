package at.spengergasse.galic.kalender.domain.richtypes;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureMaxLength;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

public record CalendarName(@NotNull @Size(max = CalendarName.MAX_LENGTH) String value) implements RichType<String>{

    public static final int MAX_LENGTH = 128;

    public CalendarName {

        ensureMaxLength(ensureNotBlank(value), MAX_LENGTH);
    }
}
