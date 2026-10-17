package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientDeleteRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientEmailChangeRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientPasswordChangeRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientRegisterRequestDto;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.dto.PatientUpdateRequestDto;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.RefreshToken;
import com.dentalfinder.dentist_finder.security.AuthUtils;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.DentistPatientRelationshipService;
import com.dentalfinder.dentist_finder.service.PatientService;
import jakarta.validation.Valid;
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
    private final DentistPatientRelationshipService dentistPatientRelationshipService;
    private final RefreshTokenService refreshTokenService;


    public PatientController(PatientService patientService, ModelMapper modelMapper, JwtService jwtService, AvailabilitySlotService availabilitySlotService, DentistPatientRelationshipService dentistPatientRelationshipService, RefreshTokenService refreshTokenService) {
        this.patientService = patientService;
        this.modelMapper = modelMapper;
        this.jwtService = jwtService;
        this.dentistPatientRelationshipService = dentistPatientRelationshipService;
        this.refreshTokenService = refreshTokenService;
    }

    @GetMapping("/search/name")
    public Page<PatientResponseDto> searchMyPatientsBySearchTerm(
            @RequestParam Long dentistId,
            @RequestParam String searchTerm,
            Pageable pageable) {
        AuthUtils.requireSelf("Dentist", dentistId);
        Page<Patient> patients = dentistPatientRelationshipService.searchDentistsOwnPatientsBySearchTerm(dentistId, searchTerm, pageable);
        return patients.map(patient -> modelMapper.map(patient, PatientResponseDto.class));
    }

    @PostMapping("/register")
    public PatientResponseDto register(@Valid @RequestBody PatientRegisterRequestDto request) {
        Patient newPatient = new Patient();
        newPatient.setFirstName(request.getFirstName());
        newPatient.setLastName(request.getLastName());
        newPatient.setEmail(request.getEmail());
        newPatient.setPassword(request.getPassword());
        newPatient.setPhone(request.getPhone());

        Patient savedPatient = patientService.registerPatient(newPatient, request.getInsurancePlanId());
        Map<String,Object> claims=new HashMap<>();
        claims.put("role","Patient");
        claims.put("id",savedPatient.getId());

        String token=jwtService.generateToken(savedPatient.getEmail(),claims);
        String refreshToken = refreshTokenService.createRefreshToken(savedPatient.getEmail(), "Patient");

        PatientResponseDto dto = modelMapper.map(savedPatient, PatientResponseDto.class);
        if (savedPatient.getInsurancePlan() != null) {
            dto.setInsurancePlanName(savedPatient.getInsurancePlan().getName());
        }
        dto.setToken(token);
        dto.setRefreshToken(refreshToken);
        return dto;
    }
    @PostMapping("/login")
    public PatientResponseDto login(@Valid @RequestBody LogInRequestDto request){

        Patient patient=patientService.logInPatient(request.getEmail(),request.getPassword());

        Map<String, Object>claims=new HashMap<>();

        claims.put("role","Patient");
        claims.put("id",patient.getId());

        String token=jwtService.generateToken(patient.getEmail(),claims);
        String refreshToken = refreshTokenService.createRefreshToken(patient.getEmail(), "Patient");

        PatientResponseDto dto=modelMapper.map(patient, PatientResponseDto.class);


        if (patient.getInsurancePlan() != null) {
            dto.setInsurancePlanName(patient.getInsurancePlan().getName());
        }
        dto.setToken(token);
        dto.setRefreshToken(refreshToken);
        return dto;
    }

    @GetMapping("/{id}")
    public PatientResponseDto getPatientById(@PathVariable Long id){
        AuthUtils.requireSelf("Patient", id);
        Patient patient=patientService.getPatientById(id);
        return toResponseDto(patient);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void>deletePatient(@PathVariable Long id, @Valid @RequestBody PatientDeleteRequestDto request){
        AuthUtils.requireSelf("Patient", id);
        patientService.deletePatient(id, request.getCurrentPassword());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/email")
    public PatientResponseDto changeEmail(@PathVariable Long id, @Valid @RequestBody PatientEmailChangeRequestDto request){
        AuthUtils.requireSelf("Patient", id);
        Patient patient = patientService.changeEmail(id, request.getCurrentPassword(), request.getNewEmail());

        // The access token's subject is the email, so issue one with the new email
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "Patient");
        claims.put("id", patient.getId());
        PatientResponseDto dto = toResponseDto(patient);
        dto.setToken(jwtService.generateToken(patient.getEmail(), claims));
        return dto;
    }

    @PutMapping("/{id}/password")
    public Map<String, String> changePassword(@PathVariable Long id, @Valid @RequestBody PatientPasswordChangeRequestDto request){
        AuthUtils.requireSelf("Patient", id);
        Patient patient = patientService.changePassword(id, request.getCurrentPassword(), request.getNewPassword());

        // Every refresh token was revoked; keep this device signed in with a new one
        String refreshToken = refreshTokenService.createRefreshToken(patient.getEmail(), "Patient");
        return Map.of("refreshToken", refreshToken);
    }

    @PutMapping("/{id}")
    public PatientResponseDto updatePatient(@PathVariable Long id, @Valid @RequestBody PatientUpdateRequestDto request){
        AuthUtils.requireSelf("Patient", id);
        Patient updateInfo = new Patient();
        updateInfo.setFirstName(request.getFirstName());
        updateInfo.setLastName(request.getLastName());
        updateInfo.setPhone(request.getPhone());

        Patient updatedPatient = patientService.updatePatient(id, updateInfo, request.getInsurancePlanId());
        return toResponseDto(updatedPatient);
    }

    private PatientResponseDto toResponseDto(Patient patient) {
        PatientResponseDto dto = modelMapper.map(patient, PatientResponseDto.class);
        if (patient.getInsurancePlan() != null) {
            dto.setInsurancePlanId(patient.getInsurancePlan().getId());
            dto.setInsurancePlanName(patient.getInsurancePlan().getName());
        }
        return dto;
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody Map<String, String> body) {
        String refreshTokenValue = body.get("refreshToken");
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(refreshTokenValue);

        if (!"Patient".equalsIgnoreCase(refreshToken.getRole())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        Patient patient = patientService.getPatientByEmail(refreshToken.getEmail());

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", refreshToken.getRole());
        claims.put("id", patient.getId());
        String newAccessToken = jwtService.generateToken(refreshToken.getEmail(), claims);

        return Map.of("accessToken", newAccessToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Map<String, String> body) {
        refreshTokenService.revokeToken(body.get("refreshToken"));
        return ResponseEntity.noContent().build();
    }
}