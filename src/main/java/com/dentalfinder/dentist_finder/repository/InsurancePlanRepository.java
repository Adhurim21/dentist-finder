package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.InsurancePlan;
import com.dentalfinder.dentist_finder.model.InsuranceProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsurancePlanRepository extends JpaRepository<InsurancePlan, Long> {


    List<InsurancePlan> findByInsuranceProvider_Id(Long providerId);

}

