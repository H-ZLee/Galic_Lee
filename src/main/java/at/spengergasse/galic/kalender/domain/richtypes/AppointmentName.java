package at.spengergasse.galic.kalender.domain.richtypes;

import at.spengergasse.galic.kalender.domain.Appointment;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Locale;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;
import static at.spengergasse.galic.kalender.foundation.Ensurer.*;

public record AppointmentName(@NotNull @Size(max = 64) String value) implements RichType<String>{

    public static final int MAX_LENGTH = 64;

    public AppointmentName{

        ensureMaxLength(ensureNotBlank(value), MAX_LENGTH);
    }
}
