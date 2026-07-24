package com.resellhub.dto;

import com.resellhub.domain.Plattform;

import java.util.Map;

public record ArtikelUpdateResponse(ArtikelResponse artikel, Map<Plattform, String> platformFailures) {
}
