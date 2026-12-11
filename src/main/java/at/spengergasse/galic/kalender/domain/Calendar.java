package at.spengergasse.galic.kalender.domain;

import at.spengergasse.galic.kalender.domain.richtypes.AppointmentName;
import at.spengergasse.galic.kalender.domain.richtypes.CalendarName;
import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.valueobjects.Coordinates;
import at.spengergasse.galic.kalender.persistence.converters.AppointmentNameConverter;
import at.spengergasse.galic.kalender.persistence.converters.CalendarNameConverter;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder

@Entity
@Table(name = "calendars")
public class Calendar {
    @Valid
    @Id
    @GeneratedValue
    private Long id;

    @Valid
    @NotNull
    @Convert(converter = CalendarNameConverter.class)
    @Column(name = "calendar_name", nullable = false, length = CalendarName.MAX_LENGTH)
    private CalendarName name;
}
