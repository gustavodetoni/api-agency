package com.gustavo.challenge.infrastructure.adapter.repository;

import com.gustavo.challenge.application.port.out.AgencyRepositoryPort;
import com.gustavo.challenge.domain.model.Agency;
import com.gustavo.challenge.domain.repository.AgencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AgencyJpaRepositoryAdapter implements AgencyRepositoryPort {

    private final AgencyRepository agencyRepository;

    @Override
    public Agency save(Agency agency) {
        return agencyRepository.save(agency);
    }

    @Override
    public List<Agency> findAll() {
        return agencyRepository.findAll();
    }

    @Override
    public boolean existsByName(String name) {
        return agencyRepository.existsByName(name);
    }
}