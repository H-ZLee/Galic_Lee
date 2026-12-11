package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Visibility;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VisibilityConverter implements AttributeConverter<Visibility, String> {

    @Override
    public String convertToDatabaseColumn(Visibility attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case PRIVATE -> "P";
            case PARTICIPANTS -> "I";
            case TEAM -> "T";
        };
    }

    @Override
    public Visibility convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "P" -> Visibility.PRIVATE;
            case "I" -> Visibility.PARTICIPANTS;
            case "T" -> Visibility.TEAM;
            default -> throw new IllegalArgumentException("Unknown visibility code: " + dbData);
        };
    }
}
