package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.controller.PatientController;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.model.RefreshToken;
import com.dentalfinder.dentist_finder.security.AuthenticatedUser;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.DentistPatientRelationshipService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import com.dentalfinder.dentist_finder.service.PatientService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
public class    PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private ModelMapper modelMapper;


    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

    @MockitoBean
    private AvailabilitySlotService availabilitySlotService;


    @MockitoBean
    private DentistPatientRelationshipService dentistPatientRelationshipService;

    private void authenticateAs(Long id, String role) {
        AuthenticatedUser principal = new AuthenticatedUser(id, "test@example.com", role);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void searchMyPatientsBySearchTerm_ReturnsCorrectPatients() throws Exception {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setFirstName("Mike");

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setFirstName("Mike");

        Page<Patient> patientPage = new PageImpl<>(List.of(patient));

        when(dentistPatientRelationshipService.searchDentistsOwnPatientsBySearchTerm(eq(5L), eq("Mike"), any(Pageable.class)))
                .thenReturn(patientPage);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);

        authenticateAs(5L, "Dentist");
        mockMvc.perform(get("/patients/search/name")
                        .param("dentistId", "5")
                        .param("searchTerm", "Mike"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("Mike"));
    }


    @Test
    void searchMyPatientsBySearchTerm_deniedForDifferentDentist() throws Exception {
        authenticateAs(11L, "Dentist");
        mockMvc.perform(get("/patients/search/name")
                        .param("dentistId", "5")
                        .param("searchTerm", "Mike"))
                .andExpect(status().isForbidden());
    }
    @Test
    void register_returnsRegisteredPatientWithToken() throws Exception {
        InsurancePlan plan = new InsurancePlan();
        plan.setName("INSURANCEPLAN");

        Patient patient = new Patient();
        patient.setId(1L);
        patient.setFirstName("Mike");
        patient.setLastName("Jones");
        patient.setEmail("ABCDEF@GMAIL.COM");
        patient.setPassword("ABCDEF1234%%");
        patient.setInsurancePlan(plan);

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setFirstName("Mike");
        dto.setLastName("Jones");
        dto.setEmail("ABCDEF@GMAIL.COM");

        when(patientService.registerPatient(any(Patient.class), eq(1L))).thenReturn(patient);
        when(modelMapper.map(any(Patient.class), eq(PatientResponseDto.class))).thenReturn(dto);
        when(jwtService.generateToken(eq("ABCDEF@GMAIL.COM"), any())).thenReturn("fake-jwt-token");

        String requestBody = """
                {
                    "firstName": "Mike",
                    "lastName": "Jones",
                    "email": "ABCDEF@GMAIL.COM",
                    "password": "ABCDEF1234%%",
                    "phone": "1234567890",
                    "insurancePlanId": 1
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
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setEmail("ABCDEF@GMAIL.COM");
        patient.setPassword("ABCDEF1234%%");

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setEmail("ABCDEF@GMAIL.COM");

        when(patientService.logInPatient("ABCDEF@GMAIL.COM", "ABCDEF1234%%")).thenReturn(patient);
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

    @Test
    void getPatientById_ReturnsCorrectPatient() throws Exception {
        Patient patient = new Patient();
        patient.setId(1L);

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);

        when(patientService.getPatientById(1L)).thenReturn(patient);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);

        authenticateAs(1L, "Patient");
        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getPatientById_includesInsurancePlanName() throws Exception {
        InsurancePlan insurancePlan = new InsurancePlan();
        insurancePlan.setName("INSURANCEPLAN");

        Patient patient = new Patient();
        patient.setId(1L);
        patient.setInsurancePlan(insurancePlan);

        when(patientService.getPatientById(1L)).thenReturn(patient);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(new PatientResponseDto());

        authenticateAs(1L, "Patient");
        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insurancePlanName").value("INSURANCEPLAN"));
    }

    @Test
    void updatePatient_passesInsurancePlanId() throws Exception {
        InsurancePlan insurancePlan = new InsurancePlan();
        insurancePlan.setName("INSURANCEPLAN");

        Patient updatedPatient = new Patient();
        updatedPatient.setId(1L);
        updatedPatient.setInsurancePlan(insurancePlan);

        when(patientService.updatePatient(eq(1L), any(Patient.class), eq(5L))).thenReturn(updatedPatient);
        when(modelMapper.map(updatedPatient, PatientResponseDto.class)).thenReturn(new PatientResponseDto());

        String requestBody = """
                {
                    "firstName": "John",
                    "lastName": "Smith",
                    "phone": "1234567890",
                    "insurancePlanId": 5
                }
                """;

        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.insurancePlanName").value("INSURANCEPLAN"));
    }

    @Test
    void deletePatient_returnsNoContent() throws Exception {
        authenticateAs(1L, "Patient");
        mockMvc.perform(delete("/patients/delete/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"secret123\"}"))
                .andExpect(status().isNoContent());

        verify(patientService).deletePatient(1L, "secret123");
    }

    @Test
    void deletePatient_requiresCurrentPassword() throws Exception {
        authenticateAs(1L, "Patient");
        mockMvc.perform(delete("/patients/delete/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(patientService, never()).deletePatient(any(), any());
    }

    @Test
    void deletePatient_deniedForDifferentPatient() throws Exception {
        authenticateAs(11L, "Patient");
        mockMvc.perform(delete("/patients/delete/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"secret123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeEmail_returnsPatientWithNewToken() throws Exception {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setEmail("new@example.com");

        PatientResponseDto dto = new PatientResponseDto();
        dto.setEmail("new@example.com");

        when(patientService.changeEmail(1L, "secret123", "new@example.com")).thenReturn(patient);
        when(modelMapper.map(patient, PatientResponseDto.class)).thenReturn(dto);
        when(jwtService.generateToken(eq("new@example.com"), any())).thenReturn("new-jwt-token");

        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newEmail\": \"new@example.com\", \"currentPassword\": \"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.token").value("new-jwt-token"));
    }

    @Test
    void changeEmail_rejectsInvalidEmail() throws Exception {
        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newEmail\": \"not-an-email\", \"currentPassword\": \"secret123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePassword_returnsNewRefreshToken() throws Exception {
        Patient patient = new Patient();
        patient.setId(1L);
        patient.setEmail("user@example.com");

        when(patientService.changePassword(1L, "secret123", "newSecret456")).thenReturn(patient);
        when(refreshTokenService.createRefreshToken("user@example.com", "Patient")).thenReturn("new-refresh");

        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"secret123\", \"newPassword\": \"newSecret456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refreshToken").value("new-refresh"));
    }

    @Test
    void changePassword_rejectsShortPassword() throws Exception {
        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"secret123\", \"newPassword\": \"short\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePatient_returnsUpdatedPatient() throws Exception {
        Patient updatedPatient = new Patient();
        updatedPatient.setId(1L);
        updatedPatient.setLastName("Smith");

        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        dto.setLastName("Smith");

        when(patientService.updatePatient(eq(1L), any(Patient.class), eq(null))).thenReturn(updatedPatient);
        when(modelMapper.map(updatedPatient, PatientResponseDto.class)).thenReturn(dto);

        String requestBody = """
                {
                    "firstName": "John",
                    "lastName": "Smith",
                    "email": "john@gmail.com",
                    "password": "somepassword",
                    "phone": "1234567890"
                }
                """;

        authenticateAs(1L, "Patient");
        mockMvc.perform(put("/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Smith"));
    }

    @Test
    void getPatientById_deniedForDifferentPatient() throws Exception {
        authenticateAs(11L, "Patient");
        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @SuppressWarnings("unchecked")
    void refresh_issuesTokenWithIdClaim() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setEmail("user@example.com");
        refreshToken.setRole("Patient");

        Patient patient = new Patient();
        patient.setId(7L);

        when(refreshTokenService.validateRefreshToken("refresh-123")).thenReturn(refreshToken);
        when(patientService.getPatientByEmail("user@example.com")).thenReturn(patient);
        when(jwtService.generateToken(eq("user@example.com"), any())).thenReturn("new-access-token");

        mockMvc.perform(post("/patients/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"refresh-123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"));

        ArgumentCaptor<Map<String, Object>> claims = ArgumentCaptor.forClass(Map.class);
        verify(jwtService).generateToken(eq("user@example.com"), claims.capture());
        // requireSelf reads the id claim; without it every refreshed token gets 403
        assertEquals(7L, claims.getValue().get("id"));
        assertEquals("Patient", claims.getValue().get("role"));
    }

    @Test
    void refresh_rejectsDentistToken() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setEmail("user@example.com");
        refreshToken.setRole("Dentist");

        when(refreshTokenService.validateRefreshToken("refresh-123")).thenReturn(refreshToken);

        mockMvc.perform(post("/patients/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"refresh-123\"}"))
                .andExpect(status().isBadRequest());

        verify(jwtService, never()).generateToken(anyString(), anyMap());
    }
}
