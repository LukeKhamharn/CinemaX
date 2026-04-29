package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieSearchResultDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningTheaterTicketsDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningTitleDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.ScreeningService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/screening")
public class ScreeningController {
    private final ScreeningService screeningService;

    public ScreeningController(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @GetMapping("/all")
    public List<ScreeningTitleDto> getAllScreenings() {
        return screeningService.getAllScreenings();
    }

    @PostMapping("/add-screening")
    public ResponseEntity<String> addScreening(@RequestBody ScreeningDto screeningDto) {
        try {
            screeningService.addScreening(screeningDto);
            return ResponseEntity.ok("Screening added successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/taken-times")
    public List<LocalDateTime> takenScreeningTimes(
            @RequestParam LocalDate date,
            @RequestParam Integer theater_id
            )
    {
        return screeningService.takenScreeningTimes(date, theater_id);
    }

    @GetMapping("/search")
    public List<MovieSearchResultDto> searchScreenings(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeAfter
    ){
        return screeningService.searchScreenings(title, date, timeAfter);
    }

    @GetMapping("/by-movie/{movieId}")
    public List<ScreeningTheaterTicketsDto> getScreeningsByMovieId(@PathVariable int movieId) {
        return screeningService.getScreeningsByMovieId(movieId);
    }

    @GetMapping("/movie/{movieId}/details")
    public ResponseEntity<MovieSearchResultDto> getMovieDetailsById(@PathVariable int movieId) {
        try {
            return ResponseEntity.ok(screeningService.getMovieDetailsById(movieId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

