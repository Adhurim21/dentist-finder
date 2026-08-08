package com.dentalfinder.dentist_finder.repository;
import com.dentalfinder.dentist_finder.model.Dentist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DentistRepository extends JpaRepository<Dentist,Long> {


    List<Dentist> findByFirstNameContainingIgnoreCase(String firstName);

    List<Dentist> findByLastNameContainingIgnoreCase(String lastName);

    List<Dentist> findByCityContainingIgnoreCase(String city);

    Optional<Dentist> findByEmail(String email);

    List<Dentist> findByAcceptedInsurancePlans_Id(Long insurancePlanId);

    List<Dentist> findBySpecialtiesContainingIgnoreCase(String specialty);

    boolean existsByEmail(String email);
}
