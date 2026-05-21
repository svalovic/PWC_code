package com.pwc.routing.model;

import java.util.List;

/**
 * Sealed result type for land-route lookup.
 *
 * <p>Using a sealed interface instead of throwing an exception for the "no route" case
 * follows the principle that exceptions are for exceptional/unexpected conditions,
 * not for expected business outcomes. The caller is forced by the type system to
 * handle both branches (the compiler exhaustiveness check on switch).
 *
 * <p>Java 17 sealed + Java 21 record patterns let the controller deconstruct the
 * result with zero boilerplate.
 */
public sealed interface RouteResult {

    /** A route was found; {@code route} holds the ordered list of cca3 codes. */
    record Found(List<String> route) implements RouteResult {}

    /** No land route exists between the two countries, or a country code is unknown. */
    record NotFound(String origin, String destination) implements RouteResult {}
}
