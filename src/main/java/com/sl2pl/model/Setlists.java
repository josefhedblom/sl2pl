package com.sl2pl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Setlists(
        List<Setlist> setlist,
        int total,
        int page,
        int itemsPerPage
) {}
