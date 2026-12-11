package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.Description;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.hibernate.annotations.DialectOverride;

@Converter(autoApply = true)
public class DescriptionConverter extends AbstractRichTypeConverter<Description, String>{
    protected DescriptionConverter(){
        super(Description::new);
    }
}
