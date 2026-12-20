package com.dentalfinder.dentist_finder;


import com.dentalfinder.dentist_finder.controller.InsuranceProviderController;
import com.dentalfinder.dentist_finder.model.InsuranceProvider;
import com.dentalfinder.dentist_finder.security.JwtService;
import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InsuranceProviderController.class)
public class InsuranceProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InsuranceProviderService insuranceProviderService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    public void testThatSearchByNameReturnsInsuranceProviders() throws Exception{
        InsuranceProvider provider = InsuranceProvider.builder().id(1L).name("Johnson Dental").build();
        when(insuranceProviderService.searchByName("John")).thenReturn(List.of(provider));

        mockMvc.perform(get("/insuranceProviders/searchInsuranceProvider").param("name","John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Johnson Dental"))
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
