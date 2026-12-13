package at.spengergasse.galic.kalender.domain.valueobjects;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureMaxLength;
import static at.spengergasse.galic.kalender.foundation.Ensurer.ensureNotBlank;

@Embeddable
@DiscriminatorValue("ADDRESS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(callSuper = false)
public class Address extends Location {

    public static final int MAX_STREET_LENGTH = 255;
    public static final int MAX_HOUSE_NUMBER_LENGTH = 32;
    public static final int MAX_POSTAL_CODE_LENGTH = 32;
    public static final int MAX_CITY_LENGTH = 128;
    public static final int MAX_COUNTRY_LENGTH = 128;

    @NotBlank
    @Size(max = MAX_STREET_LENGTH)
    @Column(name = "address_street", length = MAX_STREET_LENGTH)
    private String street;

    @NotBlank
    @Size(max = MAX_HOUSE_NUMBER_LENGTH)
    @Column(name = "address_house_number", length = MAX_HOUSE_NUMBER_LENGTH)
    private String houseNumber;

    @NotBlank
    @Size(max = MAX_POSTAL_CODE_LENGTH)
    @Column(name = "address_postal_code", length = MAX_POSTAL_CODE_LENGTH)
    private String postalCode;

    @NotBlank
    @Size(max = MAX_CITY_LENGTH)
    @Column(name = "address_city", length = MAX_CITY_LENGTH)
    private String city;

    @NotBlank
    @Size(max = MAX_COUNTRY_LENGTH)
    @Column(name = "address_country", length = MAX_COUNTRY_LENGTH)
    private String country;

    @Valid
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "longitude", column = @Column(name = "address_longitude")),
            @AttributeOverride(name = "latitude", column = @Column(name = "address_latitude"))
    })
    private Coordinates coordinates;

    @Builder
    public Address(String street, String houseNumber, String postalCode, String city,
                   String country, Coordinates coordinates) {
        this.street = ensureMaxLength(ensureNotBlank(street), MAX_STREET_LENGTH);
        this.houseNumber = ensureMaxLength(ensureNotBlank(houseNumber), MAX_HOUSE_NUMBER_LENGTH);
        this.postalCode = ensureMaxLength(ensureNotBlank(postalCode), MAX_POSTAL_CODE_LENGTH);
        this.city = ensureMaxLength(ensureNotBlank(city), MAX_CITY_LENGTH);
        this.country = ensureMaxLength(ensureNotBlank(country), MAX_COUNTRY_LENGTH);
        this.coordinates = coordinates;
    }
}
