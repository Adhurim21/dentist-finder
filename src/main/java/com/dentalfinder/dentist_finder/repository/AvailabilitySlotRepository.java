package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot,Long> {

    List<AvailabilitySlot> findByDentistId(Long dentistId);

    List<AvailabilitySlot> findByPatientId(Long patientId);

    List<AvailabilitySlot> findByDentistIdAndStatus(Long dentistId, SlotStatus slotStatus);

    List<AvailabilitySlot> findByDentistIdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long dentistId, LocalDateTime endTime, LocalDateTime startTime);
}
