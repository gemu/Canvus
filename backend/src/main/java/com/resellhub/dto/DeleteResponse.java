package com.resellhub.dto;

import com.resellhub.domain.Plattform;

import java.util.Map;

public record DeleteResponse(Map<Plattform, String> platformFailures) {
}
