package com.sl2pl.model;

import java.util.List;

public record PlaylistResult(
        String playlistName,
        String playlistUrl,
        int tracksAdded,
        List<String> skippedSongs
) {}
