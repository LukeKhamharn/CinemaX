package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class OccupancyRowDto {
    private int screeningId;
    private String movieTitle;
    private LocalDate date;
    private LocalTime time;
    private int theaterId;
    private int capacity;
    private int ticketsSold;
    private double occupancyRate;

    public OccupancyRowDto() {}

    public OccupancyRowDto(int screeningId, String movieTitle, LocalDate date, LocalTime time,
                            int theaterId, int capacity, int ticketsSold, double occupancyRate) {
        this.screeningId = screeningId;
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;
        this.theaterId = theaterId;
        this.capacity = capacity;
        this.ticketsSold = ticketsSold;
        this.occupancyRate = occupancyRate;
    }

    public int getScreeningId() { return screeningId; }
    public String getMovieTitle() { return movieTitle; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public int getTheaterId() { return theaterId; }
    public int getCapacity() { return capacity; }
    public int getTicketsSold() { return ticketsSold; }
    public double getOccupancyRate() { return occupancyRate; }
}
