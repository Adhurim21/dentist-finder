package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.config.SecurityConfig;
import com.dentalfinder.dentist_finder.controller.PatientController;
import com.dentalfinder.dentist_finder.dto.PatientResponseDto;
import com.dentalfinder.dentist_finder.exception.TooManyAttemptsException;
import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.security.JwtFilter;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.AvailabilitySlotService;
import com.dentalfinder.dentist_finder.service.DentistPatientRelationshipService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import com.dentalfinder.dentist_finder.service.PatientService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests the real security layer: the token filter and the access rules.
 * The other controller tests skip the filter and set the logged-in user by hand.
 */
@WebMvcTest(PatientController.class)
@Import({SecurityConfig.class, JwtFilter.class, JwtService.class})
@TestPropertySource(properties = "jwt.secret=test-secret-test-secret-test-secret-123456")
class SecurityRulesTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-123456";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private ModelMapper modelMapper;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

    @MockitoBean
    private AvailabilitySlotService availabilitySlotService;

    @MockitoBean
    private DentistPatientRelationshipService dentistPatientRelationshipService;

    private String tokenFor(String role, long id) {
        return jwtService.generateToken("someone@example.com", Map.of("role", role, "id", id));
    }

    @Test
    void protectedEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_withExpiredToken_returns401() throws Exception {
        String expired = Jwts.builder()
                .claims(Map.of("role", "Patient", "id", 1L))
                .subject("someone@example.com")
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .compact();

        mockMvc.perform(get("/patients/1").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpoint_withTokenSignedByAnotherKey_returns401() throws Exception {
        String forged = Jwts.builder()
                .claims(Map.of("role", "Patient", "id", 1L))
                .subject("someone@example.com")
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor("another-secret-another-secret-another-1".getBytes()))
                .compact();

        mockMvc.perform(get("/patients/1").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patient_canReadOwnRecord_withValidToken() throws Exception {
        Patient patient = new Patient();
        patient.setId(1L);
        PatientResponseDto dto = new PatientResponseDto();
        dto.setId(1L);
        when(patientService.getPatientById(1L)).thenReturn(patient);
        when(modelMapper.map(any(Patient.class), eq(PatientResponseDto.class))).thenReturn(dto);

        mockMvc.perform(get("/patients/1").header("Authorization", "Bearer " + tokenFor("Patient", 1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void patient_cannotReadAnotherPatientsRecord() throws Exception {
        mockMvc.perform(get("/patients/1").header("Authorization", "Bearer " + tokenFor("Patient", 2L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void dentist_cannotUsePatientOwnEndpoint_evenWithSameId() throws Exception {
        mockMvc.perform(get("/patients/1").header("Authorization", "Bearer " + tokenFor("Dentist", 1L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void patient_cannotSearchADentistsPatients() throws Exception {
        mockMvc.perform(get("/patients/search/name")
                        .param("dentistId", "5")
                        .param("searchTerm", "Mike")
                        .header("Authorization", "Bearer " + tokenFor("Patient", 5L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void register_withoutANumberInThePassword_returns400() throws Exception {
        mockMvc.perform(post("/patients/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("onlyletters")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.password").value("Password must contain a letter and a number"));
    }

    @Test
    void register_withoutALetterInThePassword_returns400() throws Exception {
        mockMvc.perform(post("/patients/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("12345678")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.password").value("Password must contain a letter and a number"));
    }

    @Test
    void responses_carryTheBrowserProtectionHeaders() throws Exception {
        mockMvc.perform(get("/patients/1"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"))
                .andExpect(header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=()"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @Test
    void login_whenLockedOut_returns429_withRetryAfter() throws Exception {
        when(patientService.logInPatient(any(), any())).thenThrow(new TooManyAttemptsException(600));

        mockMvc.perform(post("/patients/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"mike@example.com\",\"password\":\"Password123!\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "600"))
                .andExpect(content().string("Too many login attempts. Try again in 10 minute(s)."));
    }

    private String registerBody(String password) {
        return """
                {"firstName":"Mike","lastName":"Jones","email":"mike@example.com","password":"%s","phone":"6175550100"}
                """.formatted(password);
    }
}
