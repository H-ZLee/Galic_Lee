package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.enums.Category;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CategoryConverter implements AttributeConverter<Category, String> {

    @Override
    public String convertToDatabaseColumn(Category attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case SCHOOL -> "S";
            case WORK -> "W";
            case PRIVATE -> "P";
            case FAMILY -> "F";
        };
    }

    @Override
    public Category convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return switch (dbData) {
            case "S" -> Category.SCHOOL;
            case "W" -> Category.WORK;
            case "P" -> Category.PRIVATE;
            case "F" -> Category.FAMILY;
            default -> throw new IllegalArgumentException("Unknown category code: " + dbData);
        };
    }
}
