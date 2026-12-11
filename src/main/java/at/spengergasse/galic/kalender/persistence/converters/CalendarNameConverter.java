package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CalendarNameConverter extends AbstractRichTypeConverter<CalendarName, String>{
    protected CalendarNameConverter(){
        super(CalendarName::new);
    }
}
