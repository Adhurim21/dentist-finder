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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    void register_returnsRegisteredPatientWithToken() throws Exception {
        InsurancePlan plan = new InsurancePlan();
        plan.setName("INSURANCEPLAN");

        Patient patient = new Patient();
        patient.setId(1L);
        patient.setFirstName("Mike");
        patient.setLastName("Jones");
        patient.setAge(30);
        patient.setEmail("ABCDEF@GMAIL.COM");
        patient.setPassword("ABCDEF1234%%");
        patient.setInsurancePlan(plan);

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setFirstName("Mike");
        dto.setLastName("Jones");
        dto.setAge(30);
        dto.setEmail("ABCDEF@GMAIL.COM");

        when(patientService.registerPatient(any(Patient.class))).thenReturn(patient);
        when(modelMapper.map(any(Patient.class), eq(PatientResponseDto.class))).thenReturn(dto);
        when(jwtService.generateToken(eq("ABCDEF@GMAIL.COM"), any())).thenReturn("fake-jwt-token");

        String requestBody = """
            {
                "firstName": "Mike",
                "lastName": "Jones",
                "age": 30,
                "email": "ABCDEF@GMAIL.COM",
                "password": "ABCDEF1234%%"
            }
            """;

        mockMvc.perform(post("/patients/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mike"))
                .andExpect(jsonPath("$.lastName").value("Jones"))
                .andExpect(jsonPath("$.email").value("ABCDEF@GMAIL.COM"))
                .andExpect(jsonPath("$.insurancePlanName").value("INSURANCEPLAN"))
                .andExpect(jsonPath("$.token").value("fake-jwt-token"));
    }

    @Test
    void logInPatient() throws Exception {
        Patient patient=new Patient();
        patient.setId(1L);
        patient.setEmail("ABCDEF@GMAIL.COM");
        patient.setPassword("ABCDEF1234%%");

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setEmail("ABCDEF@GMAIL.COM");

        when(patientService.logInPatient("ABCDEF@GMAIL.COM","ABCDEF1234%%")).thenReturn(patient);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);
        when(jwtService.generateToken(eq("ABCDEF@GMAIL.COM"), any())).thenReturn("fake-jwt-token");

        String requestBody = """
            {
                "email": "ABCDEF@GMAIL.COM",
                "password": "ABCDEF1234%%"
            }
            """;

        mockMvc.perform(post("/patients/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ABCDEF@GMAIL.COM"))
                .andExpect(jsonPath("$.token").value("fake-jwt-token"));
    }
    }