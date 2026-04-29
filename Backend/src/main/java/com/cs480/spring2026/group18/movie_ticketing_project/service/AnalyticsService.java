package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.OccupancyRowDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RevenueRowDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.AnalyticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {
    private final AnalyticsRepository analyticsRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    public List<RevenueRowDto> revenueByMovie() { return analyticsRepository.revenueByMovie(); }
    public List<RevenueRowDto> revenueByTheater() { return analyticsRepository.revenueByTheater(); }
    public List<RevenueRowDto> revenueByDate() { return analyticsRepository.revenueByDate(); }
    public List<OccupancyRowDto> occupancyPerScreening() { return analyticsRepository.occupancyPerScreening(); }
    public OccupancyRowDto screeningAnalytics(int screeningId) { return analyticsRepository.screeningAnalytics(screeningId); }
}
