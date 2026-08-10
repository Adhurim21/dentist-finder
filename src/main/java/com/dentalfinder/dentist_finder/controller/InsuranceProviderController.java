package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.service.InsuranceProviderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dentalfinder.dentist_finder.model.InsuranceProvider;

import java.util.List;

@RestController
@RequestMapping("/insuranceProviders")
public class InsuranceProviderController {
    private final InsuranceProviderService insuranceProviderService;

    public InsuranceProviderController(InsuranceProviderService insuranceProviderService) {
        this.insuranceProviderService = insuranceProviderService;
    }

    @GetMapping("/searchInsuranceProvider")
    public List<InsuranceProvider> searchProviderByName(@RequestParam String name){
        return insuranceProviderService.searchByName(name);
    }

}
