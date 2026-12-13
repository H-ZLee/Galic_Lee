package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.TeamRole;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TeamRoleConverter implements AttributeConverter<TeamRole, String> {

    @Override
    public String convertToDatabaseColumn(TeamRole attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case ADMIN -> "A";
            case MEMBER -> "M";
        };
    }

    @Override
    public TeamRole convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "A" -> TeamRole.ADMIN;
            case "M" -> TeamRole.MEMBER;
            default -> throw new IllegalArgumentException("Unknown TeamRole code: " + dbData);
        };
    }
}
