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

    boolean existsByPatientIdAndDentistIdAndStatus(Long patientId, Long dentistId, SlotStatus status);

    List<AvailabilitySlot> findByDentistIdAndStatus(Long dentistId, SlotStatus slotStatus);

    List<AvailabilitySlot> findByDentistIdAndStatusAndStartTimeAfterOrderByStartTimeAsc(
            Long dentistId, SlotStatus status, LocalDateTime time);

    List<AvailabilitySlot> findByDentistIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
            Long dentistId, SlotStatus status, LocalDateTime endTime, LocalDateTime startTime);

    List<AvailabilitySlot> findByStatusAndStartTimeAfterOrderByStartTimeAsc(SlotStatus status, LocalDateTime time);

    List<AvailabilitySlot>findByStatusAndEndTimeBefore(SlotStatus status, LocalDateTime time);

}


