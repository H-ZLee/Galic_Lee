package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CoordinatesTest {

    @Test
    void ensureCoordinatesRequireBothComponents() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Coordinates(null, new Latitude(48.21)));
        assertThatIllegalArgumentException().isThrownBy(() -> new Coordinates(new Longitude(16.37), null));
    }

    @Test
    void ensureBoundaryCoordinatesAreAccepted() {
        var coordinates = new Coordinates(new Longitude(-180.0), new Latitude(90.0));

        assertThat(coordinates.longitude().value()).isEqualTo(-180.0);
        assertThat(coordinates.latitude().value()).isEqualTo(90.0);
        assertThat(coordinates).isEqualTo(new Coordinates(new Longitude(-180.0), new Latitude(90.0)));
    }
}
