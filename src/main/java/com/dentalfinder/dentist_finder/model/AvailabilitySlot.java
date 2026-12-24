package com.dentalfinder.dentist_finder.model;

import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import jakarta.persistence.*;
import lombok.*;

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

    private LocalDateTime bookedAt;

    private String patientNote;
    private String dentistNote;

    // What the patient picked on the dentist's profile page when booking
    private String bookedSpecialty;
    private String bookedInsurancePlan;

    // Who cancelled: true for the dentist, false for the patient, empty if not cancelled
    private Boolean cancelledByDentist;
    private String cancellationReason;

    // True on the old time of an appointment the patient moved
    private Boolean rescheduled;

    @Enumerated(EnumType.STRING)
    private SlotStatus status;

    @Version
    private Long version;
}