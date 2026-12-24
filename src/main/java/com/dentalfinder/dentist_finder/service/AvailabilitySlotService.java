package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.dto.SlotRangeRequestDto;
import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.SlotStatus;
import com.dentalfinder.dentist_finder.repository.AvailabilitySlotRepository;
import com.dentalfinder.dentist_finder.repository.DentistRepository;
import com.dentalfinder.dentist_finder.repository.PatientRepository;
import jakarta.transaction.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
        if (startTime.isBefore(ClinicTime.now(dentist))) {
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

    @Transactional
    public List<AvailabilitySlot> createSlotRange(Long dentistId, SlotRangeRequestDto r) {
        if (r.getStartDate() == null || r.getEndDate() == null || r.getStartTime() == null || r.getEndTime() == null) {
            throw new IllegalArgumentException("Dates and times are required");
        }
        if (r.getEndDate().isBefore(r.getStartDate())) {
            throw new IllegalArgumentException("End date can not be before start date");
        }
        if (ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate()) > 92) {
            throw new IllegalArgumentException("Range can not be longer than 3 months");
        }
        if (!r.getStartTime().isBefore(r.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (r.getSlotMinutes() < 15 || r.getSlotMinutes() > 240) {
            throw new IllegalArgumentException("Slot length must be between 15 and 240 minutes");
        }
        if (r.getDays().isEmpty()) {
            throw new IllegalArgumentException("Pick at least one day of the week");
        }

        Dentist dentist = dentistRepository.findById(dentistId)
                .orElseThrow(() -> new IllegalArgumentException("Dentist not found"));
        LocalDateTime now = ClinicTime.now(dentist);

        List<AvailabilitySlot> created = new ArrayList<>();
        for (LocalDate day = r.getStartDate(); !day.isAfter(r.getEndDate()); day = day.plusDays(1)) {
            if (!r.getDays().contains(day.getDayOfWeek()) || r.getSkipDates().contains(day)) continue;

            LocalDateTime cursor = day.atTime(r.getStartTime());
            LocalDateTime dayEnd = day.atTime(r.getEndTime());
            while (!cursor.plusMinutes(r.getSlotMinutes()).isAfter(dayEnd)) {
                if (cursor.isAfter(now)) {      // quietly skip times already past
                    created.add(createSlot(dentistId, cursor, cursor.plusMinutes(r.getSlotMinutes())));
                }
                cursor = cursor.plusMinutes(r.getSlotMinutes());
            }
        }
        return created;
    }

    public AvailabilitySlot bookAppointment(Long slotId, Long patientId, String patientNote) {
        return bookAppointment(slotId, patientId, patientNote, null, null);
    }

    public AvailabilitySlot bookAppointment(Long slotId, Long patientId, String patientNote,
                                            String specialty, String insurancePlan) {
        if (patientNote != null && patientNote.length() > 255) {
            throw new IllegalArgumentException("Note cannot exceed 255 characters");
        }

        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getStatus() != SlotStatus.OPEN) {
            throw new IllegalArgumentException("Slot is not available");
        }

        if (appointmentSlot.getStartTime().isBefore(ClinicTime.now(appointmentSlot.getDentist()))) {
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
        appointmentSlot.setBookedSpecialty(specialty);
        appointmentSlot.setBookedInsurancePlan(insurancePlan);

        try {
            return availabilitySlotRepository.save(appointmentSlot);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalArgumentException("This slot was just booked by someone else. Please choose another slot.");
        }
    }

    // Keeps the cancelled booking for the patient's history and opens a new slot at the same time
    @Transactional
    public AvailabilitySlot cancelAppointment(Long slotId, Long patientId, String reason) {
        AvailabilitySlot appointmentSlot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (appointmentSlot.getStatus() != SlotStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be cancelled");
        }
        if (appointmentSlot.getPatient() == null || !appointmentSlot.getPatient().getId().equals(patientId)) {
            throw new IllegalArgumentException("This appointment does not belong to this patient");
        }

        if (appointmentSlot.getStartTime().isBefore(ClinicTime.now(appointmentSlot.getDentist()))) {
            throw new IllegalArgumentException("This appointment has already passed");
        }

        appointmentSlot.setStatus(SlotStatus.CANCELLED);
        appointmentSlot.setCancelledByDentist(false);
        if (reason != null && !reason.isBlank()) {     // optional for patients
            if (reason.length() > 255) {
                throw new IllegalArgumentException("Reason cannot exceed 255 characters");
            }
            appointmentSlot.setCancellationReason(reason.strip());
        }
        AvailabilitySlot cancelled = availabilitySlotRepository.save(appointmentSlot);

        availabilitySlotRepository.save(AvailabilitySlot.builder()
                .dentist(appointmentSlot.getDentist())
                .startTime(appointmentSlot.getStartTime())
                .endTime(appointmentSlot.getEndTime())
                .status(SlotStatus.OPEN)
                .build());
        return cancelled;
    }

    // The dentist can't make it: the booking is cancelled and the time is not reopened
    public AvailabilitySlot cancelByDentist(Long slotId, Long dentistId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Please give a reason for cancelling");
        }
        if (reason.length() > 255) {
            throw new IllegalArgumentException("Reason cannot exceed 255 characters");
        }

        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!slot.getDentist().getId().equals(dentistId)) {
            throw new IllegalArgumentException("This slot does not belong to this dentist");
        }
        if (slot.getStatus() != SlotStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be cancelled");
        }
        if (slot.getStartTime().isBefore(ClinicTime.now(slot.getDentist()))) {
            throw new IllegalArgumentException("This appointment has already passed");
        }

        slot.setStatus(SlotStatus.CANCELLED);
        slot.setCancelledByDentist(true);
        slot.setCancellationReason(reason.strip());
        return availabilitySlotRepository.save(slot);
    }

    // Only an open slot can be removed: anything that was booked is part of the history
    public void deleteOpenSlot(Long slotId, Long dentistId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
        if (!slot.getDentist().getId().equals(dentistId)) {
            throw new IllegalArgumentException("This slot does not belong to this dentist");
        }
        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new IllegalArgumentException("Only open slots can be deleted");
        }
        availabilitySlotRepository.delete(slot);
    }

    // The first open slot of each dentist, soonest first; a blank city means every city
    public List<AvailabilitySlot> findSoonestOpenings(String city, int limit) {
        String wanted = city == null ? "" : city.trim();
        // Yesterday as the cut-off covers every time zone; each slot is then checked against its own clinic's clock
        return availabilitySlotRepository
                .findByStatusAndStartTimeAfterOrderByStartTimeAsc(SlotStatus.OPEN, ClinicTime.latestNow().minusDays(1))
                .stream()
                .filter(slot -> wanted.isEmpty() || slot.getDentist().getCity().equalsIgnoreCase(wanted))
                .filter(slot -> slot.getStartTime().isAfter(ClinicTime.now(slot.getDentist())))
                .collect(Collectors.toMap(slot -> slot.getDentist().getId(), slot -> slot, (first, later) -> first, LinkedHashMap::new))
                .values()
                .stream()
                .limit(limit)
                .toList();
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
        if (appointmentSlot.getStartTime().isBefore(ClinicTime.now(appointmentSlot.getDentist()))) {
            throw new IllegalArgumentException("This appointment has already passed");
        }

        appointmentSlot.setPatientNote(patientNote);
        return availabilitySlotRepository.save(appointmentSlot);
    }

    // Before a patient is deleted: upcoming bookings go back to open, past slots are kept with nothing about the patient
    @Transactional
    public void releaseSlotsOfPatient(Long patientId) {
        for (AvailabilitySlot slot : availabilitySlotRepository.findByPatientId(patientId)) {
            if (slot.getStatus() == SlotStatus.BOOKED && slot.getStartTime().isAfter(ClinicTime.now(slot.getDentist()))) {
                reopenSlot(slot);
            } else {
                slot.setPatient(null);
                slot.setBookedAt(null);
                slot.setPatientNote(null);
                slot.setDentistNote(null);
                slot.setBookedSpecialty(null);
                slot.setBookedInsurancePlan(null);
                slot.setCancellationReason(null);
                availabilitySlotRepository.save(slot);
            }
        }
    }

    // Before a dentist is deleted: all of their slots go with them
    @Transactional
    public void deleteSlotsOfDentist(Long dentistId) {
        availabilitySlotRepository.deleteAll(availabilitySlotRepository.findByDentistId(dentistId));
    }

    private AvailabilitySlot reopenSlot(AvailabilitySlot slot) {
        slot.setStatus(SlotStatus.OPEN);
        slot.setPatient(null);
        slot.setBookedAt(null);
        slot.setPatientNote(null);
        slot.setDentistNote(null);
        slot.setBookedSpecialty(null);
        slot.setBookedInsurancePlan(null);
        return availabilitySlotRepository.save(slot);
    }

    @Transactional
    public AvailabilitySlot rescheduleAppointment(Long currentSlotId, Long newSlotId, Long patientId, String patientNote) {
        AvailabilitySlot old = cancelAppointment(currentSlotId, patientId, null);
        old.setRescheduled(true);
        return bookAppointment(newSlotId, patientId, patientNote,
                old.getBookedSpecialty(), old.getBookedInsurancePlan());
    }

    public AvailabilitySlot updateSlot(Long slotId, LocalDateTime startTime, LocalDateTime endTime, Long dentistId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));

        if (!slot.getDentist().getId().equals(dentistId))
            throw new IllegalArgumentException("This slot does not belong to this dentist");

        if (!startTime.isBefore(endTime))
            throw new IllegalArgumentException("Start time must be before end time");

        if (startTime.isBefore(ClinicTime.now(slot.getDentist())))
            throw new IllegalArgumentException("Cannot update a slot to a time in the past");

        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new IllegalStateException("Only open slots can be edited");
        }

        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        return availabilitySlotRepository.save(slot);
    }

    public AvailabilitySlot saveDentistNote(Long slotId, Long dentistId, String dentistNote) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found"));
        if (!slot.getDentist().getId().equals(dentistId)) {
            throw new IllegalArgumentException("This slot does not belong to this dentist");
        }
        if (slot.getStatus() != SlotStatus.COMPLETED) {
            throw new IllegalArgumentException("Notes can only be added to completed appointments");
        }
        if (dentistNote != null && dentistNote.length() > 255) {
            throw new IllegalArgumentException("Note cannot exceed 255 characters");
        }
        slot.setDentistNote(dentistNote);
        return availabilitySlotRepository.save(slot);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void completedPastAppointments() {
        List<AvailabilitySlot> past=availabilitySlotRepository.findByStatusAndEndTimeBefore(SlotStatus.BOOKED, ClinicTime.latestNow())
                .stream()
                .filter(slot -> slot.getEndTime().isBefore(ClinicTime.now(slot.getDentist())))
                .toList();
        past.forEach(slot -> slot.setStatus(SlotStatus.COMPLETED));
        availabilitySlotRepository.saveAll(past);
    }


    public Map<LocalDate, List<AvailabilitySlot>> findOpenSlotsGroupedByDay(Long dentistId) {
        LocalDateTime now = dentistRepository.findById(dentistId)
                .map(ClinicTime::now)
                .orElseGet(LocalDateTime::now);
        List<AvailabilitySlot> slots = availabilitySlotRepository
                .findByDentistIdAndStatusAndStartTimeAfterOrderByStartTimeAsc(dentistId, SlotStatus.OPEN, now);

        return slots.stream()
                .collect(Collectors.groupingBy(slot -> slot.getStartTime().toLocalDate(), TreeMap::new, Collectors.toList()));
    }

}