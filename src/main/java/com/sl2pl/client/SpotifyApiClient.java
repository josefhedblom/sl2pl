package com.sl2pl.client;

import com.sl2pl.model.SpotifyCreatePlaylistResponse;
import com.sl2pl.model.SpotifySearchResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@Component
public class SpotifyApiClient {

    private static final String BASE_URL = "https://api.spotify.com/v1";

    private final RestClient restClient;

    public SpotifyApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public SpotifySearchResponse searchTrack(String songName, String artistName, String accessToken) {
        String query = "track:" + songName + " artist:" + artistName;
        String uri = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/search")
                .queryParam("q", query)
                .queryParam("type", "track")
                .queryParam("limit", 1)
                .build()
                .toUriString();

        return restClient.get()
                .uri(uri)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(SpotifySearchResponse.class);
    }

    public SpotifyCreatePlaylistResponse createPlaylist(String name, String accessToken) {
        return restClient.post()
                .uri(BASE_URL + "/me/playlists")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("name", name, "public", true))
                .retrieve()
                .body(SpotifyCreatePlaylistResponse.class);
    }

    public void addTracksToPlaylist(String playlistId, List<String> trackUris, String accessToken) {
        restClient.post()
                .uri(BASE_URL + "/playlists/" + playlistId + "/tracks")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("uris", trackUris))
                .retrieve()
                .toBodilessEntity();
    }
}
