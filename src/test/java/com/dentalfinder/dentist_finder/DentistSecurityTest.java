package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.config.SecurityConfig;
import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.dto.DentistProfileDto;
import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.security.JwtFilter;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Who may read and change a dentist's record, tested through the real token filter.
 * The full record has the dentist's email and phone, so only the dentist it belongs to may read it.
 */
@WebMvcTest(DentistController.class)
@Import({SecurityConfig.class, JwtFilter.class, JwtService.class})
@TestPropertySource(properties = "jwt.secret=test-secret-test-secret-test-secret-123456")
class DentistSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private DentistService dentistService;

    @MockitoBean
    private ModelMapper modelMapper;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

    private static final String VALID_UPDATE = """
            {"firstName":"Emily","lastName":"Carter","phone":"6175550101","city":"Boston","state":"MA","zipCode":"02116"}
            """;

    private String tokenFor(String role, long id) {
        return jwtService.generateToken("someone@example.com", Map.of("role", role, "id", id));
    }

    @BeforeEach
    void setUp() {
        Dentist dentist = new Dentist();
        when(dentistService.getDentistById(1L)).thenReturn(dentist);

        DentistResponseDTO full = new DentistResponseDTO();
        full.setEmail("emily@example.com");
        full.setPhone("6175550101");
        when(modelMapper.map(any(Dentist.class), eq(DentistResponseDTO.class))).thenReturn(full);

        DentistProfileDto publicProfile = new DentistProfileDto();
        publicProfile.setFirstName("Emily");
        when(modelMapper.map(any(Dentist.class), eq(DentistProfileDto.class))).thenReturn(publicProfile);
    }

    @Test
    void fullRecord_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/dentists/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullRecord_ownerCanRead_andGetsEmailAndPhone() throws Exception {
        mockMvc.perform(get("/dentists/1").header("Authorization", "Bearer " + tokenFor("Dentist", 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("emily@example.com"))
                .andExpect(jsonPath("$.phone").value("6175550101"));
    }

    @Test
    void fullRecord_anotherDentist_returns403() throws Exception {
        mockMvc.perform(get("/dentists/1").header("Authorization", "Bearer " + tokenFor("Dentist", 2)))
                .andExpect(status().isForbidden());
        verify(dentistService, never()).getDentistById(1L);
    }

    @Test
    void fullRecord_aPatient_returns403_evenWithTheSameId() throws Exception {
        mockMvc.perform(get("/dentists/1").header("Authorization", "Bearer " + tokenFor("Patient", 1)))
                .andExpect(status().isForbidden());
        verify(dentistService, never()).getDentistById(1L);
    }

    @Test
    void publicProfile_needsNoLogin_andHasNoEmailOrPhone() throws Exception {
        mockMvc.perform(get("/dentists/search/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Emily"))
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.phone").doesNotExist());
    }

    @Test
    void updatingARecord_anotherDentist_returns403() throws Exception {
        mockMvc.perform(put("/dentists/1")
                        .header("Authorization", "Bearer " + tokenFor("Dentist", 2))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE))
                .andExpect(status().isForbidden());
        verify(dentistService, never()).updateDentist(any(), any());
    }
}
