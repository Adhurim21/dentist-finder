package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.service.PatientService;
import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final ModelMapper modelMapper;

    public PatientController(PatientService patientService, ModelMapper modelMapper) {
        this.patientService = patientService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/search/firstName")
    public List<PatientResponseDto>searchByPatientFirstName(@RequestParam String firstName){
        List<Patient>patients=patientService.searchByFirstName(firstName);
        return patients.stream()
                .map(patient -> modelMapper.map(patient, PatientResponseDto.class))
                .toList();
    }

    @GetMapping("/search/lastName")
    public List<PatientResponseDto> searchByPatientLastName(@RequestParam String lastName){
        List<Patient> patients=patientService.searchByLastName(lastName);
        return patients.stream()
                .map(patient -> modelMapper.map(patient, PatientResponseDto.class))
                .toList();
    }

    @PostMapping("/register")
    public PatientResponseDto registerPatient(@RequestBody Patient newPatient){
        Patient savedPatient=patientService.registerPatient(newPatient);
        PatientResponseDto dto=modelMapper.map(savedPatient, PatientResponseDto.class);
        dto.setInsurancePlanName(savedPatient.getInsurancePlan().getName());
        return dto;
    }

    @PostMapping("/logIn")
    public PatientResponseDto logInPatient(@RequestBody LogInRequestDto request){
        Patient patient=patientService.logInPatient(request.getEmail(),request.getPassword());
        PatientResponseDto dto=modelMapper.map(patient, PatientResponseDto.class);
        dto.setInsurancePlanName(patient.getInsurancePlan().getName());
        return dto;
    }
    @GetMapping("/{id}")
    public PatientResponseDto getPatientById(@PathVariable Long id){
        Patient patient=patientService.getPatientById(id);
        return modelMapper.map(patient, PatientResponseDto.class);
    }
}