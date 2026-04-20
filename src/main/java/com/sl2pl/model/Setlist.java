package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Setlist(
        String id,
        String versionId,
        String eventDate,
        String lastUpdated,
        String info,
        String url,
        Artist artist,
        Venue venue,
        Tour tour,
        Sets sets
) {}
