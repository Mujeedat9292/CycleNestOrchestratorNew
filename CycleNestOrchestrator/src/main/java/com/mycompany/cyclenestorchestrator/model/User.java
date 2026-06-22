package com.mycompany.cyclenestorchestrator.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * POJO representing a CycleNest user.
 * Explicit @JsonProperty annotations ensure consistent Jackson serialization.
 *
 * @author adeye
 */
public class User {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    public User() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
