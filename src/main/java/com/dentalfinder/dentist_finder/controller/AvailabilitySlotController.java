package com.dentalfinder.dentist_finder.controller;

import com.dentalfinder.dentist_finder.dto.AvailabilitySlotResponseDto;
import com.dentalfinder.dentist_finder.model.AvailabilitySlot;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.PatientService;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
public class AvailabilitySlotController {

    private final AvailabilitySlotService availabilitySlotService;
    private final ModelMapper modelMapper;

    public AvailabilitySlotController(AvailabilitySlotService availabilitySlotService, DentistService dentistService, PatientService patientService, AvailabilitySlotResponseDto availabilitySlotResponseDto, ModelMapper modelMapper) {
        this.availabilitySlotService = availabilitySlotService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/dentist/{dentistId}/slots")
    public List<AvailabilitySlotResponseDto> findByDentistId(@PathVariable Long dentistId) {
        List<AvailabilitySlot> slots = availabilitySlotService.findByDentistId(dentistId);
        return slots.stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @GetMapping("/patient/{patientId}/slots")
    public List<AvailabilitySlotResponseDto> findByPatientId(@PathVariable Long patientId) {
        List<AvailabilitySlot> slots = availabilitySlotService.findByPatientId(patientId);
        return slots.stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @GetMapping("/dentist/{dentistId}/slots/open")
    public List<AvailabilitySlotResponseDto> findOpenSlotsByDentistId(@PathVariable Long dentistId) {
        List<AvailabilitySlot> slots = availabilitySlotService.findOpenSlotsByDentistId(dentistId);
        return slots.stream()
                .map(slot -> modelMapper.map(slot, AvailabilitySlotResponseDto.class))
                .toList();
    }

    @PostMapping("/create/slot/{dentistId}")
    public AvailabilitySlotResponseDto createSlot(
            @PathVariable Long dentistId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        AvailabilitySlot slot = availabilitySlotService.createSlot(dentistId, startTime, endTime);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/book/{patientId}")
    public AvailabilitySlotResponseDto bookAppointment(
            @PathVariable Long slotId,
            @PathVariable Long patientId,
            @RequestParam String patientNote) {
        AvailabilitySlot slot = availabilitySlotService.bookAppointment(slotId, patientId, patientNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("slot/{slotId}/cancel/{patientId}")
    public AvailabilitySlotResponseDto cancelAppointment(@PathVariable Long slotId,
                                                         @PathVariable Long patientId,
                                                         @RequestParam String patientNote) {
        AvailabilitySlot slot = availabilitySlotService.cancelAppointment(slotId, patientId, patientNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{currentSlotId}/reschedule")
    public AvailabilitySlotResponseDto rescheduleAppointment(@PathVariable Long currentSlotId,
                                                             @RequestParam Long newSlotId,
                                                             @RequestParam Long patientId,
                                                             @RequestParam String patientNote) {
        AvailabilitySlot slot = availabilitySlotService.rescheduleAppointment(currentSlotId, newSlotId, patientId, patientNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/update")
    public AvailabilitySlotResponseDto updateSlot(@PathVariable Long slotId,
                                                  @RequestParam LocalDateTime startTime,
                                                  @RequestParam LocalDateTime endTime,
                                                  @RequestParam Long dentistId) {
        AvailabilitySlot slot = availabilitySlotService.updateSlot(slotId, startTime, endTime, dentistId);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }

    @PostMapping("/slots/{slotId}/complete/{dentistId}")
    public AvailabilitySlotResponseDto completeAppointment(@PathVariable Long slotId,
                                                           @PathVariable Long dentistId,
                                                           @RequestParam String dentistNote) {
        AvailabilitySlot slot = availabilitySlotService.completeAppointment(slotId, dentistId, dentistNote);
        return modelMapper.map(slot, AvailabilitySlotResponseDto.class);
    }


    }