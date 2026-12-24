package com.dentalfinder.dentist_finder.dto;

import com.dentalfinder.dentist_finder.model.SlotStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.repository.core.support.DelegatingEntityInformation;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySlotResponseDto {
    private Long id;
    private DentistResponseDTO dentist;
    private PatientResponseDto patient;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private SlotStatus status;
    private String patientNote;
    private String dentistNote;
    private String bookedSpecialty;
    private String bookedInsurancePlan;
    private Boolean cancelledByDentist;
    private String cancellationReason;
    private Boolean rescheduled;
}
