package at.spengergasse.galic.kalender.domain.richtypes;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.regex.Pattern;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureMaxLength;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

public record EmailAddress(@NotNull @Email @Size(max = EmailAddress.MAX_LENGTH) String value)
        implements RichType<String> {

    public static final int MAX_LENGTH = 254;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public EmailAddress {
        ensureMaxLength(ensureNotBlank(value), MAX_LENGTH);
        if (!EMAIL_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Email address must have a valid format!");
        }
    }
}
