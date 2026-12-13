package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.AttendanceMode;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AttendanceModeConverter implements AttributeConverter<AttendanceMode, String> {

    @Override
    public String convertToDatabaseColumn(AttendanceMode attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case ON_SITE -> "S";
            case REMOTE -> "R";
        };
    }

    @Override
    public AttendanceMode convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "S" -> AttendanceMode.ON_SITE;
            case "R" -> AttendanceMode.REMOTE;
            default -> throw new IllegalArgumentException("Unknown AttendanceMode code: " + dbData);
        };
    }
}
