package com.sl2pl.service;

import org.springframework.stereotype.Component;

@Component
public class SpotifyTokenStore {

    private String accessToken;
    private String refreshToken;
    private long expiresAt;

    public void store(String accessToken, String refreshToken, int expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = System.currentTimeMillis() + (expiresIn - 30) * 1000L;
    }

    public boolean isAuthorized() {
        return accessToken != null;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void updateAccessToken(String accessToken, int expiresIn) {
        this.accessToken = accessToken;
        this.expiresAt = System.currentTimeMillis() + (expiresIn - 30) * 1000L;
    }
}
