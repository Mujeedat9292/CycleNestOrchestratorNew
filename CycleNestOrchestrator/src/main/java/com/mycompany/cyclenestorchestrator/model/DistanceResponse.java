package com.mycompany.cyclenestorchestrator.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO for the distance calculation response returned by GET /items/{itemId}/distance.
 *
 * Previously this was built using Map.of() which bypasses Jackson's POJO
 * serialization pipeline. Using a proper model class here ensures Jackson
 * annotations control the output format consistently across the application.
 *
 * @author adeye
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DistanceResponse {

    @JsonProperty("itemId")
    private String itemId;

    @JsonProperty("userLat")
    private double userLat;

    @JsonProperty("userLon")
    private double userLon;

    @JsonProperty("itemLat")
    private double itemLat;

    @JsonProperty("itemLon")
    private double itemLon;

    @JsonProperty("distanceMeters")
    private double distanceMeters;

    @JsonProperty("durationSeconds")
    private double durationSeconds;

    @JsonProperty("note")
    private String note;

    public DistanceResponse() {}

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public double getUserLat() { return userLat; }
    public void setUserLat(double userLat) { this.userLat = userLat; }

    public double getUserLon() { return userLon; }
    public void setUserLon(double userLon) { this.userLon = userLon; }

    public double getItemLat() { return itemLat; }
    public void setItemLat(double itemLat) { this.itemLat = itemLat; }

    public double getItemLon() { return itemLon; }
    public void setItemLon(double itemLon) { this.itemLon = itemLon; }

    public double getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(double distanceMeters) { this.distanceMeters = distanceMeters; }

    public double getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(double durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
