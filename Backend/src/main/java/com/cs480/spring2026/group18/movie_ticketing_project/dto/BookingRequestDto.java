package com.cs480.spring2026.group18.movie_ticketing_project.dto;

public class BookingRequestDto {
    private int screeningId;
    private int numTickets;
    private String cardNumber;
    private boolean useRewardTicket;

    public BookingRequestDto() {}

    public int getScreeningId() { return screeningId; }
    public void setScreeningId(int screeningId) { this.screeningId = screeningId; }

    public int getNumTickets() { return numTickets; }
    public void setNumTickets(int numTickets) { this.numTickets = numTickets; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public boolean isUseRewardTicket() { return useRewardTicket; }
    public void setUseRewardTicket(boolean useRewardTicket) { this.useRewardTicket = useRewardTicket; }
}
