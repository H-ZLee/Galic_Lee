package at.spengergasse.galic.kalender.domain.richtypes;


import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureMaxLength;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

public record Title(String value) implements RichType<String> {

    public static final int MAX_LENGTH = 32;

    public Title {
        ensureMaxLength(ensureNotBlank(value), MAX_LENGTH);

    }
}
