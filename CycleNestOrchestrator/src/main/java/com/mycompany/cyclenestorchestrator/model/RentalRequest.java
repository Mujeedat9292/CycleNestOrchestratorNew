package com.mycompany.cyclenestorchestrator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO representing a rental request.
 * Moved from RequestDao inner class to a proper model POJO so that
 * Jackson can serialize/deserialize it consistently across the entire
 * application (REST layer, DAO layer, and test code).
 *
 * @author adeye
 */
public class RentalRequest {

    @JsonProperty("requestId")
    private String requestId;

    @JsonProperty("itemId")
    private String itemId;

    @JsonProperty("renterId")
    private String renterId;

    @JsonProperty("daysRequested")
    private int daysRequested;

    @JsonProperty("status")
    private String status;

    public RentalRequest() {}

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getRenterId() { return renterId; }
    public void setRenterId(String renterId) { this.renterId = renterId; }

    public int getDaysRequested() { return daysRequested; }
    public void setDaysRequested(int daysRequested) { this.daysRequested = daysRequested; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
