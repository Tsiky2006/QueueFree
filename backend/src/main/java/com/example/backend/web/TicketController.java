package com.example.backend.web;

import com.example.backend.dto.TicketDtos;
import com.example.backend.security.SecurityUtils;
import com.example.backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/files/{idFile}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDtos.TicketSuiviDto prendreTicket(
            @PathVariable Integer idFile,
            @RequestBody(required = false) @Valid TicketDtos.CreateTicketRequest request) {
        return ticketService.prendreTicket(idFile, request, SecurityUtils.current());
    }

    @GetMapping("/tickets/{id}")
    public TicketDtos.TicketSuiviDto ticket(@PathVariable Integer id) {
        return ticketService.suivi(id, SecurityUtils.current());
    }

    @PostMapping("/tickets/{id}/report")
    public TicketDtos.TicketSuiviDto reporter(@PathVariable Integer id) {
        return ticketService.reporter(id, SecurityUtils.current());
    }

    @PostMapping("/tickets/{id}/annulation")
    public TicketDtos.TicketSuiviDto annuler(@PathVariable Integer id) {
        return ticketService.annuler(id, SecurityUtils.current());
    }
}
