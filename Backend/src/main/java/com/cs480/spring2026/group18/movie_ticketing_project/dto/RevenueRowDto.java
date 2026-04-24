package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public class RevenueRowDto {
    private String label;
    private int ticketsSold;
    private double revenue;

    public RevenueRowDto() {}

    public RevenueRowDto(String label, int ticketsSold, double revenue) {
        this.label = label;
        this.ticketsSold = ticketsSold;
        this.revenue = revenue;
    }

    public String getLabel() { return label; }
    public int getTicketsSold() { return ticketsSold; }
    public double getRevenue() { return revenue; }
}
