package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.EmailAddress;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EmailAddressConverter extends AbstractRichTypeConverter<EmailAddress, String> {

    protected EmailAddressConverter() {
        super(EmailAddress::new);
    }
}
