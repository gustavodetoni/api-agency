package com.gustavo.challenge.application.port.out;

import com.gustavo.challenge.domain.model.Agency;

import java.util.List;

public interface AgencyRepositoryPort {
    Agency save(Agency agency);

    List<Agency> findAll();

   boolean existsByName(String name);
}