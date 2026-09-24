package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.dto.DentistRegisterRequestDto;
import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.dto.DentistUpdateRequestDto;
import com.dentalfinder.dentist_finder.dto.LogInRequestDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.RefreshToken;
import com.dentalfinder.dentist_finder.security.AuthUtils;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dentists")
public class DentistController {

    private final DentistService dentistService;
    private final ModelMapper modelMapper;
    private final JwtService jwtService;
    private final InsuranceProviderService insuranceProviderService;
    private final RefreshTokenService refreshTokenService;

    public DentistController(DentistService dentistService, ModelMapper modelMapper, JwtService jwtService, InsuranceProviderService insuranceProviderService, RefreshTokenService refreshTokenService) {
        this.dentistService = dentistService;
        this.modelMapper = modelMapper;
        this.jwtService = jwtService;
        this.insuranceProviderService = insuranceProviderService;
        this.refreshTokenService = refreshTokenService;
    }

    @GetMapping("/search/firstName")
    public List<DentistResponseDTO> searchByFirstName(@RequestParam String firstName) {
        List<Dentist> dentists = dentistService.searchByFirstName(firstName);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }

    @GetMapping("/search/lastName")
    public List<DentistResponseDTO> searchByLastName(@RequestParam String lastName) {
        List<Dentist> dentists = dentistService.searchByLastName(lastName);
        return dentists.stream()
                .map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class))
                .toList();
    }

    @GetMapping("/{id}")
    public DentistResponseDTO getDentistById(@PathVariable Long id) {
        Dentist dentist = dentistService.getDentistById(id);
        return modelMapper.map(dentist, DentistResponseDTO.class);
    }

    @PostMapping("/register")
    public DentistResponseDTO register(@Valid @RequestBody DentistRegisterRequestDto request) {
        Dentist newDentist = new Dentist();
        newDentist.setFirstName(request.getFirstName());
        newDentist.setLastName(request.getLastName());
        newDentist.setClinicName(request.getClinicName());
        newDentist.setEmail(request.getEmail());
        newDentist.setPassword(request.getPassword());
        newDentist.setPhone(request.getPhone());
        newDentist.setAddress(request.getAddress());
        newDentist.setCity(request.getCity());
        newDentist.setState(request.getState());
        newDentist.setZipCode(request.getZipCode());
        newDentist.setSpecialties(request.getSpecialties());

        Dentist savedDentist = dentistService.registerDentist(newDentist);
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "Dentist");
        claims.put("id", savedDentist.getId());
        String token = jwtService.generateToken(savedDentist.getEmail(), claims);
        String refreshToken = refreshTokenService.createRefreshToken(savedDentist.getEmail(), "Dentist");
        DentistResponseDTO dto = modelMapper.map(savedDentist, DentistResponseDTO.class);
        dto.setToken(token);
        dto.setRefreshToken(refreshToken);
        return dto;
    }

    @PostMapping("/login")
    public DentistResponseDTO login(@Valid @RequestBody LogInRequestDto request) {
        Dentist dentist = dentistService.login(request.getEmail(), request.getPassword());
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "Dentist");
        claims.put("id", dentist.getId());
        String token = jwtService.generateToken(dentist.getEmail(), claims);
        String refreshToken = refreshTokenService.createRefreshToken(dentist.getEmail(), "Dentist");
        DentistResponseDTO dto = modelMapper.map(dentist, DentistResponseDTO.class);
        dto.setToken(token);
        dto.setRefreshToken(refreshToken);
        return dto;
    }

    @GetMapping("/search/city")
    public Page<DentistResponseDTO> searchByCity(@RequestParam String city, Pageable pageable) {
        Page<Dentist> dentists = dentistService.searchByCity(city, pageable);
        return dentists.map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class));
    }

    @GetMapping("/search/insurance")
    public Page<DentistResponseDTO> searchByInsurancePlan(@RequestParam Long insurancePlanId, Pageable pageable) {
        Page<Dentist> dentists = dentistService.searchByInsurancePlan(insurancePlanId, pageable);
        return dentists.map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class));
    }

    @GetMapping("/search/speciality")
    public Page<DentistResponseDTO> searchBySpeciality(@RequestParam String speciality, Pageable pageable) {
        Page<Dentist> dentists = dentistService.searchBySpeciality(speciality, pageable);
        return dentists.map(dentist -> modelMapper.map(dentist, DentistResponseDTO.class));
    }

    @PutMapping("/{id}/insurance-plans/{planId}")
    public DentistResponseDTO addInsurancePlan(@PathVariable Long id, @PathVariable("planId") Long insurancePlanId) {
        AuthUtils.requireSelf("Dentist", id);
        Dentist dentist = dentistService.addInsurancePlan(id, insurancePlanId);
        DentistResponseDTO dto = modelMapper.map(dentist, DentistResponseDTO.class);
        return dto;
    }

    @DeleteMapping("/{id}/insurance-plans/{planId}")
    public DentistResponseDTO removeInsurancePlan(@PathVariable Long id, @PathVariable("planId") Long insurancePlanId) {
        AuthUtils.requireSelf("Dentist", id);
        Dentist dentist = dentistService.removeInsurancePlan(id, insurancePlanId);
        DentistResponseDTO dto = modelMapper.map(dentist, DentistResponseDTO.class);
        return dto;
    }

    @PutMapping("/{id}")
    public DentistResponseDTO updateDentist(@PathVariable Long id, @Valid @RequestBody DentistUpdateRequestDto request) {
        AuthUtils.requireSelf("Dentist", id);
        Dentist updatedInfo = new Dentist();
        updatedInfo.setFirstName(request.getFirstName());
        updatedInfo.setLastName(request.getLastName());
        updatedInfo.setPhone(request.getPhone());
        updatedInfo.setSpecialties(request.getSpecialties());
        updatedInfo.setCity(request.getCity());
        updatedInfo.setState(request.getState());
        updatedInfo.setZipCode(request.getZipCode());

        Dentist updatedDentist = dentistService.updateDentist(id, updatedInfo);
        return modelMapper.map(updatedDentist, DentistResponseDTO.class);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteDentist(@PathVariable Long id){
        AuthUtils.requireSelf("Dentist", id);
        dentistService.deleteDentist(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody Map<String, String> body) {
        String refreshTokenValue = body.get("refreshToken");
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(refreshTokenValue);

        if (!"Dentist".equalsIgnoreCase(refreshToken.getRole())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        Dentist dentist = dentistService.getDentistByEmail(refreshToken.getEmail());

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", refreshToken.getRole());
        claims.put("id", dentist.getId());
        String newAccessToken = jwtService.generateToken(refreshToken.getEmail(), claims);

        return Map.of("accessToken", newAccessToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Map<String, String> body) {
        refreshTokenService.revokeToken(body.get("refreshToken"));
        return ResponseEntity.noContent().build();
    }
}