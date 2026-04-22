package com.sl2pl.service;

import com.sl2pl.client.SetlistFmClient;
import com.sl2pl.model.*;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SetlistFmService {

    private final SetlistFmClient setlistFmClient;

    public SetlistFmService(SetlistFmClient setlistFmClient) {
        this.setlistFmClient = setlistFmClient;
    }

    public List<SetlistResponse> searchSetlists(
            String artistName,
            String artistMbid,
            String cityName,
            String countryCode,
            String year,
            String date,
            String venueName,
            String tourName,
            int page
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
        params.put("p", String.valueOf(page));

        Setlists setlists = setlistFmClient.searchSetlists(params);

        if (setlists == null || setlists.setlist() == null) {
            return Collections.emptyList();
        }

        return setlists.setlist().stream()
                .map(this::toResponse)
                .toList();
    }

    private SetlistResponse toResponse(Setlist setlist) {
        String artist  = Optional.ofNullable(setlist.artist()).map(Artist::name).orElse(null);
        String venue   = Optional.ofNullable(setlist.venue()).map(Venue::name).orElse(null);
        String city    = Optional.ofNullable(setlist.venue()).map(Venue::city).map(City::name).orElse(null);
        String country = Optional.ofNullable(setlist.venue()).map(Venue::city).map(City::country).map(Country::name).orElse(null);

        List<String> songs = Optional.ofNullable(setlist.sets())
                .map(Sets::set)
                .orElse(Collections.emptyList())
                .stream()
                .flatMap(set -> Optional.ofNullable(set.song()).orElse(Collections.emptyList()).stream())
                .map(Song::name)
                .toList();

        return new SetlistResponse(setlist.eventDate(), artist, venue, city, country, songs);
    }
}
