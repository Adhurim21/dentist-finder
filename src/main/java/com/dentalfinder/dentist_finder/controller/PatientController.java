package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientDto;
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
    public PatientDto register(@RequestBody Patient newPatient){
        Patient savedPatient=patientService.registerPatient(newPatient);
        PatientDto dto=modelMapper.map(savedPatient,PatientDto.class);
        dto.setInsurancePlanName(savedPatient.getInsurancePlan().getName());
        return dto;
    }

    @PostMapping("/logIn")
    public PatientDto logIn(@RequestBody LogInRequestDto request){
        Patient patient=patientService.logInPatient(request.getEmail(),request.getPassword());
        return modelMapper.map(patient,PatientDto.class);
    }
}