package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import java.time.LocalDate;
import java.util.List;

public class MovieSearchResultDto {
    private int movieId;
    private String title;
    private boolean majorStudio;
    private LocalDate releaseDate;
    private int lengthMinutes;
    private List<ScreeningOptionDto> screenings;

    public MovieSearchResultDto() {}

    public MovieSearchResultDto(int movieId, String title, boolean majorStudio,
                                 LocalDate releaseDate, int lengthMinutes, List<ScreeningOptionDto> screenings) {
        this.movieId = movieId;
        this.title = title;
        this.majorStudio = majorStudio;
        this.releaseDate = releaseDate;
        this.lengthMinutes = lengthMinutes;
        this.screenings = screenings;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public boolean isMajorStudio() { return majorStudio; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public int getLengthMinutes() { return lengthMinutes; }
    public List<ScreeningOptionDto> getScreenings() { return screenings; }
    public void setScreenings(List<ScreeningOptionDto> screenings) { this.screenings = screenings; }
}
