package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientRegisterRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.dto.PatientUpdateRequestDto;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.security.AuthUtils;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.service.PatientService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;

    public PatientController(PatientService patientService, ModelMapper modelMapper, JwtService jwtService) {
        this.patientService = patientService;
        this.modelMapper = modelMapper;
        this.jwtService = jwtService;
    }

    @GetMapping("/search/firstName")
    public Page<PatientResponseDto> searchByFirstName(@RequestParam String firstName, Pageable pageable){
        Page<Patient>patients=patientService.searchByFirstName(firstName,pageable);
        return patients.map(patient -> modelMapper.map(patient, PatientResponseDto.class));
    }

    @GetMapping("/search/lastName")
    public Page<PatientResponseDto> searchByLastName(@RequestParam String lastName,Pageable pageable){
        Page<Patient> patients=patientService.searchByLastName(lastName,pageable);
        return patients.map(patient -> modelMapper.map(patient, PatientResponseDto.class));
    }
    @GetMapping("/search/insurancePlan")
    public Page<PatientResponseDto> searchByInsurancePlan(@RequestParam Long insurancePlanId, Pageable pageable) {
        Page<Patient> patients = patientService.searchByInsurancePlan(insurancePlanId, pageable);
        return patients.map(patient -> modelMapper.map(patient, PatientResponseDto.class));
    }


    @PostMapping("/register")
    public PatientResponseDto register(@RequestBody PatientRegisterRequestDto request) {
        Patient newPatient = new Patient();
        newPatient.setFirstName(request.getFirstName());
        newPatient.setLastName(request.getLastName());
        newPatient.setEmail(request.getEmail());
        newPatient.setPassword(request.getPassword());
        newPatient.setPhone(request.getPhone());
        newPatient.setAge(request.getAge());

        Patient savedPatient = patientService.registerPatient(newPatient, request.getInsurancePlanId());
        Map<String,Object> claims=new HashMap<>();
        claims.put("role","Patient");
        claims.put("id",savedPatient.getId());
        String token=jwtService.generateToken(savedPatient.getEmail(),claims);
        PatientResponseDto dto = modelMapper.map(savedPatient, PatientResponseDto.class);
        dto.setInsurancePlanName(savedPatient.getInsurancePlan().getName());
        dto.setToken(token);
        return dto;
    }
    @PostMapping("/login")
    public PatientResponseDto login(@RequestBody LogInRequestDto request){

        Patient patient=patientService.logInPatient(request.getEmail(),request.getPassword());

        Map<String, Object>claims=new HashMap<>();

        claims.put("role","Patient");
        claims.put("id",patient.getId());

        String token=jwtService.generateToken(patient.getEmail(),claims);
        PatientResponseDto dto=modelMapper.map(patient, PatientResponseDto.class);

        if (patient.getInsurancePlan() != null) {
            dto.setInsurancePlanName(patient.getInsurancePlan().getName());
        }
        dto.setToken(token);
        return dto;
    }

    @GetMapping("/{id}")
    public PatientResponseDto getPatientById(@PathVariable Long id){
        AuthUtils.requireSelf("Patient", id);
        Patient patient=patientService.getPatientById(id);
        return modelMapper.map(patient, PatientResponseDto.class);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void>deletePatient(@PathVariable Long id){
        AuthUtils.requireSelf("Patient", id);
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public PatientResponseDto updatePatient(@PathVariable Long id, @RequestBody PatientUpdateRequestDto request){
        AuthUtils.requireSelf("Patient", id);
        Patient updateInfo = new Patient();
        updateInfo.setFirstName(request.getFirstName());
        updateInfo.setLastName(request.getLastName());
        updateInfo.setPhone(request.getPhone());
        updateInfo.setAge(request.getAge());

        Patient updatedPatient = patientService.updatePatient(id, updateInfo);
        return modelMapper.map(updatedPatient, PatientResponseDto.class);
    }
}