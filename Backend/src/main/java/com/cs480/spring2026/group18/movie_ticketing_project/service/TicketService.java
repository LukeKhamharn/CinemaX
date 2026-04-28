package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public void bookTickets(int screeningId, int numTickets, String clientEmail, String cardNumber, boolean useRewardTicket) {
        if (numTickets <= 0) {
            throw new IllegalArgumentException("Number of tickets must be at least 1.");
        }
        ticketRepository.bookTickets(screeningId, numTickets, clientEmail, cardNumber, useRewardTicket);
    }

    public void bookTicketsGuest(int screeningId, int numTickets) {
        if (numTickets <= 0) {
            throw new IllegalArgumentException("Number of tickets must be at least 1.");
        }
        ticketRepository.bookTicketsGuest(screeningId, numTickets);
    }

    public List<PurchasedTicketDto> getPurchasedTickets(String clientEmail) {
        return ticketRepository.getPurchasedTickets(clientEmail);
    }
}
