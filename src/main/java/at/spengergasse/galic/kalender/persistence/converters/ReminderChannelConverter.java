package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.ReminderChannel;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ReminderChannelConverter implements AttributeConverter<ReminderChannel, String> {

    @Override
    public String convertToDatabaseColumn(ReminderChannel attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case EMAIL -> "E";
            case PUSH -> "P";
        };
    }

    @Override
    public ReminderChannel convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "E" -> ReminderChannel.EMAIL;
            case "P" -> ReminderChannel.PUSH;
            default -> throw new IllegalArgumentException("Unknown reminder channel code: " + dbData);
        };
    }
}
