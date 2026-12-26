package com.pinsoul.pinsoul.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import com.pinsoul.pinsoul.Model.GeocodedPlace;

@Service
public class GeocodingService {
    private static final long MIN_REQUEST_INTERVAL_MILLIS = 1000;
    private static final ParameterizedTypeReference<List<NominatimResult>> RESPONSE_TYPE =
        new ParameterizedTypeReference<>() {};

    private final RestClient restClient = createRestClient();
    private final Map<String, Optional<GeocodedPlace>> cache =
        new LinkedHashMap<>(32, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Optional<GeocodedPlace>> eldest) {
                return size() > 256;
            }
        };
    private long lastRequestAt;

    private static RestClient createRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder()
            .baseUrl("https://nominatim.openstreetmap.org")
            .defaultHeader("User-Agent", "PinSoul/1.0")
            .defaultHeader("Accept-Language", "en")
            .requestFactory(requestFactory)
            .build();
    }

    public synchronized GeocodedPlace geocode(String place) {
        String cacheKey = place.trim().toLowerCase(Locale.ROOT);
        Optional<GeocodedPlace> cached = cache.get(cacheKey);
        if (cached != null) {
            return cached.orElse(null);
        }

        waitForRequestSlot();
        List<NominatimResult> results;
        try {
            results = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/search")
                    .queryParam("q", place.trim())
                    .queryParam("format", "jsonv2")
                    .queryParam("limit", 1)
                    .build())
                .retrieve()
                .body(RESPONSE_TYPE);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "The place lookup service is unavailable. Please try again.",
                exception
            );
        }

        GeocodedPlace result = parseFirstResult(results);
        cache.put(cacheKey, Optional.ofNullable(result));
        return result;
    }

    private void waitForRequestSlot() {
        long waitMillis = MIN_REQUEST_INTERVAL_MILLIS - (System.currentTimeMillis() - lastRequestAt);
        if (waitMillis <= 0) {
            lastRequestAt = System.currentTimeMillis();
            return;
        }

        try {
            Thread.sleep(waitMillis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "The place lookup was interrupted. Please try again.",
                exception
            );
        }
        lastRequestAt = System.currentTimeMillis();
    }

    private GeocodedPlace parseFirstResult(List<NominatimResult> results) {
        if (results == null || results.isEmpty()) {
            return null;
        }

        NominatimResult result = results.get(0);
        if (result == null || result.lat() == null || result.lon() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "The place lookup service returned invalid coordinates."
            );
        }
        try {
            double latitude = Double.parseDouble(result.lat());
            double longitude = Double.parseDouble(result.lon());
            if (
                !Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || latitude < -90
                || latitude > 90
                || longitude < -180
                || longitude > 180
            ) {
                throw new NumberFormatException("Coordinates are outside valid ranges.");
            }
            return new GeocodedPlace(latitude, longitude);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "The place lookup service returned invalid coordinates.",
                exception
            );
        }
    }

    private record NominatimResult(String lat, String lon) {}
}
