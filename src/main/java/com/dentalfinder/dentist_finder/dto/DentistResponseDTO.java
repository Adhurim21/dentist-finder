package com.dentalfinder.dentist_finder.dto;

import com.dentalfinder.dentist_finder.model.InsurancePlan;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DentistResponseDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String clinicName;
    private String address;
    private String email;
    private String phone;
    private String city;
    private String state;
    private String zipCode;
    private String timeZone;
    private List<String> specialties;
    private String about;
    private String token;
    private String refreshToken;
    private List<InsurancePlan> acceptedInsurancePlans;
}
