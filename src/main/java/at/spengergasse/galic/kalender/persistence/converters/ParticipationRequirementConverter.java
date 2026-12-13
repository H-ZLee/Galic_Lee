package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.ParticipationRequirement;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ParticipationRequirementConverter implements AttributeConverter<ParticipationRequirement, String> {

    @Override
    public String convertToDatabaseColumn(ParticipationRequirement attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case MANDATORY -> "M";
            case OPTIONAL -> "O";
        };
    }

    @Override
    public ParticipationRequirement convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "M" -> ParticipationRequirement.MANDATORY;
            case "O" -> ParticipationRequirement.OPTIONAL;
            default -> throw new IllegalArgumentException("Unknown ParticipationRequirement code: " + dbData);
        };
    }
}
