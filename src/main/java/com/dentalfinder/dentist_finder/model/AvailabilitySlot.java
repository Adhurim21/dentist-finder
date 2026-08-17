import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "availability_slot")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class AvailabilitySlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "dentist_id", nullable = false)
    private Dentist dentist;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private boolean booked;

    private LocalDateTime bookedAt;   // when the patient booked it (null until booked)

    @Enumerated(EnumType.STRING)
    private SlotStatus status;   // OPEN, BOOKED, CANCELLED
}