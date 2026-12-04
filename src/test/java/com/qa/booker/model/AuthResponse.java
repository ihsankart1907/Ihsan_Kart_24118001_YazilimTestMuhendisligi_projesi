package com.qa.booker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * POST /auth cevabini (basarili token veya hata sebebi) temsil eden POJO sinifi.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    private String token;
    private String reason;

    public AuthResponse() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
