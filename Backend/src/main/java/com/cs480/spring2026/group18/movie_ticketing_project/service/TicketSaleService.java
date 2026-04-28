package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.config.GuestProperties;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketSaleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketSaleService {
    private final TicketRepository ticketRepository;
    private final TicketSaleRepository ticketSaleRepository;
    private final GuestProperties guestProperties;

    public TicketSaleService(TicketRepository ticketRepository, TicketSaleRepository ticketSaleRepository, GuestProperties guestProperties) {
        this.ticketRepository = ticketRepository;
        this.ticketSaleRepository = ticketSaleRepository;
        this.guestProperties = guestProperties;
    }

    @Transactional
    public void bookTicket(Integer ticketId, Integer screeningId, String clientEmail, String cardNumber, int purchaseQuantity) {
        //check if in stock first
        if(!ticketRepository.areTicketsInStock(ticketId, screeningId, purchaseQuantity)){
            throw new IllegalArgumentException("Not enough tickets in stock");
        }
        // book ticket
        ticketSaleRepository.bookTickets(screeningId, ticketId, clientEmail, cardNumber, purchaseQuantity);
        // update ticket inventory
        ticketRepository.decrementNumberOfTickets(ticketId, screeningId, purchaseQuantity);
    }

    @Transactional
    public void bookGuestTicket(Integer ticketId, Integer screeningId, int purchaseQuantity) {
        if(!ticketRepository.areTicketsInStock(ticketId, screeningId, purchaseQuantity)){
            throw new IllegalArgumentException("Not enough tickets in stock");
        }
        String email = guestProperties.getEmail();
        // book ticket
        ticketSaleRepository.bookTickets(screeningId, ticketId, email, null, purchaseQuantity);
        // update ticket inventory
        ticketRepository.decrementNumberOfTickets(ticketId, screeningId, purchaseQuantity);
    }

    public List<PurchasedTicketDto> getPurchasedTickets(String clientEmail) {
        return ticketSaleRepository.getPurchasedTickets(clientEmail);
    }
}
