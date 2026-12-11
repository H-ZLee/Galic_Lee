package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LongitudeConverter extends AbstractRichTypeConverter<Longitude, Double>{
    protected LongitudeConverter(){
        super(Longitude::new);
    }
}
