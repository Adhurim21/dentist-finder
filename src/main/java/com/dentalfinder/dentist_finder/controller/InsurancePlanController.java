package com.dentalfinder.dentist_finder.controller;


import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.service.InsurancePlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/insurancePlans")
public class InsurancePlanController {
    private final InsurancePlanService insurancePlanService;

    public InsurancePlanController(InsurancePlanService insurancePlanService) {
        this.insurancePlanService = insurancePlanService;
    }

    @GetMapping("/byProvider")
    public List<InsurancePlan> searchByProvider(@RequestParam Long providerId){
        return insurancePlanService.findAllInsurancePlansByProvider(providerId);
    }
}
