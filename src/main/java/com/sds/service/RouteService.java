package com.sds.service;

import com.sds.model.Route;
import com.sds.util.DatabaseConnection;
import com.sds.util.LoggerUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class RouteService {

    private final Set<String> cities = new HashSet<>();
    private final Map<String, List<Route>> adjacencyList = new HashMap<>();

    public RouteService() {
        loadGraphFromDatabase();
    }

    /**
     * Initializes the route graph from an explicit list of routes (useful for testing).
     */
    public RouteService(List<Route> routes) {
        if (routes != null) {
            for (Route route : routes) {
                addRoute(route);
            }
        }
    }

    private void loadGraphFromDatabase() {
        String routeSql = "SELECT * FROM Routes";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(routeSql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Route route = new Route(
                        rs.getInt("route_id"),
                        rs.getString("source_city"),
                        rs.getString("destination_city"),
                        rs.getInt("distance")
                );
                addRoute(route);
            }
        } catch (SQLException e) {
            LoggerUtil.error("Failed to load routes from database.", e);
        }
    }

    private void addRoute(Route route) {
        if (route == null || route.getSourceCity() == null || route.getDestinationCity() == null || route.getDistance() < 0) {
            return;
        }
        String source = route.getSourceCity();
        String dest = route.getDestinationCity();

        cities.add(source);
        cities.add(dest);

        adjacencyList.putIfAbsent(source, new ArrayList<>());
        adjacencyList.putIfAbsent(dest, new ArrayList<>());
        adjacencyList.get(source).add(route);
    }

    public boolean cityExists(String name) {
        return name != null && cities.contains(name);
    }

    public List<String> findPathBFS(String start, String target) {
        if (!cityExists(start) || !cityExists(target)) {
            return null;
        }

        Queue<String> queue = new LinkedList<>();
        Map<String, String> parentMap = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(target)) {
                return constructPath(parentMap, start, target);
            }

            for (Route edge : adjacencyList.getOrDefault(current, Collections.emptyList())) {
                String neighbor = edge.getDestinationCity();
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return null;
    }

    public RouteResult findShortestPathDijkstra(String start, String target) {
        if (!cityExists(start) || !cityExists(target)) {
            return null;
        }

        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> parentMap = new HashMap<>();
        PriorityQueue<CityDistanceNode> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        for (String city : cities) {
            distances.put(city, Integer.MAX_VALUE);
        }

        distances.put(start, 0);
        pq.add(new CityDistanceNode(start, 0));

        while (!pq.isEmpty()) {
            CityDistanceNode current = pq.poll();
            String u = current.city;

            if (u.equals(target)) {
                break;
            }
            if (current.distance > distances.get(u)) {
                continue;
            }

            int baseDist = distances.get(u);
            for (Route edge : adjacencyList.getOrDefault(u, Collections.emptyList())) {
                String v = edge.getDestinationCity();
                int weight = edge.getDistance();
                if (weight < 0 || baseDist == Integer.MAX_VALUE) {
                    continue;
                }

                long candidate = (long) baseDist + weight;
                if (candidate < distances.get(v)) {
                    int newDist = (int) Math.min(candidate, Integer.MAX_VALUE);
                    distances.put(v, newDist);
                    parentMap.put(v, u);
                    pq.add(new CityDistanceNode(v, newDist));
                }
            }
        }

        if (distances.get(target) == Integer.MAX_VALUE) {
            return null;
        }

        List<String> path = constructPath(parentMap, start, target);
        return new RouteResult(path, distances.get(target));
    }

    private List<String> constructPath(Map<String, String> parentMap, String start, String target) {
        LinkedList<String> path = new LinkedList<>();
        String curr = target;
        while (curr != null) {
            path.addFirst(curr);
            if (curr.equals(start)) {
                break;
            }
            curr = parentMap.get(curr);
        }
        return path;
    }

    private static class CityDistanceNode {
        String city;
        int distance;

        CityDistanceNode(String city, int distance) {
            this.city = city;
            this.distance = distance;
        }
    }

    public static class RouteResult {
        public List<String> path;
        public int totalDistance;

        public RouteResult(List<String> path, int totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
    }
}
