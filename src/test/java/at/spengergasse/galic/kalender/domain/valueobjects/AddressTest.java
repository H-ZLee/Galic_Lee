package at.spengergasse.galic.kalender.domain.valueobjects;

import at.spengergasse.galic.kalender.domain.richtypes.Latitude;
import at.spengergasse.galic.kalender.domain.richtypes.Longitude;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AddressTest {

    @Test
    void ensureBuilderSupportsOptionalCoordinatesAndValueEquality() {
        var address = Address.builder()
                .street("Spengergasse")
                .houseNumber("20")
                .postalCode("1050")
                .city("Wien")
                .country("Österreich")
                .build();

        assertThat(address.getCoordinates()).isNull();
        assertThat(address).isEqualTo(new Address("Spengergasse", "20", "1050", "Wien", "Österreich", null));
        assertThat(address.hashCode()).isEqualTo(new Address("Spengergasse", "20", "1050", "Wien", "Österreich", null).hashCode());
        var coordinates = new Coordinates(new Longitude(16.37), new Latitude(48.21));
        assertThat(new Address("Spengergasse", "20", "1050", "Wien", "Österreich", coordinates).getCoordinates())
                .isEqualTo(coordinates);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void ensureAllAddressPartsAreRequired(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new Address(value, "20", "1050", "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", value, "1050", "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", value, "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", "1050", value, "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", "1050", "Wien", value, null));
    }

    @Test
    void ensureFieldLengthsMatchColumnLimits() {
        assertThat(new Address("S".repeat(Address.MAX_STREET_LENGTH), "H".repeat(Address.MAX_HOUSE_NUMBER_LENGTH),
                "P".repeat(Address.MAX_POSTAL_CODE_LENGTH), "C".repeat(Address.MAX_CITY_LENGTH),
                "L".repeat(Address.MAX_COUNTRY_LENGTH), null)).isNotNull();
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("S".repeat(Address.MAX_STREET_LENGTH + 1), "20", "1050", "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "H".repeat(Address.MAX_HOUSE_NUMBER_LENGTH + 1), "1050", "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", "P".repeat(Address.MAX_POSTAL_CODE_LENGTH + 1), "Wien", "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", "1050", "C".repeat(Address.MAX_CITY_LENGTH + 1), "Österreich", null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Address("Spengergasse", "20", "1050", "Wien", "L".repeat(Address.MAX_COUNTRY_LENGTH + 1), null));
    }
}
