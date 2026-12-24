package com.dentalfinder.dentist_finder.controller;

import com.dentalfinder.dentist_finder.dto.AvailabilitySlotResponseDto;
import com.dentalfinder.dentist_finder.dto.DentistSearchResultDto;
import com.dentalfinder.dentist_finder.dto.SoonestOpeningDto;
import com.dentalfinder.dentist_finder.dto.OpenDayDto;
import com.dentalfinder.dentist_finder.dto.OpenSlotDto;
import com.dentalfinder.dentist_finder.dto.SlotRangeRequestDto;
import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.security.AuthUtils;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;

import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class AvailabilitySlotController {

    private final AvailabilitySlotService availabilitySlotService;
    private final ModelMapper modelMapper;

    public AvailabilitySlotController(AvailabilitySlotService availabilitySlotService, ModelMapper modelMapper) {
        this.availabilitySlotService = availabilitySlotService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/dentist/{dentistId}/slots")
    public List<AvailabilitySlotResponseDto> findAllSlotsByDentistId(@PathVariable Long dentistId) {
        AuthUtils.requireSelf("Dentist",dentistId);
        List<AvailabilitySlot> slots = availabilitySlotService.findByDentistId(dentistId);
        return slots.stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @GetMapping("/patient/{patientId}/slots")
    public List<AvailabilitySlotResponseDto> findAllSlotsByPatientId(@PathVariable Long patientId) {
        AuthUtils.requireSelf("Patient",patientId);
        List<AvailabilitySlot> slots = availabilitySlotService.findByPatientId(patientId);
        return slots.stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @GetMapping("/dentist/{dentistId}/slots/open")
    public List<OpenDayDto> findOpenSlotsByDentistId(@PathVariable Long dentistId) {
        Map<LocalDate, List<AvailabilitySlot>> slotsGroupedByDay = availabilitySlotService.findOpenSlotsGroupedByDay(dentistId);

        List<OpenDayDto> days = new ArrayList<>();
        for (Map.Entry<LocalDate, List<AvailabilitySlot>> entry : slotsGroupedByDay.entrySet()) {

            List<OpenSlotDto> slots = entry.getValue().stream()
                    .map(slot -> modelMapper.map(slot, OpenSlotDto.class))
                    .toList();
            days.add(new OpenDayDto(entry.getKey(), slots));
        }
        return days;
    }

    // Public: SecurityConfig permits GET /dentists/search/**
    @GetMapping("/dentists/search/soonest")
    public List<SoonestOpeningDto> findSoonestOpenings(@RequestParam(required = false) String city) {
        return availabilitySlotService.findSoonestOpenings(city, 4).stream()
                .map(slot -> new SoonestOpeningDto(
                        modelMapper.map(slot.getDentist(), DentistSearchResultDto.class), slot.getStartTime()))
                .toList();
    }

    @DeleteMapping("/slots/{slotId}/{dentistId}")
    public void deleteOpenSlot(@PathVariable Long slotId, @PathVariable Long dentistId) {
        AuthUtils.requireSelf("Dentist", dentistId);
        availabilitySlotService.deleteOpenSlot(slotId, dentistId);
    }

    @PostMapping("/create/slot/{dentistId}")
    public AvailabilitySlotResponseDto createSlot(
            @PathVariable Long dentistId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        AuthUtils.requireSelf("Dentist",dentistId);
        AvailabilitySlot slot = availabilitySlotService.createSlot(dentistId, startTime, endTime);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/dentist/{dentistId}/slots/range")
    public List<AvailabilitySlotResponseDto> createSlotRange(
            @PathVariable Long dentistId, @RequestBody SlotRangeRequestDto request) {
        AuthUtils.requireSelf("Dentist", dentistId);
        return availabilitySlotService.createSlotRange(dentistId, request).stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @PostMapping("/slots/{slotId}/book/{patientId}")
    public AvailabilitySlotResponseDto bookAppointment(
            @PathVariable Long slotId,
            @PathVariable Long patientId,
            @RequestParam String patientNote,
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String insurancePlan) {
        AuthUtils.requireSelf("Patient",patientId);
        AvailabilitySlot slot = availabilitySlotService.bookAppointment(slotId, patientId, patientNote, specialty, insurancePlan);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/cancel/{patientId}")
    public AvailabilitySlotResponseDto cancelAppointment(@PathVariable Long slotId,
                                                         @PathVariable Long patientId,
                                                         @RequestParam(required = false) String reason) {
        AuthUtils.requireSelf("Patient",patientId);
        AvailabilitySlot slot = availabilitySlotService.cancelAppointment(slotId, patientId, reason);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/dentist-cancel/{dentistId}")
    public AvailabilitySlotResponseDto cancelByDentist(@PathVariable Long slotId,
                                                       @PathVariable Long dentistId,
                                                       @RequestParam String reason) {
        AuthUtils.requireSelf("Dentist", dentistId);
        AvailabilitySlot slot = availabilitySlotService.cancelByDentist(slotId, dentistId, reason);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/note/{patientId}")
    public AvailabilitySlotResponseDto updatePatientNote(@PathVariable Long slotId,
                                                         @PathVariable Long patientId,
                                                         @RequestParam String patientNote) {
        AuthUtils.requireSelf("Patient",patientId);
        AvailabilitySlot slot = availabilitySlotService.updatePatientNote(slotId, patientId, patientNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{currentSlotId}/reschedule")
    public AvailabilitySlotResponseDto rescheduleAppointment(@PathVariable Long currentSlotId,
                                                             @RequestParam Long newSlotId,
                                                             @RequestParam Long patientId,
                                                             @RequestParam String patientNote) {
        AuthUtils.requireSelf("Patient",patientId);
        AvailabilitySlot slot = availabilitySlotService.rescheduleAppointment(currentSlotId, newSlotId, patientId, patientNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/update")
    public AvailabilitySlotResponseDto updateSlot(@PathVariable Long slotId,
                                                  @RequestParam LocalDateTime startTime,
                                                  @RequestParam LocalDateTime endTime,
                                                  @RequestParam Long dentistId) {
        AuthUtils.requireSelf("Dentist",dentistId);
        AvailabilitySlot slot = availabilitySlotService.updateSlot(slotId, startTime, endTime, dentistId);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PutMapping("/slots/{slotId}/note/{dentistId}")
    public AvailabilitySlotResponseDto saveDentistNote(@PathVariable Long slotId,
                                                       @PathVariable Long dentistId,
                                                       @RequestParam String dentistNote) {
        AuthUtils.requireSelf("Dentist", dentistId);
        AvailabilitySlot slot = availabilitySlotService.saveDentistNote(slotId, dentistId, dentistNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }
}