package com.dentalfinder.dentist_finder.dto;

import com.dentalfinder.dentist_finder.model.InsurancePlan;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// What a visitor sees on a dentist's profile: no email, phone or tokens
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DentistProfileDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String clinicName;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private List<String> specialties;
    private String about;
    private List<InsurancePlan> acceptedInsurancePlans;
}
