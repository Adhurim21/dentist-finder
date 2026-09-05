package com.dentalfinder.dentist_finder.service;

import com.dentalfinder.dentist_finder.model.Patient;
import com.dentalfinder.dentist_finder.repository.DentistPatientRelationshipRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class DentistPatientRelationshipService {

    private final DentistPatientRelationshipRepository dentistPatientRelationshipRepository;

    public DentistPatientRelationshipService(DentistPatientRelationshipRepository dentistPatientRelationshipRepository) {
        this.dentistPatientRelationshipRepository = dentistPatientRelationshipRepository;
    }

    public Page<Patient> searchDentistsOwnPatientsBySearchTerm(Long dentistId, String searchTerm, Pageable pageable) {
        if (dentistId == null) {
            throw new IllegalArgumentException("Dentist id is required");
        }
        if (searchTerm == null || searchTerm.isBlank()) {
            throw new IllegalArgumentException("Search term is required");
        }
        return dentistPatientRelationshipRepository.findPatientsByDentistAndFirstOrLastName(dentistId, searchTerm, pageable);
    }

}