package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import at.spengergasse.galic.kalender.persistence.converters.AppointmentNameConverter;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder

@Entity
@Table(name = "appointments")
public class Appointment  {
    @Valid
    @Id
    @GeneratedValue
    private Long id;

    @Valid
    @NotNull
    @Convert(converter = AppointmentNameConverter.class)
    @Column(name = "appointment_name", nullable = false, length = AppointmentName.MAX_LENGTH)
    private AppointmentName name;

    @Column(name = "description", length = Description.MAX_LENGTH)
    private Description description;

    @Valid
    private Coordinates coordinate;

    @NotNull
    @Column(name = "creation_ts", nullable = false)
    private LocalDateTime creationTS;
}
