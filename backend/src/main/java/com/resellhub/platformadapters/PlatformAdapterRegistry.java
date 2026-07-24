package com.resellhub.platformadapters;

import com.resellhub.domain.Plattform;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PlatformAdapterRegistry {

	private final Map<Plattform, PlatformAdapter> adaptersByPlattform;

	public PlatformAdapterRegistry(List<PlatformAdapter> adapters) {
		this.adaptersByPlattform = adapters.stream()
				.collect(Collectors.toMap(PlatformAdapter::getPlattform, Function.identity()));
	}

	public PlatformAdapter get(Plattform plattform) {
		PlatformAdapter adapter = adaptersByPlattform.get(plattform);
		if (adapter == null) {
			throw new PlatformAdapterException(plattform, "No adapter registered for " + plattform);
		}
		return adapter;
	}
}
