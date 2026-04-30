package com.sl2pl.controller;

import com.sl2pl.model.PlaylistResult;
import com.sl2pl.service.SpotifyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/playlist")
public class PlaylistController {

    private final SpotifyService spotifyService;

    public PlaylistController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @PostMapping
    public ResponseEntity<PlaylistResult> createPlaylist(
            @RequestParam(required = false) String artistName,
            @RequestParam(required = false) String artistMbid,
            @RequestParam(required = false) String cityName,
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String venueName,
            @RequestParam(required = false) String tourName,
            @RequestParam(required = false) String page
    ) {
        Map<String, String> params = new HashMap<>();
        if (artistName  != null) params.put("artistName",  artistName);
        if (artistMbid  != null) params.put("artistMbid",  artistMbid);
        if (cityName    != null) params.put("cityName",    cityName);
        if (countryCode != null) params.put("countryCode", countryCode);
        if (year        != null) params.put("year",        year);
        if (date        != null) params.put("date",        date);
        if (venueName   != null) params.put("venueName",   venueName);
        if (tourName    != null) params.put("tourName",    tourName);
        if (page        != null) params.put("page",        page);

        PlaylistResult result = spotifyService.createPlaylistFromSetlist(params);
        return ResponseEntity.ok(result);
    }
}
