package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record City(
        String id,
        String name,
        String stateCode,
        String state,
        Coords coords,
        Country country
) {}
