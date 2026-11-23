package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    List<AvailabilitySlot>findByStatusAndEndTimeBefore(SlotStatus status, LocalDateTime time);

    List<AvailabilitySlot> findByDentistIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
            Long dentistId, SlotStatus status, LocalDateTime start, LocalDateTime end);

    @Query("SELECT DISTINCT s.patient FROM AvailabilitySlot s " +
            "WHERE s.dentist.id = :dentistId AND s.patient IS NOT NULL " +
            "AND (LOWER(s.patient.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(s.patient.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")


    Page<Patient> findPatientsByDentistAndFirstOrLastName(
            @Param("dentistId") Long dentistId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);


}


