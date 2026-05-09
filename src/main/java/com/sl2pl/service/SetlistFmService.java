package com.sl2pl.service;

import com.sl2pl.client.SetlistFmClient;
import com.sl2pl.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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

    public List<SetlistResponse> getAllSetlists(String artistName, String year) {
        List<SetlistResponse> all = new ArrayList<>();
        int page = 1;
        while (true) {
            Map<String, String> params = new HashMap<>();
            if (artistName != null) params.put("artistName", artistName);
            if (year != null) params.put("year", year);
            params.put("p", String.valueOf(page));

            Setlists result = setlistFmClient.searchSetlists(params);
            if (result == null || result.setlist() == null || result.setlist().isEmpty()) break;

            result.setlist().stream().map(this::toResponse).forEach(all::add);

            int fetched = (page - 1) * result.itemsPerPage() + result.setlist().size();
            if (fetched >= result.total() || page >= 5) break;
            page++;
        }
        return all;
    }

    public String getSetlistStats(String artistName, String year) {
        List<SetlistResponse> setlists = getAllSetlists(artistName, year);
        if (setlists.isEmpty()) {
            return "No setlists found for " + artistName + (year != null ? " in " + year : "") + ".";
        }

        List<SetlistResponse> withSongs = setlists.stream()
                .filter(s -> !s.songs().isEmpty())
                .toList();

        if (withSongs.isEmpty()) {
            return "Found " + setlists.size() + " shows but none had song data.";
        }

        Map<String, Long> freq = withSongs.stream()
                .flatMap(s -> s.songs().stream())
                .filter(song -> song != null && !song.isBlank())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));

        List<Map.Entry<String, Long>> top10 = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .toList();

        Map<String, Long> openers = withSongs.stream()
                .filter(s -> !s.songs().isEmpty())
                .collect(Collectors.groupingBy(s -> s.songs().getFirst(), Collectors.counting()));

        Map<String, Long> closers = withSongs.stream()
                .filter(s -> !s.songs().isEmpty())
                .collect(Collectors.groupingBy(s -> s.songs().getLast(), Collectors.counting()));

        String topOpener = openers.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .orElse("N/A");

        String topCloser = closers.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + "x)")
                .orElse("N/A");

        double avgLength = withSongs.stream()
                .mapToInt(s -> s.songs().size())
                .average()
                .orElse(0);

        StringBuilder sb = new StringBuilder();
        sb.append("Stats for ").append(artistName);
        if (year != null) sb.append(" in ").append(year);
        sb.append(":\n");
        sb.append("- Shows analysed: ").append(withSongs.size()).append("\n");
        sb.append("- Average setlist length: ").append(String.format("%.1f", avgLength)).append(" songs\n");
        sb.append("- Most common opener: ").append(topOpener).append("\n");
        sb.append("- Most common closer: ").append(topCloser).append("\n");
        sb.append("- Top 10 most played songs:\n");
        for (int i = 0; i < top10.size(); i++) {
            sb.append("  ").append(i + 1).append(". ")
              .append(top10.get(i).getKey())
              .append(" (").append(top10.get(i).getValue()).append("x)\n");
        }
        return sb.toString();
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
