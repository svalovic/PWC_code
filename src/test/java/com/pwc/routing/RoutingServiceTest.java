package com.pwc.routing;

import com.pwc.routing.model.RouteResult;
import com.pwc.routing.service.CountryDataService;
import com.pwc.routing.service.RoutingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoutingServiceTest {

    @Mock
    private CountryDataService countryDataService;

    @InjectMocks
    private RoutingService routingService;

    /** Stubs a minimal graph: CZE — AUT — ITA */
    private void stubGraph() {
        lenient().when(countryDataService.countryExists("CZE")).thenReturn(true);
        lenient().when(countryDataService.countryExists("AUT")).thenReturn(true);
        lenient().when(countryDataService.countryExists("ITA")).thenReturn(true);
        lenient().when(countryDataService.countryExists("AUS")).thenReturn(true);
        lenient().when(countryDataService.getNeighbors("CZE")).thenReturn(List.of("AUT", "DEU", "POL", "SVK"));
        lenient().when(countryDataService.getNeighbors("AUT")).thenReturn(List.of("CZE", "DEU", "HUN", "ITA", "LIE", "SVK", "SVN", "CHE"));
        lenient().when(countryDataService.getNeighbors("ITA")).thenReturn(List.of("AUT", "FRA", "SMR", "SVN", "VAT", "CHE"));
        lenient().when(countryDataService.getNeighbors("AUS")).thenReturn(List.of());
        lenient().when(countryDataService.getNeighbors("DEU")).thenReturn(List.of("AUT", "CZE", "FRA"));
        lenient().when(countryDataService.getNeighbors("POL")).thenReturn(List.of("CZE", "DEU", "SVK"));
        lenient().when(countryDataService.getNeighbors("SVK")).thenReturn(List.of("AUT", "CZE", "HUN", "POL"));
    }

    @Test
    void shouldFindShortestRouteFromCzeToIta() {
        stubGraph();

        // Pattern matching switch — same style as the controller uses
        var result = routingService.findRoute("CZE", "ITA");
        assertThat(result).isInstanceOf(RouteResult.Found.class);

        if (result instanceof RouteResult.Found(var route)) {
            assertThat(route).containsExactly("CZE", "AUT", "ITA");
        }
    }

    @Test
    void shouldReturnFoundWithSingleCountryWhenOriginEqualsDestination() {
        when(countryDataService.countryExists("CZE")).thenReturn(true);

        var result = routingService.findRoute("CZE", "CZE");
        assertThat(result).isEqualTo(new RouteResult.Found(List.of("CZE")));
    }

    @Test
    void shouldReturnNotFoundForIslandNation() {
        stubGraph();
        var result = routingService.findRoute("CZE", "AUS");
        assertThat(result).isInstanceOf(RouteResult.NotFound.class);
    }

    @Test
    void shouldReturnNotFoundForUnknownCountryCode() {
        when(countryDataService.countryExists("XXX")).thenReturn(false);
        // Short-circuit: origin check fails, destination never evaluated
        var result = routingService.findRoute("XXX", "ITA");
        assertThat(result).isEqualTo(new RouteResult.NotFound("XXX", "ITA"));
    }
}
