package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Song(
        String name,
        String info,
        boolean tape,
        Artist cover
) {}
