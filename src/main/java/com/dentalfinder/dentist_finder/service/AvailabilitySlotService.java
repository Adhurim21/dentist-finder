package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class AvailabilitySlotService {
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final PatientRepository patientRepository;
    private final DentistRepository dentistRepository;

    public AvailabilitySlotService(AvailabilitySlotRepository availabilitySlotRepository, PatientRepository patientRepository, DentistRepository dentistRepository) {
        this.availabilitySlotRepository = availabilitySlotRepository;
        this.patientRepository = patientRepository;
        this.dentistRepository = dentistRepository;
    }

    public List<AvailabilitySlot> findByDentistId(Long id) {
        return availabilitySlotRepository.findByDentistId(id);
    }

    public List<AvailabilitySlot> findByPatientId(Long id) {
        return availabilitySlotRepository.findByPatientId(id);
    }

    public AvailabilitySlot createSlot(Long dentistId, LocalDateTime startTime, LocalDateTime endTime) {
        Dentist dentist = dentistRepository.findById(dentistId)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time can not be before end time");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Can not book a slot in the past ");
        }

        // Cancelled slots are kept as history and don't block the time
        List<AvailabilitySlot> overlapping =
                availabilitySlotRepository.findByDentistIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
                        dentistId, SlotStatus.CANCELLED, endTime, startTime);

        if (!overlapping.isEmpty()) {
            throw new IllegalArgumentException("This slot overlaps with an existing slot ");
        }

        AvailabilitySlot slot = AvailabilitySlot.builder()
                .dentist(dentist)
                .startTime(startTime)
                .endTime(endTime)
                .status(SlotStatus.OPEN)
                .build();
        return availabilitySlotRepository.save(slot);
    }

    public AvailabilitySlot bookAppointment(Long slotId, Long patientId, String patientNote) {
        if (patientNote != null && patientNote.length() > 255) {
            throw new IllegalArgumentException("Note cannot exceed 255 characters");
        }

        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getStatus() != SlotStatus.OPEN) {
            throw new IllegalArgumentException("Slot is not available");
        }

        if (appointmentSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This slot is in the past");
        }

        if (availabilitySlotRepository.existsByPatientIdAndDentistIdAndStatus(
                patientId, appointmentSlot.getDentist().getId(), SlotStatus.BOOKED)) {
            throw new IllegalArgumentException("You already have an upcoming appointment with this dentist. Complete or cancel it before booking another.");
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("No patient found"));

        appointmentSlot.setStatus(SlotStatus.BOOKED);
        appointmentSlot.setPatient(patient);
        appointmentSlot.setBookedAt(LocalDateTime.now());
        appointmentSlot.setPatientNote(patientNote);

        try {
            return availabilitySlotRepository.save(appointmentSlot);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalArgumentException("This slot was just booked by someone else. Please choose another slot.");
        }
    }

    // Keeps the cancelled booking for the patient's history and opens a new slot at the same time
    @Transactional
    public AvailabilitySlot cancelAppointment(Long slotId, Long patientId, String patientNote) {
        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getStatus() != SlotStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be cancelled");
        }
        if (appointmentSlot.getPatient() == null || !appointmentSlot.getPatient().getId().equals(patientId)) {
            throw new IllegalArgumentException("This appointment does not belong to this patient");
        }

        if (appointmentSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This appointment has already passed");
        }

        appointmentSlot.setStatus(SlotStatus.CANCELLED);
        AvailabilitySlot cancelled = availabilitySlotRepository.save(appointmentSlot);

        availabilitySlotRepository.save(AvailabilitySlot.builder()
                .dentist(appointmentSlot.getDentist())
                .startTime(appointmentSlot.getStartTime())
                .endTime(appointmentSlot.getEndTime())
                .status(SlotStatus.OPEN)
                .build());
        return cancelled;
    }

    public AvailabilitySlot updatePatientNote(Long slotId, Long patientId, String patientNote) {
        if (patientNote != null && patientNote.length() > 255) {
            throw new IllegalArgumentException("Note cannot exceed 255 characters");
        }

        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getPatient() == null || !appointmentSlot.getPatient().getId().equals(patientId)) {
            throw new IllegalArgumentException("This appointment does not belong to this patient");
        }
        if (appointmentSlot.getStatus() != SlotStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be edited");
        }
        if (appointmentSlot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This appointment has already passed");
        }

        appointmentSlot.setPatientNote(patientNote);
        return availabilitySlotRepository.save(appointmentSlot);
    }

    // Before a patient is deleted: upcoming bookings go back to open, past slots just lose the patient
    @Transactional
    public void releaseSlotsOfPatient(Long patientId) {
        for (AvailabilitySlot slot : availabilitySlotRepository.findByPatientId(patientId)) {
            if (slot.getStatus() == SlotStatus.BOOKED && slot.getStartTime().isAfter(LocalDateTime.now())) {
                reopenSlot(slot);
            } else {
                slot.setPatient(null);
                availabilitySlotRepository.save(slot);
            }
        }
    }

    private AvailabilitySlot reopenSlot(AvailabilitySlot slot) {
        slot.setStatus(SlotStatus.OPEN);
        slot.setPatient(null);
        slot.setBookedAt(null);
        slot.setPatientNote(null);
        return availabilitySlotRepository.save(slot);
    }

    @Transactional
    public AvailabilitySlot rescheduleAppointment(Long currentSlotId, Long newSlotId, Long patientId, String patientNote) {
        cancelAppointment(currentSlotId, patientId, patientNote);
        return bookAppointment(newSlotId, patientId, patientNote);
    }

    public AvailabilitySlot updateSlot(Long slotId, LocalDateTime startTime, LocalDateTime endTime, Long dentistId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!slot.getDentist().getId().equals(dentistId))
            throw new IllegalArgumentException("This slot does not belong to this dentist");

        if (!startTime.isBefore(endTime))
            throw new IllegalArgumentException("Start time must be before end time");

        if (startTime.isBefore(LocalDateTime.now()))
            throw new IllegalArgumentException("Cannot update a slot to a time in the past");

        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new IllegalStateException("Only open slots can be edited");
        }

        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        return availabilitySlotRepository.save(slot);
    }

    public AvailabilitySlot completeAppointment(Long slotId, Long dentistId, String dentistNote) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!slot.getDentist().getId().equals(dentistId))
            throw new IllegalArgumentException("This slot does not belong to this dentist");

        if (!slot.getStatus().equals(SlotStatus.BOOKED)) {
            throw new IllegalArgumentException("Only booked slots can be marked complete");
        }
        slot.setStatus(SlotStatus.COMPLETED);
        slot.setDentistNote(dentistNote);
        return availabilitySlotRepository.save(slot);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void completedPastAppointments() {
        List<AvailabilitySlot> past=availabilitySlotRepository.findByStatusAndEndTimeBefore(SlotStatus.BOOKED, LocalDateTime.now());
        past.forEach(slot -> slot.setStatus(SlotStatus.COMPLETED));
        availabilitySlotRepository.saveAll(past);
    }


    public List<AvailabilitySlot> findBookedSlotsOnDay(Long dentistId, LocalDate day) {
        return availabilitySlotRepository.findByDentistIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
                dentistId, SlotStatus.BOOKED, day.atStartOfDay(), day.plusDays(1).atStartOfDay());
    }

    public Page<Patient> searchDentistsOwnPatientsBySearchTerm(Long dentistId, String searchTerm, Pageable pageable) {
        if (dentistId == null) {
            throw new IllegalArgumentException("Dentist id is required");
        }
        if (searchTerm == null || searchTerm.isBlank()) {
            throw new IllegalArgumentException("Search term is required");
        }
        return availabilitySlotRepository.findPatientsByDentistAndFirstOrLastName(dentistId, searchTerm, pageable);
    }


    public Map<LocalDate, List<AvailabilitySlot>> findOpenSlotsGroupedByDay(Long dentistId) {
        List<AvailabilitySlot> slots = availabilitySlotRepository
                .findByDentistIdAndStatusAndStartTimeAfterOrderByStartTimeAsc(dentistId, SlotStatus.OPEN, LocalDateTime.now());

        return slots.stream()
                .collect(Collectors.groupingBy(slot -> slot.getStartTime().toLocalDate(), TreeMap::new, Collectors.toList()));
    }

}