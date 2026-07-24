package com.resellhub.repository;

import com.resellhub.domain.DelistLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DelistLogEntryRepository extends JpaRepository<DelistLogEntry, UUID> {

	List<DelistLogEntry> findByArtikelId(UUID artikelId);
}
