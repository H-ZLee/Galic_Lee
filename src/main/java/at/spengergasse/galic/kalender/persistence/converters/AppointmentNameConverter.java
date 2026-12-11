package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.lang.ref.PhantomReference;

@Converter(autoApply = true)
public class AppointmentNameConverter extends AbstractRichTypeConverter<AppointmentName, String>{
    protected AppointmentNameConverter(){
        super(AppointmentName::new);
    }
}
