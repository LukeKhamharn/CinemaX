package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.BookingRequestDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieSearchResultDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.TicketService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/search")
    public List<MovieSearchResultDto> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeAfter) {
        return ticketService.searchScreenings(title, date, timeAfter);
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
}
