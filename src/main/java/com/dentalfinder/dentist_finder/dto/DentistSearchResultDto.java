package com.dentalfinder.dentist_finder.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// What the public dentist search returns: no email, phone, tokens or insurance details
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DentistSearchResultDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String clinicName;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String timeZone;
    private List<String> specialties;
}
