package com.gustavo.challenge.domain.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.gustavo.challenge.domain.model.Agency;

public interface AgencyRepository extends JpaRepository<Agency, UUID> {
    @Query("SELECT a FROM Agency a WHERE a.deletedAt IS NULL")
    List<Agency> findAllActive();

    boolean existsByName(String name);
}