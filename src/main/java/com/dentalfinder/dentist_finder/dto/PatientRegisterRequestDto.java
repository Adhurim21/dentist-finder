package com.dentalfinder.dentist_finder.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientRegisterRequestDto {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phone;
    private int age;
    private Long insurancePlanId;
}
