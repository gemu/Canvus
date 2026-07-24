package com.resellhub.repository;

import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlattformCredentialRepository extends JpaRepository<PlattformCredential, UUID> {

	Optional<PlattformCredential> findByPlattform(Plattform plattform);
}
