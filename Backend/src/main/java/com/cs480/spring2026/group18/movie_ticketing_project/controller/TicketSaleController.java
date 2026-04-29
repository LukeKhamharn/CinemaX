package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.BookingRequestDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.JwtService;
import com.cs480.spring2026.group18.movie_ticketing_project.service.TicketSaleService;
import com.cs480.spring2026.group18.movie_ticketing_project.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-sale")
public class TicketSaleController {
    private final TicketSaleService ticketSaleService;
    private final TicketService ticketService;

    public TicketSaleController(TicketSaleService ticketSaleService, TicketService ticketService) {
        this.ticketSaleService = ticketSaleService;
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<String> book(@RequestBody BookingRequestDto request, Authentication authentication) {
        Integer ticketId = ticketService.getTicketIdByScreening(request.getScreeningId());
        try {
            ticketSaleService.bookTicket(
                    ticketId,
                    request.getScreeningId(),
                    authentication.getName(),
                    request.getCardNumber(),
                    request.getPurchaseQuantity(),
                    request.getUseRewardTicket());
            return ResponseEntity.ok("Booking confirmed!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/guest-book")
    public ResponseEntity<String> guestBook(@RequestParam Integer screeningId, @RequestParam int purchaseQuantity) {
        Integer ticketId = ticketService.getTicketIdByScreening(screeningId);
        try {
            ticketSaleService.bookGuestTicket(ticketId, screeningId, purchaseQuantity);
            return ResponseEntity.ok("Purchase confirmed!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my-tickets")
    public List<PurchasedTicketDto> myTickets(Authentication authentication) {
        return ticketSaleService.getPurchasedTickets(authentication.getName());
    }
}
