package com.sl2pl.controller;

import com.sl2pl.model.SetlistResponse;
import com.sl2pl.service.SetlistFmService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/setlists")
public class SetlistController {

    private final SetlistFmService setlistFmService;

    public SetlistController(SetlistFmService setlistFmService) {
        this.setlistFmService = setlistFmService;
    }

    @GetMapping
    public ResponseEntity<List<SetlistResponse>> searchSetlists(
            @RequestParam(required = false) String artistName,
            @RequestParam(required = false) String artistMbid,
            @RequestParam(required = false) String cityName,
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) String year,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String venueName,
            @RequestParam(required = false) String tourName,
            @RequestParam(defaultValue = "1") int page
    ) {
        List<SetlistResponse> result = setlistFmService.searchSetlists(
                artistName, artistMbid, cityName, countryCode,
                year, date, venueName, tourName, page
        );
        return ResponseEntity.ok(result);
    }
}
