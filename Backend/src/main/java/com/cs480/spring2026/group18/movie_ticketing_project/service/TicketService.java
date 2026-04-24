package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieSearchResultDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<MovieSearchResultDto> searchScreenings(String title, LocalDate date, LocalTime timeAfter) {
        return ticketRepository.searchScreenings(title, date, timeAfter);
    }

    public void bookTickets(int screeningId, int numTickets, String clientEmail, String cardNumber, boolean useRewardTicket) {
        if (numTickets <= 0) {
            throw new IllegalArgumentException("Number of tickets must be at least 1.");
        }
        ticketRepository.bookTickets(screeningId, numTickets, clientEmail, cardNumber, useRewardTicket);
    }
}
