package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.richtypes.Title;
import jakarta.persistence.Converter;
import jakarta.persistence.Table;

@Converter(autoApply = true)
public class TitleConverter extends AbstractRichTypeConverter<Title, String>{
    protected TitleConverter(){
        super(Title::new);
    }
}
