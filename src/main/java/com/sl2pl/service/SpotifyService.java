package com.sl2pl.service;

import com.sl2pl.client.SpotifyApiClient;
import com.sl2pl.client.SpotifyAuthClient;
import com.sl2pl.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class SpotifyService {

    private static final Logger log = LoggerFactory.getLogger(SpotifyService.class);

    private final SpotifyApiClient apiClient;
    private final SpotifyAuthClient authClient;
    private final SpotifyTokenStore tokenStore;
    private final SetlistFmService setlistFmService;

    public SpotifyService(SpotifyApiClient apiClient, SpotifyAuthClient authClient,
                          SpotifyTokenStore tokenStore, SetlistFmService setlistFmService) {
        this.apiClient = apiClient;
        this.authClient = authClient;
        this.tokenStore = tokenStore;
        this.setlistFmService = setlistFmService;
    }

    public PlaylistResult createPlaylistFromSetlist(Map<String, String> params) {
        ensureFreshToken();

        List<SetlistResponse> setlists = setlistFmService.searchSetlists(
                params.get("artistName"),
                params.get("artistMbid"),
                params.get("cityName"),
                params.get("countryCode"),
                params.get("year"),
                params.get("date"),
                params.get("venueName"),
                params.get("tourName"),
                params.containsKey("page") ? Integer.parseInt(params.get("page")) : 1
        );
        if (setlists.isEmpty()) {
            throw new IllegalStateException("No setlists found for the given search parameters");
        }

        SetlistResponse setlist = setlists.getFirst();
        String playlistName = setlist.artistName() + " - " + setlist.eventDate();
        String accessToken = tokenStore.getAccessToken();

        List<String> trackUris = new ArrayList<>();
        List<String> skippedSongs = new ArrayList<>();

        for (String song : setlist.songs()) {
            SpotifySearchResponse result = apiClient.searchTrack(song, setlist.artistName(), accessToken);
            if (result == null || result.tracks() == null || result.tracks().items().isEmpty()) {
                log.warn("Song not found on Spotify, skipping: '{}' by {}", song, setlist.artistName());
                skippedSongs.add(song);
            } else {
                trackUris.add(result.tracks().items().getFirst().uri());
            }
        }

        SpotifyCreatePlaylistResponse created = apiClient.createPlaylist(playlistName, accessToken);

        if (!trackUris.isEmpty()) {
            apiClient.addTracksToPlaylist(created.id(), trackUris, accessToken);
        }

        return new PlaylistResult(playlistName, created.spotifyUrl(), trackUris.size(), skippedSongs);
    }

    public PlaylistResult createTourPlaylist(Map<String, String> params) {
        ensureFreshToken();

        List<SetlistResponse> setlists = setlistFmService.getAllSetlists(
                params.get("artistName"),
                params.get("year")
        );

        if (setlists.isEmpty()) {
            throw new IllegalStateException("No setlists found for the given search parameters");
        }

        String artistName = setlists.getFirst().artistName();
        String year = params.get("year");
        String playlistName = artistName + (year != null ? " - " + year + " Tour" : " - Full Tour");
        String accessToken = tokenStore.getAccessToken();

        LinkedHashSet<String> uniqueSongs = new LinkedHashSet<>();
        for (SetlistResponse setlist : setlists) {
            uniqueSongs.addAll(setlist.songs().stream()
                    .filter(s -> s != null && !s.isBlank())
                    .toList());
        }

        List<String> trackUris = new ArrayList<>();
        List<String> skippedSongs = new ArrayList<>();

        for (String song : uniqueSongs) {
            SpotifySearchResponse result = apiClient.searchTrack(song, artistName, accessToken);
            if (result == null || result.tracks() == null || result.tracks().items().isEmpty()) {
                log.warn("Song not found on Spotify, skipping: '{}' by {}", song, artistName);
                skippedSongs.add(song);
            } else {
                trackUris.add(result.tracks().items().getFirst().uri());
            }
        }

        SpotifyCreatePlaylistResponse created = apiClient.createPlaylist(playlistName, accessToken);

        if (!trackUris.isEmpty()) {
            for (int i = 0; i < trackUris.size(); i += 100) {
                List<String> batch = trackUris.subList(i, Math.min(i + 100, trackUris.size()));
                apiClient.addTracksToPlaylist(created.id(), batch, accessToken);
            }
        }

        return new PlaylistResult(playlistName, created.spotifyUrl(), trackUris.size(), skippedSongs);
    }

    private void ensureFreshToken() {
        if (!tokenStore.isAuthorized()) {
            throw new IllegalStateException("Not authorized with Spotify. Visit GET /spotify/login first.");
        }
        if (tokenStore.isExpired()) {
            SpotifyTokenResponse refreshed = authClient.refreshToken(tokenStore.getRefreshToken());
            tokenStore.updateAccessToken(refreshed.accessToken(), refreshed.expiresIn());
        }
    }
}
