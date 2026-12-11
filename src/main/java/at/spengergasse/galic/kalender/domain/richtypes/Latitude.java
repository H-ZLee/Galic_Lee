package at.spengergasse.galic.kalender.domain.richtypes;
import static at.spengergasse.galic.kalender.foundation.Ensurer.*;



public record Latitude(Double value) implements RichType<Double> {
    public Latitude{
        ensureWithinRange(value, -90.0, 90.0);
    }
}
