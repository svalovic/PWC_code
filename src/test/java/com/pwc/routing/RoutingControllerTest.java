package com.pwc.routing;

import com.pwc.routing.controller.GlobalExceptionHandler;
import com.pwc.routing.controller.RoutingController;
import com.pwc.routing.model.RouteResult;
import com.pwc.routing.service.RoutingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller slice test — no Spring context, no HTTP server.
 *
 * NOTE: Spring Boot 4.0 removed @WebMvcTest (and all other test-slice annotations
 * except @JsonTest). The replacement is MockMvcBuilders.standaloneSetup(), which
 * builds a minimal MVC environment around just the controllers under test. This
 * is actually faster and more isolated than @WebMvcTest was.
 *
 * Limitation: @Validated + @Pattern on path variables requires the Spring AOP
 * proxy (MethodValidationInterceptor), which is not wired by standaloneSetup.
 * Those cases are validated by input contracts / integration tests if needed.
 */
@ExtendWith(MockitoExtension.class)
class RoutingControllerTest {

    @Mock
    RoutingService routingService;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RoutingController(routingService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturn200WithRouteWhenPathExists() throws Exception {
        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(new RouteResult.Found(List.of("CZE", "AUT", "ITA")));

        mockMvc.perform(get("/routing/CZE/ITA"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void shouldReturn400WhenNoLandRouteExists() throws Exception {
        when(routingService.findRoute("CZE", "AUS"))
                .thenReturn(new RouteResult.NotFound("CZE", "AUS"));

        mockMvc.perform(get("/routing/CZE/AUS"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200ForSameOriginAndDestination() throws Exception {
        when(routingService.findRoute("CZE", "CZE"))
                .thenReturn(new RouteResult.Found(List.of("CZE")));

        mockMvc.perform(get("/routing/CZE/CZE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route").isArray())
                .andExpect(jsonPath("$.route[0]").value("CZE"));
    }

    @Test
    void shouldNormalizeInputToUppercaseBeforeCallingService() throws Exception {
        // The controller calls toUpperCase() — lowercase input must still reach
        // the service as uppercase and return the correct result
        when(routingService.findRoute("CZE", "ITA"))
                .thenReturn(new RouteResult.Found(List.of("CZE", "AUT", "ITA")));

        mockMvc.perform(get("/routing/cze/ita"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"));
    }
}
