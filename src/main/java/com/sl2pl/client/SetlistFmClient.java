package com.sl2pl.client;

import com.sl2pl.model.Setlists;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@Component
public class SetlistFmClient {

    private static final String BASE_URL = "https://api.setlist.fm/rest";

    private final RestClient restClient;
    private final String apiKey;

    public SetlistFmClient(RestClient restClient,
                           @Value("${setlistfm.api-key}") String apiKey) {
        this.restClient = restClient;
        this.apiKey = apiKey;
    }

    public Setlists searchSetlists(Map<String, String> params) {
        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(BASE_URL + "/1.0/search/setlists");

        params.forEach(uriBuilder::queryParam);
        URI uri = uriBuilder.build().toUri();

        return restClient.get()
                .uri(uri)
                .header("x-api-key", apiKey)
                .header("Accept", "application/json")
                .retrieve()
                .body(Setlists.class);
    }
}
