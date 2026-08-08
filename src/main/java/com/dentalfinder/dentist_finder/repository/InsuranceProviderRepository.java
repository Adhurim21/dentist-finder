package com.dentalfinder.dentist_finder.repository;

import com.dentalfinder.dentist_finder.model.InsuranceProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InsuranceProviderRepository extends JpaRepository<InsuranceProvider, Long> {

    List<InsuranceProvider>findByNameContainingIgnoreCase(String name);

    boolean existsByName(String name);

}
