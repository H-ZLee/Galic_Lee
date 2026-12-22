package at.spengergasse.galic.kalender.domain.richtypes;

import jakarta.validation.constraints.NotNull;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

public record MeetingLink(@NotNull String value) implements RichType<String> {

    public MeetingLink {
        ensureNotBlank(value);
        try {
            var uri = new URI(value);
            var url = uri.toURL();
            if (("http".equalsIgnoreCase(url.getProtocol()) || "https".equalsIgnoreCase(url.getProtocol()))
                    && uri.getHost() == null) {
                throw new IllegalArgumentException("Meeting link must have a valid host!");
            }
        } catch (URISyntaxException | MalformedURLException exception) {
            throw new IllegalArgumentException("Meeting link must be a valid URL!", exception);
        }
    }
}
