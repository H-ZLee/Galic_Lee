package at.spengergasse.galic.kalender.domain.richtypes;

import static at.spengergasse.galic.kalender.foundation.Ensurer.*;

public record Longitude(Double value) implements RichType<Double>{
    public Longitude{
        ensureWithinRange(value, -180.0, 180.0);
    }
}
