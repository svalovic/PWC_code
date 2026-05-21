package com.pwc.routing.service;

import com.pwc.routing.model.Country;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Loads country data from a remote JSON file at startup and builds an
 * unmodifiable adjacency map: cca3 → list of neighbouring cca3 codes.
 *
 * <p>Data is fetched once and held in memory; lookup is O(1).
 *
 * <p>Uses the Spring-managed {@link ObjectMapper} bean (auto-configured by
 * Spring Boot) instead of {@code new ObjectMapper()} so any global Jackson
 * settings in {@code application.yaml} (date formats, modules, etc.) are
 * honoured automatically.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CountryDataService {

    private final ObjectMapper objectMapper;

    @Value("${countries.data.url}")
    private String countriesUrl;

    private Map<String, List<String>> borderMap;

    @PostConstruct
    public void loadCountries() throws IOException, InterruptedException {
        log.info("Loading country data from: {}", countriesUrl);

        try (var httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build()) {

            var request = HttpRequest.newBuilder(URI.create(countriesUrl))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();

            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

            try (var body = response.body()) {
                var countries = objectMapper.readValue(body, new TypeReference<List<Country>>() {});

                borderMap = countries.stream()
                        .collect(Collectors.toUnmodifiableMap(
                                Country::cca3,
                                c -> List.copyOf(Objects.requireNonNullElse(c.borders(), List.of()))
                        ));
            }
        }

        log.info("Loaded {} countries.", borderMap.size());
    }

    public boolean countryExists(String cca3) {
        return borderMap.containsKey(cca3);
    }

    public List<String> getNeighbors(String cca3) {
        return borderMap.getOrDefault(cca3, List.of());
    }
}
