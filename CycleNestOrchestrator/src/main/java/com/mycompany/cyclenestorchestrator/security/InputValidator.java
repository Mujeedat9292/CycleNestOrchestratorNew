/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.security;

/**
 *
 * @author adeye
 */
public final class InputValidator {

    // Prevent weird IDs / injection attempts: i00001 format only
    private static final String ITEM_ID_REGEX = "^i\\d{5}$";

    private InputValidator() {}

    public static void validateItemId(String itemId) {
        if (itemId == null || !itemId.matches(ITEM_ID_REGEX)) {
            throw new IllegalArgumentException("Invalid itemId format. Expected i00001 style.");
        }
    }

    public static void validateLatLon(Double lat, Double lon) {
        if (lat == null || lon == null) {
            throw new IllegalArgumentException("Missing query params: userLat and userLon are required.");
        }
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Invalid latitude/longitude range.");
        }
    }

    public static void validateMaxPrice(Double maxPrice) {
        if (maxPrice == null) return;
        if (maxPrice < 0) throw new IllegalArgumentException("maxPrice must be >= 0.");
        if (maxPrice > 10000) throw new IllegalArgumentException("maxPrice is too large.");
    }

    public static void validateShortText(String value, String fieldName, int maxLen) {
        if (value == null) return;
        String trimmed = value.trim();
        if (trimmed.length() > maxLen) {
            throw new IllegalArgumentException(fieldName + " is too long (max " + maxLen + " chars).");
        }
    }
}
