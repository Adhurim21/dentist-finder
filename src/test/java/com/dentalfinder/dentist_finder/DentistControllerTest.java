package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.dto.DentistSearchResultDto;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.model.RefreshToken;
import com.dentalfinder.dentist_finder.security.AuthenticatedUser;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.security.RefreshTokenService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DentistController.class)
public class DentistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DentistService dentistService;

    @MockitoBean
    private ModelMapper modelMapper;


    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private RefreshTokenService refreshTokenService;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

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
     void searchByFirstName_returnsCorrectDentists() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);
        dentist.setFirstName("Mike");

        DentistSearchResultDto dto = new DentistSearchResultDto();
        dto.setId(1L);
        dto.setFirstName("Mike");

        when(dentistService.searchByFirstName("Mike")).thenReturn(List.of(dentist));
        when(modelMapper.map(dentist, DentistSearchResultDto.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search/firstName").param("firstName", "Mike"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName"
                ).value("Mike"));



    }
    @Test
     void searchByLastName_returnsCorrectDentists()throws Exception{
        Dentist dentist=new Dentist();
        dentist.setId(1L);
        dentist.setLastName("Jones");

        DentistSearchResultDto dto=new DentistSearchResultDto();
        dto.setId(1L);
        dto.setLastName("Jones");

        when(dentistService.searchByLastName("Jones")).thenReturn(List.of(dentist));
        when(modelMapper.map(dentist, DentistSearchResultDto.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search/lastName").param("lastName","Jones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastName").value("Jones"));
    }

    @Test
     void getDentistById_returnsCorrectDentist()throws Exception{
        Dentist dentist=new Dentist();
        dentist.setId(1L);

        DentistResponseDTO dto=new DentistResponseDTO();
        dto.setId(1L);

        when(dentistService.getDentistById(1L)).thenReturn(dentist);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        authenticateAs(1L, "Dentist");      // the full record is only for its owner

        mockMvc.perform(get("/dentists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void register_returnsRegisteredDentistWithToken() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);
        dentist.setFirstName("Mike");
        dentist.setLastName("Smith");
        dentist.setEmail("ABCDE1234@GMAIL.COM");
        dentist.setPassword("tomi12456@@#");

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);
        dto.setFirstName("Mike");
        dto.setLastName("Smith");
        dto.setEmail("ABCDE1234@GMAIL.COM");

        when(dentistService.registerDentist(any(Dentist.class))).thenReturn(dentist);
        when(modelMapper.map(any(Dentist.class), eq(DentistResponseDTO.class))).thenReturn(dto);
        when(jwtService.generateToken(eq("ABCDE1234@GMAIL.COM"), any())).thenReturn("fake-jwt-token");

        String requestBody = """
                {
                    "firstName": "Mike",
                    "lastName": "Smith",
                    "clinicName": "Smile Clinic",
                    "email": "ABCDE1234@GMAIL.COM",
                    "password": "tomi12456@@#",
                    "phone": "1234567890",
                    "address": "1 Main St",
                    "city": "Boston",
                    "state": "MA",
                    "zipCode": "02101"
                }
                """;

        mockMvc.perform(post("/dentists/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mike"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.email").value("ABCDE1234@GMAIL.COM"))
                .andExpect(jsonPath("$.token").value("fake-jwt-token"));
    }


    @Test
    void logIn()throws Exception{
        Dentist dentist=new Dentist();
        dentist.setId(1L);
        dentist.setEmail("ABCDE1234@GMAIL.COM");
        dentist.setPassword("tomi12456@@#");

        DentistResponseDTO dto=new DentistResponseDTO();
        dto.setId(1L);
        dto.setEmail("ABCDE1234@GMAIL.COM");



        when(dentistService.login("ABCDE1234@GMAIL.COM","tomi12456@@#")).thenReturn(dentist);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);
        when(jwtService.generateToken(eq("ABCDE1234@GMAIL.COM"), any())).thenReturn("fake-jwt-token");

        String requestBody = """
            {
                "email": "ABCDE1234@GMAIL.COM",
                "password": "tomi12456@@#"
            }
            """;

        mockMvc.perform(post("/dentists/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ABCDE1234@GMAIL.COM"))
                .andExpect(jsonPath("$.token").value("fake-jwt-token"));
    }
    @Test
    void search_withCityOnly_returnsDentists() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);
        dentist.setCity("Boston");

        DentistSearchResultDto dto = new DentistSearchResultDto();
        dto.setId(1L);
        dto.setCity("Boston");

        Page<Dentist> dentistPage = new PageImpl<>(List.of(dentist));

        when(dentistService.search(eq("Boston"), isNull(), isNull(), any(Pageable.class))).thenReturn(dentistPage);
        when(modelMapper.map(dentist, DentistSearchResultDto.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search").param("city", "Boston"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].city").value("Boston"))
                .andExpect(jsonPath("$.content[0].email").doesNotExist())
                .andExpect(jsonPath("$.content[0].phone").doesNotExist());
    }

    @Test
    void search_withAllFilters_passesEachFilterToService() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);

        DentistSearchResultDto dto = new DentistSearchResultDto();
        dto.setId(1L);

        Page<Dentist> dentistPage = new PageImpl<>(List.of(dentist));

        when(dentistService.search(eq("Boston"), eq("Cleaning"), eq(3L), any(Pageable.class))).thenReturn(dentistPage);
        when(modelMapper.map(dentist, DentistSearchResultDto.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search")
                        .param("city", "Boston")
                        .param("speciality", "Cleaning")
                        .param("insurancePlanId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void search_withoutCity_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/dentists/search").param("speciality", "Cleaning"))
                .andExpect(status().isBadRequest());

        verify(dentistService, never()).search(any(), any(), any(), any());
    }

    @Test
    void addInsurancePlan_returnsUpdatedDentist() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);

        when(dentistService.addInsurancePlan(1L, 2L)).thenReturn(dentist);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        authenticateAs(1L, "Dentist");
        mockMvc.perform(put("/dentists/1/insurance-plans/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void removeInsurancePlan_returnsUpdatedDentist() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);

        when(dentistService.removeInsurancePlan(1L, 2L)).thenReturn(dentist);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        authenticateAs(1L, "Dentist");
        mockMvc.perform(delete("/dentists/1/insurance-plans/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
    @Test
    void updateDentist_returnsUpdatedDentist() throws Exception {

        Dentist updatedDentist = new Dentist();
        updatedDentist.setId(1L);
        updatedDentist.setFirstName("Sarah");

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);
        dto.setFirstName("Sarah");

        when(dentistService.updateDentist(eq(1L), any(Dentist.class))).thenReturn(updatedDentist);
        when(modelMapper.map(updatedDentist, DentistResponseDTO.class)).thenReturn(dto);

        String requestBody = """
            {
                "firstName": "Sarah",
                "lastName": "Smith",
                "phone": "1234567890",
                "city": "Boston",
                "state": "MA",
                "zipCode": "02101"
            }
            """;

        authenticateAs(1L, "Dentist");
        mockMvc.perform(put("/dentists/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Sarah"));
    }

    @Test
    void deleteDentist_returnsNoContent ()throws Exception{
        authenticateAs(1L, "Dentist");
        mockMvc.perform(delete("/dentists/delete/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\": \"secret123\"}"))
                .andExpect(status().isNoContent());

        verify(dentistService).deleteDentist(1L, "secret123");
    }

    @Test
    @SuppressWarnings("unchecked")
    void refresh_issuesTokenWithIdClaim() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setEmail("user@example.com");
        refreshToken.setRole("Dentist");

        Dentist dentist = new Dentist();
        dentist.setId(7L);

        when(refreshTokenService.validateRefreshToken("refresh-123")).thenReturn(refreshToken);
        when(dentistService.getDentistByEmail("user@example.com")).thenReturn(dentist);
        when(jwtService.generateToken(eq("user@example.com"), any())).thenReturn("new-access-token");

        mockMvc.perform(post("/dentists/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"refresh-123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"));

        ArgumentCaptor<Map<String, Object>> claims = ArgumentCaptor.forClass(Map.class);
        verify(jwtService).generateToken(eq("user@example.com"), claims.capture());
        // requireSelf reads the id claim; without it every refreshed token gets 403
        assertEquals(7L, claims.getValue().get("id"));
        assertEquals("Dentist", claims.getValue().get("role"));
    }

    @Test
    void refresh_rejectsPatientToken() throws Exception {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setEmail("user@example.com");
        refreshToken.setRole("Patient");

        when(refreshTokenService.validateRefreshToken("refresh-123")).thenReturn(refreshToken);

        mockMvc.perform(post("/dentists/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\": \"refresh-123\"}"))
                .andExpect(status().isBadRequest());

        verify(jwtService, never()).generateToken(anyString(), anyMap());
    }
}
