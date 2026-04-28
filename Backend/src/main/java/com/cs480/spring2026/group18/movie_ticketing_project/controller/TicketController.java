package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.BookingRequestDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<String> book(@RequestBody BookingRequestDto request, Authentication authentication) {
        try {
            ticketService.bookTickets(request.getScreeningId(), request.getNumTickets(),
                    authentication.getName(), request.getCardNumber(), request.isUseRewardTicket());
            return ResponseEntity.ok("Booking confirmed!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/guest-book")
    public ResponseEntity<String> guestBook(@RequestBody BookingRequestDto request) {
        try {
            ticketService.bookTicketsGuest(request.getScreeningId(), request.getNumTickets());
            return ResponseEntity.ok("Purchase confirmed!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my-tickets")
    public List<PurchasedTicketDto> myTickets(Authentication authentication) {
        return ticketService.getPurchasedTickets(authentication.getName());
    }
}
