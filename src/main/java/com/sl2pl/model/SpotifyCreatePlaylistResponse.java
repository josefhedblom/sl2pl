package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SpotifyCreatePlaylistResponse(
        String id,
        @JsonProperty("external_urls") Map<String, String> externalUrls
) {
    public String spotifyUrl() {
        return externalUrls != null ? externalUrls.get("spotify") : null;
    }
}
