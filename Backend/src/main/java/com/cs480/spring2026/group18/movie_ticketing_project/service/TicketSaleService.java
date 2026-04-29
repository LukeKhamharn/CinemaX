package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.config.GuestProperties;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.TicketSaleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketSaleService {
    private final TicketRepository ticketRepository;
    private final TicketSaleRepository ticketSaleRepository;
    private final ClientRepository clientRepository;
    private final GuestProperties guestProperties;

    public TicketSaleService(
            TicketRepository ticketRepository,
            TicketSaleRepository ticketSaleRepository,
            ClientRepository clientRepository,
            GuestProperties guestProperties) {
        this.ticketRepository = ticketRepository;
        this.ticketSaleRepository = ticketSaleRepository;
        this.clientRepository = clientRepository;
        this.guestProperties = guestProperties;
    }

    @Transactional
    public void bookTicket(Integer ticketId, Integer screeningId, String clientEmail, String cardNumber, int purchaseQuantity, Boolean useRewardTicket) {
        if (!ticketRepository.areTicketsInStock(ticketId, screeningId, purchaseQuantity)) {
            throw new IllegalArgumentException("Not enough tickets in stock");
        }

        if (Boolean.TRUE.equals(useRewardTicket)) {
            if (clientRepository.getFreeTickets(clientEmail) <= 0) {
                throw new IllegalArgumentException("No free reward tickets available.");
            }
            clientRepository.decrementFreeTickets(clientEmail);
        }

        ticketSaleRepository.bookTickets(screeningId, ticketId, clientEmail, cardNumber, purchaseQuantity);

        int rowsAffected = ticketRepository.decrementNumberOfTickets(ticketId, screeningId, purchaseQuantity);
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Not enough tickets in stock");
        }

        // Award 1 free ticket per 10 tickets purchased (reward program members only)
        int newTotal = clientRepository.getTotalTicketsPurchased(clientEmail);
        int oldTotal = newTotal - purchaseQuantity;
        int earned = newTotal / 10 - oldTotal / 10;
        if (earned > 0) {
            clientRepository.addFreeTickets(clientEmail, earned);
        }
    }

    @Transactional
    public void bookGuestTicket(Integer ticketId, Integer screeningId, int purchaseQuantity) {
        if (!ticketRepository.areTicketsInStock(ticketId, screeningId, purchaseQuantity)) {
            throw new IllegalArgumentException("Not enough tickets in stock");
        }
        String email = guestProperties.getEmail();
        ticketSaleRepository.bookTickets(screeningId, ticketId, email, null, purchaseQuantity);
        int rowsAffected = ticketRepository.decrementNumberOfTickets(ticketId, screeningId, purchaseQuantity);
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Not enough tickets in stock");
        }
    }

    public List<PurchasedTicketDto> getPurchasedTickets(String clientEmail) {
        return ticketSaleRepository.getPurchasedTickets(clientEmail);
    }
}
