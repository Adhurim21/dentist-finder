package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.InsuranceProvider;
import com.dentalfinder.dentist_finder.repository.InsuranceProviderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsuranceProviderService {

    private final InsuranceProviderRepository insuranceProviderRepository;

    public InsuranceProviderService(InsuranceProviderRepository insuranceProviderRepository) {
        this.insuranceProviderRepository = insuranceProviderRepository;
    }

    public List<InsuranceProvider>searchByName(String name){
       return insuranceProviderRepository.findByNameContainingIgnoreCase(name);
    }
}
