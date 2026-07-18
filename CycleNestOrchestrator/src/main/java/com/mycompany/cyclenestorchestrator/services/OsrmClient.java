/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.services;

/**
 *
 * @author adeye
 */

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OsrmClient {

    public static class DistanceResult {
        private final double distanceMeters;
        private final double durationSeconds;

        public DistanceResult(double distanceMeters, double durationSeconds) {
            this.distanceMeters = distanceMeters;
            this.durationSeconds = durationSeconds;
        }

        public double getDistanceMeters() { return distanceMeters; }
        public double getDurationSeconds() { return durationSeconds; }
    }

    public static class OsrmException extends RuntimeException {
        private final int status;
        public OsrmException(int status, String message) {
            super(message);
            this.status = status;
        }
        public int getStatus() { return status; }
    }

    private static final String BASE_URL = "https://router.project-osrm.org";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public DistanceResult getDrivingRoute(double userLat, double userLon, double itemLat, double itemLon) {

        // OSRM expects lon,lat order
        String url = String.format(
                "%s/route/v1/driving/%f,%f;%f,%f?overview=false",
                BASE_URL,
                userLon, userLat,
                itemLon, itemLat
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new OsrmException(503, "OSRM unreachable (network error): " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OsrmException(503, "OSRM call interrupted.");
        }

        if (response.statusCode() >= 500) throw new OsrmException(503, "OSRM service unavailable (5xx).");
        if (response.statusCode() != 200) throw new OsrmException(502, "OSRM returned non-200: " + response.statusCode());

        try {
            JsonNode root = mapper.readTree(response.body());
            if (!"Ok".equalsIgnoreCase(root.path("code").asText(""))) {
                throw new OsrmException(502, "OSRM response code not Ok.");
            }

            JsonNode routes = root.path("routes");
            if (!routes.isArray() || routes.size() == 0) {
                throw new OsrmException(502, "OSRM response missing routes.");
            }

            JsonNode r0 = routes.get(0);
            JsonNode dist = r0.get("distance");
            JsonNode dur  = r0.get("duration");

            if (dist == null || dur == null || !dist.isNumber() || !dur.isNumber()) {
                throw new OsrmException(502, "OSRM response missing distance/duration.");
            }

            return new DistanceResult(dist.asDouble(), dur.asDouble());

        } catch (IOException e) {
            throw new OsrmException(502, "Invalid JSON from OSRM.");
        }
    }
}

