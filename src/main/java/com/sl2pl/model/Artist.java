package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Artist(
        String mbid,
        String name,
        String sortName,
        String disambiguation,
        String url
) {}
