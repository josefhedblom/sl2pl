package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Venue(
        String id,
        String name,
        City city,
        String url
) {}
