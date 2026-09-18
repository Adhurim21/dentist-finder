package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.security.AuthenticatedUser;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);
        dto.setFirstName("Mike");

        when(dentistService.searchByFirstName("Mike")).thenReturn(List.of(dentist));
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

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

        DentistResponseDTO dto=new DentistResponseDTO();
        dto.setId(1L);
        dto.setLastName("Jones");

        when(dentistService.searchByLastName("Jones")).thenReturn(List.of(dentist));
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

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
                    "email": "ABCDE1234@GMAIL.COM",
                    "password": "tomi12456@@#"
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
    void searchByCity_returnCorrectDentists()throws Exception{
        Dentist dentist=new Dentist();
        dentist.setId(1L);
        dentist.setCity("SEATTLE");

        DentistResponseDTO dto=new DentistResponseDTO();
        dto.setId(1L);
        dto.setCity("SEATTLE");


        Page<Dentist> dentistPage = new PageImpl<>(List.of(dentist));

        when(dentistService.searchByCity(eq("SEATTLE"),any(Pageable.class))).thenReturn(dentistPage);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search/city").param("city","SEATTLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].city").value("SEATTLE"));
    }

    @Test
    void searchByInsurancePlan_returnsCorrectDentists() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);

        Page<Dentist> dentistPage = new PageImpl<>(List.of(dentist));

        when(dentistService.searchByInsurancePlan(eq(1L), any(Pageable.class))).thenReturn(dentistPage);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search/insurance").param("insurancePlanId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void searchBySpeciality_returnsCorrectDentists() throws Exception {
        Dentist dentist = new Dentist();
        dentist.setId(1L);
        dentist.setSpecialties(List.of("Orthodontics"));

        DentistResponseDTO dto = new DentistResponseDTO();
        dto.setId(1L);
        dto.setSpecialties(List.of("Orthodontics"));

        Page<Dentist> dentistPage = new PageImpl<>(List.of(dentist));

        when(dentistService.searchBySpeciality(eq("Orthodontics"), any(Pageable.class))).thenReturn(dentistPage);
        when(modelMapper.map(dentist, DentistResponseDTO.class)).thenReturn(dto);

        mockMvc.perform(get("/dentists/search/speciality").param("speciality", "Orthodontics"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].specialties[0]").value("Orthodontics"));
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
                "firstName": "Sarah"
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
        mockMvc.perform(delete("/dentists/delete/1"))
                .andExpect(status().isNoContent());
    }
}
