package com.gustavo.challenge.application.port.out;

import com.gustavo.challenge.domain.model.Agency;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgencyRepositoryPort {
    Agency save(Agency agency);

    Optional<Agency> findById(UUID id);

    List<Agency> findAll();

    List<Agency> findAllActive();

    boolean existsById(UUID id);

    boolean existsByName(String name);

    void deleteById(UUID id);
}