package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.service.PatientService;
import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final ModelMapper modelMapper;

    public PatientController(PatientService patientService, ModelMapper modelMapper) {
        this.patientService = patientService;
        this.modelMapper = modelMapper;
    }

    @PostMapping("/register")
    public PatientResponseDto register(@RequestBody Patient newPatient){
        Patient savedPatient=patientService.registerPatient(newPatient);
        PatientResponseDto dto=modelMapper.map(savedPatient, PatientResponseDto.class);
        dto.setInsurancePlanName(savedPatient.getInsurancePlan().getName());
        return dto;
    }

    @PostMapping("/logIn")
    public PatientResponseDto logIn(@RequestBody LogInRequestDto request){
        Patient patient=patientService.logInPatient(request.getEmail(),request.getPassword());
        PatientResponseDto dto=modelMapper.map(patient, PatientResponseDto.class);
        dto.setInsurancePlanName(patient.getInsurancePlan().getName());
        return dto;
    }


}