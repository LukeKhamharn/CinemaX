package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketRepository;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }


    public Integer getTicketIdByScreening(Integer screeningId) {
        return ticketRepository.getTicketIdByScreening(screeningId);
    }
}
