package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case PENDING -> "P";
            case ACCEPTED -> "A";
            case DECLINED -> "D";
            case CHANGE_REQUESTED -> "C";
        };
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "P" -> Status.PENDING;
            case "A" -> Status.ACCEPTED;
            case "D" -> Status.DECLINED;
            case "C" -> Status.CHANGE_REQUESTED;
            default -> throw new IllegalArgumentException("Unknown Status code: " + dbData);
        };
    }
}
