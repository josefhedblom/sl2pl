package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Set(
        String name,
        Integer encore,
        List<Song> song
) {}
