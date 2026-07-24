package com.resellhub.repository;

import com.resellhub.domain.ArtikelBild;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ArtikelBildRepository extends JpaRepository<ArtikelBild, UUID> {

	List<ArtikelBild> findByArtikelId(UUID artikelId);
}
