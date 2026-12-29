package org.example.backend_praca_dyplomowa.Controller;

import tools.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.example.backend_praca_dyplomowa.DTO.Route.RouteRequestDTO;
import org.example.backend_praca_dyplomowa.Services.OpenRouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class OpenRouteServiceController {

    private final OpenRouteService orsService;

    @PostMapping("/calculate")
    public ResponseEntity<JsonNode> calculateRoute(
            @RequestBody RouteRequestDTO request
    ) {

        System.out.println("=== ROUTE CONTROLLER ===");
        System.out.println("Controller został wywołany!");


        JsonNode result = orsService.calculateRoute(
                request.getCoordinates()
        );

        return ResponseEntity.ok(result);
    }
}