package com.gustavo.challenge.domain.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gustavo.challenge.domain.model.Agency;

public interface AgencyRepository extends JpaRepository<Agency, UUID> {
    boolean existsByName(String name);
}