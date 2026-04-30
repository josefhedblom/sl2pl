package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SpotifySearchResponse(Tracks tracks) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Tracks(List<TrackItem> items) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TrackItem(String uri, String name,
                            @JsonProperty("artists") List<Artist> artists) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Artist(String name) {}
}
