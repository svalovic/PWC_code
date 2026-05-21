package com.pwc.routing.controller;

import com.pwc.routing.model.RouteResponse;
import com.pwc.routing.model.RouteResult;
import com.pwc.routing.service.RoutingService;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/routing")
@Validated         // activates method-level Bean Validation (required for @Pattern on path vars)
@RequiredArgsConstructor
public class RoutingController {

    private final RoutingService routingService;

    /**
     * GET /routing/{origin}/{destination}
     *
     * <p>{@code @Pattern} rejects malformed codes (not 3 letters) before they reach
     * the service — GlobalExceptionHandler maps the resulting ConstraintViolationException
     * to HTTP 400.
     *
     */
    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<RouteResponse> getRoute(
            @PathVariable @Pattern(regexp = "[A-Za-z]{3}", message = "Country code must be exactly 3 letters") String origin,
            @PathVariable @Pattern(regexp = "[A-Za-z]{3}", message = "Country code must be exactly 3 letters") String destination) {

        return switch (routingService.findRoute(origin.toUpperCase(), destination.toUpperCase())) {
            case RouteResult.Found(var route) -> ResponseEntity.ok(new RouteResponse(route));
            case RouteResult.NotFound _       -> ResponseEntity.badRequest().build();
        };
    }
}
