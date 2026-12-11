package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.richtypes.*;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

@Embeddable
public record Coordinates(@NotNull Longitude longitude, @NotNull Latitude latitude) {


}
