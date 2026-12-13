package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotNull;

@Embeddable
public record Coordinates(@NotNull Longitude longitude, @NotNull Latitude latitude) {

    public Coordinates {
        ensureNotNull(longitude);
        ensureNotNull(latitude);
    }
}
