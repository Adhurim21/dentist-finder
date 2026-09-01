package com.dentalfinder.dentist_finder.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DentistUpdateRequestDto {

    private String firstName;
    private String lastName;
    private String phone;
    private List<String> specialties;
    private String city;
    private String state;
    private String zipCode;
}
