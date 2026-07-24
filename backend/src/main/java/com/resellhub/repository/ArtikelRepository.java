package com.resellhub.repository;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.Plattform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ArtikelRepository extends JpaRepository<Artikel, UUID> {

	@Query("""
			select a from Artikel a
			where (:status is null or a.status = :status)
			and (:plattform is null or exists (
				select 1 from PlattformListing pl
				where pl.artikelId = a.id and pl.plattform = :plattform
			))
			order by a.createdAt desc
			""")
	List<Artikel> findByFilters(@Param("status") ArtikelStatus status, @Param("plattform") Plattform plattform);
}
