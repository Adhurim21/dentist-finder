package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.repository.InsurancePlanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsurancePlanService {

    private final InsurancePlanRepository insurancePlanRepository;

    public InsurancePlanService(InsurancePlanRepository insurancePlanRepository) {
        this.insurancePlanRepository = insurancePlanRepository;
    }

    public List<InsurancePlan> findAllInsurancePlansByProvider(Long providerId){
        return insurancePlanRepository.findByInsuranceProvider_Id(providerId);
    }
}
