package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public class RewardStatusDto {
    private boolean inRewardProgram;
    private int freeTickets;
    private int ticketsPurchased;

    public RewardStatusDto() {}

    public RewardStatusDto(boolean inRewardProgram, int freeTickets, int ticketsPurchased) {
        this.inRewardProgram = inRewardProgram;
        this.freeTickets = freeTickets;
        this.ticketsPurchased = ticketsPurchased;
    }

    public boolean isInRewardProgram() { return inRewardProgram; }
    public void setInRewardProgram(boolean inRewardProgram) { this.inRewardProgram = inRewardProgram; }

    public int getFreeTickets() { return freeTickets; }
    public void setFreeTickets(int freeTickets) { this.freeTickets = freeTickets; }

    public int getTicketsPurchased() { return ticketsPurchased; }
    public void setTicketsPurchased(int ticketsPurchased) { this.ticketsPurchased = ticketsPurchased; }
}
