package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningInfoDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ScreeningRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScreeningService {
    private final ScreeningRepository screeningRepository;

    public ScreeningService(ScreeningRepository screeningRepository) {
        this.screeningRepository = screeningRepository;
    }

    public List<ScreeningInfoDto> getAllScreenings() {
        return screeningRepository.getAllScreenings();
    }

    public void addScreening(ScreeningDto screeningDto) {
        screeningRepository.addScreening(screeningDto);
    }

    public List<LocalDateTime> takenScreeningTimes(LocalDate date, int theater_id) {
        return  screeningRepository.takenScreeningTimes(date, theater_id);
    }

}
