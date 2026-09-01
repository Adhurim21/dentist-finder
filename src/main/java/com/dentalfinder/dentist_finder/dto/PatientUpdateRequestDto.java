package com.dentalfinder.dentist_finder.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientUpdateRequestDto {

    private String firstName;
    private String lastName;
    private String phone;
    private int age;
}
