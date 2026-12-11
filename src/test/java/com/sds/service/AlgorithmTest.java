package com.sds.service;

import com.sds.model.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AlgorithmTest {

    private RouteService routeService;

    @BeforeEach
    public void setup() {
        List<Route> routes = Arrays.asList(
                new Route(1, "Hyderabad", "Bangalore", 570),
                new Route(2, "Bangalore", "Hyderabad", 570),
                new Route(3, "Hyderabad", "Chennai", 630),
                new Route(4, "Chennai", "Hyderabad", 630),
                new Route(5, "Bangalore", "Chennai", 350),
                new Route(6, "Chennai", "Bangalore", 350),
                new Route(7, "Bangalore", "Mumbai", 980),
                new Route(8, "Mumbai", "Bangalore", 980),
                new Route(9, "Chennai", "Pune", 1100),
                new Route(10, "Pune", "Mumbai", 150),
                new Route(11, "Hyderabad", "Mumbai", 2000),
                new Route(12, "Delhi", "Jaipur", 280)
        );
        routeService = new RouteService(routes);
    }

    @Test
    public void testDijkstraChoosesShortestMultiHopPath() {
        RouteService.RouteResult result = routeService.findShortestPathDijkstra("Hyderabad", "Mumbai");
        assertNotNull(result);
        // Hyderabad -> Bangalore (570) -> Mumbai (980) = 1550, shorter than direct 2000
        assertEquals(1550, result.totalDistance);
        assertEquals(Arrays.asList("Hyderabad", "Bangalore", "Mumbai"), result.path);
    }

    @Test
    public void testDijkstraReturnsNullWhenUnreachableOrUnknown() {
        assertNull(routeService.findShortestPathDijkstra("Hyderabad", "Delhi"));
        assertNull(routeService.findShortestPathDijkstra("Hyderabad", "UnknownCity"));
        assertNull(routeService.findShortestPathDijkstra(null, "Mumbai"));
    }

    @Test
    public void testBFSPathFinding() {
        List<String> path = routeService.findPathBFS("Hyderabad", "Mumbai");
        assertNotNull(path);
        assertFalse(path.isEmpty());
        assertEquals("Hyderabad", path.get(0));
        assertEquals("Mumbai", path.get(path.size() - 1));
    }

    @Test
    public void testBFSReturnsNullWhenUnreachable() {
        assertNull(routeService.findPathBFS("Hyderabad", "Jaipur"));
        assertFalse(routeService.cityExists(null));
    }
}
