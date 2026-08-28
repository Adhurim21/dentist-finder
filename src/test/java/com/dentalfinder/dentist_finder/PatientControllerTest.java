package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.controller.PatientController;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import com.dentalfinder.dentist_finder.service.PatientService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)

public class PatientControllerTest {

    @Autowired
   private MockMvc mockMvc;

    @MockitoBean
   private PatientService patientService;

    @MockitoBean
    private ModelMapper modelMapper;


    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

    @Test
    void searchByFirstName_ReturnsCorrectPatients()throws Exception{
        Patient patient=new Patient();
        patient.setId(1L);
        patient.setFirstName("Mike");

        PatientResponseDto dto=new PatientResponseDto();
        dto.setId(1L);
        dto.setFirstName("Mike");

        Page<Patient> patientPage = new PageImpl<>(List.of(patient));

        when(patientService.searchByFirstName(eq("Mike"),any(Pageable.class))).thenReturn(patientPage);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);


        mockMvc.perform(get("/patients/search/firstName").param("firstName","Mike"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("Mike"));
    }


    @Test
    void searchByLastName_ReturnsCorrectPatients()throws Exception{
        Patient patient=new Patient();
        patient.setId(1L);
        patient.setLastName("Jones");

        PatientResponseDto dto=new PatientResponseDto();
        dto.setId(1L);
        dto.setLastName("Jones");

        Page<Patient> patientPage = new PageImpl<>(List.of(patient));

        when(patientService.searchByLastName(eq("Jones"),any(Pageable.class))).thenReturn(patientPage);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);


        mockMvc.perform(get("/patients/search/lastName").param("lastName","Jones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].lastName").value("Jones"));
    }

    @Test
    void registerPatient()throws Exception{
        Patient patient=new Patient();
        patient.setId(1L);
        patient.setFirstName("Mike");
        patient.setLastName("Jones");
        patient.setAge(30);
        patient.setEmail("ABCDER@GMAIL.COM");
        patient.setPassword("ABCDEFG1234%%");
        patient.setInsurancePlan();

    }
}