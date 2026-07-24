package com.resellhub.dto;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.Plattform;

import java.util.Map;

public record ArtikelUpdateResult(Artikel artikel, Map<Plattform, String> platformFailures) {
}
