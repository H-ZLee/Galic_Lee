package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Frequency;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FrequencyConverter implements AttributeConverter<Frequency, String> {

    @Override
    public String convertToDatabaseColumn(Frequency attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case DAILY -> "D";
            case WEEKLY -> "W";
            case MONTHLY -> "M";
            case YEARLY -> "Y";
        };
    }

    @Override
    public Frequency convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "D" -> Frequency.DAILY;
            case "W" -> Frequency.WEEKLY;
            case "M" -> Frequency.MONTHLY;
            case "Y" -> Frequency.YEARLY;
            default -> throw new IllegalArgumentException("Unknown frequency code: " + dbData);
        };
    }
}
