package com.ryb.ihs.repository;

import com.ryb.ihs.model.Individual;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IndividualRepository extends JpaRepository<Individual, Long> {
    Optional<Individual> findByAadhaar(String aadhaar);
    List<Individual> findByAadhaarContainingIgnoreCaseOrNameContainingIgnoreCase(String aadhaar, String name);
}
