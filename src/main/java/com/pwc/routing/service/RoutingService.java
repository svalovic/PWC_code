package com.pwc.routing.service;

import com.pwc.routing.model.RouteResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Finds the shortest land route between two countries using BFS.
 *
 * <p>Returns a {@link RouteResult} sealed type — the caller is required by the
 * compiler's exhaustiveness check to handle both outcomes explicitly.
 *
 * <p>Time:  O(V + E) — V countries, E border connections.
 * Space: O(V) for the visited set + path queue.
 */
@Service
@RequiredArgsConstructor
public class RoutingService {

    private final CountryDataService countryDataService;

    public RouteResult findRoute(String origin, String destination) {
        if (!countryDataService.countryExists(origin) || !countryDataService.countryExists(destination)) {
            return new RouteResult.NotFound(origin, destination);
        }

        if (origin.equals(destination)) {
            return new RouteResult.Found(List.of(origin));
        }

        // BFS — each queue entry is the full path from origin to the current node.
        // ArrayDeque implements SequencedCollection (Java 21), giving us getLast().
        var queue   = new ArrayDeque<List<String>>();
        var visited = new HashSet<String>();

        queue.add(new ArrayList<>(List.of(origin)));
        visited.add(origin);

        while (!queue.isEmpty()) {
            var currentPath    = queue.poll();
            var currentCountry = currentPath.getLast();

            for (var neighbor : countryDataService.getNeighbors(currentCountry)) {
                if (neighbor.equals(destination)) {
                    var result = new ArrayList<>(currentPath);
                    result.add(destination);
                    return new RouteResult.Found(List.copyOf(result));
                }
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    var newPath = new ArrayList<>(currentPath);
                    newPath.add(neighbor);
                    queue.add(newPath);
                }
            }
        }

        return new RouteResult.NotFound(origin, destination);
    }
}
