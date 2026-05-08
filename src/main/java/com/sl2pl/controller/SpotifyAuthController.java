package com.sl2pl.controller;

import com.sl2pl.client.SpotifyAuthClient;
import com.sl2pl.model.SpotifyTokenResponse;
import com.sl2pl.service.SpotifyTokenStore;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/spotify")
public class SpotifyAuthController {

    private final SpotifyAuthClient authClient;
    private final SpotifyTokenStore tokenStore;

    public SpotifyAuthController(SpotifyAuthClient authClient, SpotifyTokenStore tokenStore) {
        this.authClient = authClient;
        this.tokenStore = tokenStore;
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login() {
        String authUrl = authClient.buildAuthorizationUrl();
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, authUrl)
                .build();
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam String code) {
        SpotifyTokenResponse tokens = authClient.exchangeCode(code);
        tokenStore.store(tokens.accessToken(), tokens.refreshToken(), tokens.expiresIn());
        return ResponseEntity.ok("Spotify authorized! You can now create playlists via POST /playlist");
    }

    @GetMapping("/status")
    public ResponseEntity<String> status() {
        if (!tokenStore.isAuthorized()) {
            return ResponseEntity.ok("NOT authorized - visit /spotify/login first");
        }
        if (tokenStore.isExpired()) {
            return ResponseEntity.ok("Token EXPIRED - visit /spotify/login to re-authorize");
        }
        return ResponseEntity.ok("Authorized and token is valid");
    }

}
