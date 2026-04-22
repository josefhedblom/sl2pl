package com.sl2pl.model;

import java.util.List;

public record SetlistResponse(
        String eventDate,
        String artistName,
        String venueName,
        String cityName,
        String country,
        List<String> songs
) {}
