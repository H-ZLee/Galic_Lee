package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LatitudeConverter extends AbstractRichTypeConverter<Latitude, Double>{
    protected LatitudeConverter(){
        super(Latitude::new);
    }
}
