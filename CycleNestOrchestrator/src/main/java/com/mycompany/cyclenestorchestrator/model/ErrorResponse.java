package com.mycompany.cyclenestorchestrator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO for all error responses returned by the API.
 *
 * Previously many endpoints used Map.of("error", msg) which bypasses
 * Jackson's POJO pipeline. Using a dedicated ErrorResponse ensures all
 * error JSON is serialized consistently via Jackson throughout the service.
 *
 * @author adeye
 */
public class ErrorResponse {

    @JsonProperty("error")
    private String error;

    public ErrorResponse() {}

    public ErrorResponse(String error) {
        this.error = error;
    }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
