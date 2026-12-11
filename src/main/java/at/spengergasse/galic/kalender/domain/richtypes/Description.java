package at.spengergasse.galic.kalender.domain.richtypes;


import org.springframework.util.StringValueResolver;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureMaxLength;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

public record Description(String value) implements RichType<String> {

    public static final int MAX_LENGTH = 4096;

    public Description{
        ensureMaxLength(ensureNotBlank(value), MAX_LENGTH);

    }
}
