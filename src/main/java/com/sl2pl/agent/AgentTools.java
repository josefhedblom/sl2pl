package com.sl2pl.agent;

import com.sl2pl.model.PlaylistResult;
import com.sl2pl.service.SetlistFmService;
import com.sl2pl.service.SpotifyService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class AgentTools {

    private final SpotifyService spotifyService;
    private final SetlistFmService setlistFmService;

    public AgentTools(SpotifyService spotifyService, SetlistFmService setlistFmService) {
        this.spotifyService = spotifyService;
        this.setlistFmService = setlistFmService;
    }

    @Tool(description = "Create a Spotify playlist from a concert setlist. "
            + "Searches setlist.fm for a matching show and creates a Spotify playlist with all the songs played. "
            + "At least one search parameter must be provided.")
    public PlaylistResult createPlaylistFromSetlist(
            @ToolParam(description = "Artist name, e.g. 'Radiohead'", required = false) String artistName,
            @ToolParam(description = "Year of the concert, e.g. '2012'", required = false) String year,
            @ToolParam(description = "Venue name, e.g. 'Glastonbury'", required = false) String venueName,
            @ToolParam(description = "City name, e.g. 'London'", required = false) String cityName,
            @ToolParam(description = "ISO country code, e.g. 'GB'", required = false) String countryCode,
            @ToolParam(description = "Exact date in format dd-MM-yyyy, e.g. '24-06-2017'", required = false) String date,
            @ToolParam(description = "Tour name, e.g. 'OK Computer Tour'", required = false) String tourName
    ) {
        Map<String, String> params = new HashMap<>();
        if (artistName  != null) params.put("artistName",  artistName);
        if (year        != null) params.put("year",        year);
        if (venueName   != null) params.put("venueName",   venueName);
        if (cityName    != null) params.put("cityName",    cityName);
        if (countryCode != null) params.put("countryCode", countryCode);
        if (date        != null) params.put("date",        date);
        if (tourName    != null) params.put("tourName",    tourName);

        return spotifyService.createPlaylistFromSetlist(params);
    }

    @Tool(description = "Get statistics about an artist's setlists: most played songs, common openers/closers, average setlist length. "
            + "Analyses multiple shows across a tour or year.")
    public String getSetlistStats(
            @ToolParam(description = "Artist name, e.g. 'Radiohead'") String artistName,
            @ToolParam(description = "Year to analyse, e.g. '2012'", required = false) String year
    ) {
        return setlistFmService.getSetlistStats(artistName, year);
    }

    @Tool(description = "Create a Spotify playlist from an entire tour or year of shows for an artist. "
            + "Fetches all setlists, deduplicates songs, and creates one playlist with every unique song played.")
    public PlaylistResult createTourPlaylist(
            @ToolParam(description = "Artist name, e.g. 'Radiohead'") String artistName,
            @ToolParam(description = "Year of the tour, e.g. '2012'", required = false) String year,
            @ToolParam(description = "Tour name to filter by, e.g. 'The King of Limbs Tour'", required = false) String tourName
    ) {
        Map<String, String> params = new HashMap<>();
        params.put("artistName", artistName);
        if (year != null) params.put("year", year);
        if (tourName != null) params.put("tourName", tourName);
        return spotifyService.createTourPlaylist(params);
    }
}
