package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.MeetingLink;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MeetingLinkConverter extends AbstractRichTypeConverter<MeetingLink, String> {

    protected MeetingLinkConverter() {
        super(MeetingLink::new);
    }
}
