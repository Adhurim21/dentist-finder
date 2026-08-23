package com.dentalfinder.dentist_finder;

import com.dentalfinder.dentist_finder.controller.DentistController;
import com.dentalfinder.dentist_finder.dto.DentistResponseDTO;
import com.dentalfinder.dentist_finder.model.Dentist;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.service.DentistService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import org.junit.jupiter.api.Test;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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


    @Test
    public void searchByFirstName_returnsCorrectDentists() throws Exception {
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
    public void searchByLastName_returnsCorrectDentists()throws Exception{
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
}