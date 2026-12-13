package at.spengergasse.galic.kalender.domain.valueobjects;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import org.hibernate.annotations.DiscriminatorFormula;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Embeddable
@Access(AccessType.FIELD)
@DiscriminatorFormula("case when room_name is not null then 'ROOM' "
        + "when address_street is not null then 'ADDRESS' end")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Location {
}
