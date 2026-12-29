package org.example.backend_praca_dyplomowa.Services;


import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class OpenRouteService {

    @Value("${ors.api.key}")
    private String orsApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public JsonNode calculateRoute(List<List<Double>> coordinates) {

        System.out.println("=== ORS SERVICE ===");
        System.out.println("Wysyłam zapytanie do OpenRouteService");



        if (coordinates == null || coordinates.size() < 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trasa musi zawierać przynajmniej dwa punkty."
            );
        }

        String url =
                "https://api.heigit.org/openrouteservice/v2/directions/cycling-regular/geojson";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", orsApiKey);

        Map<String, Object> body = Map.of(
                "coordinates", coordinates
        );

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    JsonNode.class
            );
            System.out.println("Odpowiedź otrzymana z OpenRouteService");
            System.out.println("Status ORS: " + response.getStatusCode());

            return response.getBody();

        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Błąd OpenRouteService: " + e.getResponseBodyAsString()
            );



        }

    }
}