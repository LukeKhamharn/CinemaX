package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.OccupancyRowDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RevenueRowDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/revenue/movie") public List<RevenueRowDto> revenueByMovie() { return analyticsService.revenueByMovie(); }
    @GetMapping("/revenue/theater") public List<RevenueRowDto> revenueByTheater() { return analyticsService.revenueByTheater(); }
    @GetMapping("/revenue/date") public List<RevenueRowDto> revenueByDate() { return analyticsService.revenueByDate(); }
    @GetMapping("/occupancy") public List<OccupancyRowDto> occupancy() { return analyticsService.occupancyPerScreening(); }
    @GetMapping("/screening/{id}") public OccupancyRowDto screeningAnalytics(@PathVariable int id) { return analyticsService.screeningAnalytics(id); }
}
