package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningInfoDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.ScreeningService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/screening")
public class ScreeningController {
    private final ScreeningService screeningService;

    public ScreeningController(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @GetMapping("/all")
    public List<ScreeningInfoDto> getAllScreenings() {
        return screeningService.getAllScreenings();
    }
    @PostMapping("/add-screening")
    public void addScreening(@RequestBody ScreeningDto screeningDto) {
        screeningService.addScreening(screeningDto);
    }

    @GetMapping("/taken-times")
    public List<LocalDateTime> takenScreeningTimes(
            @RequestParam LocalDate date,
            @RequestParam Integer theater_id
            )
    {
        return screeningService.takenScreeningTimes(date, theater_id);
    }
}

