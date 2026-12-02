package com.example.backend.web;

import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.TicketDtos;
import com.example.backend.security.SecurityUtils;
import com.example.backend.security.UserPrincipal;
import com.example.backend.service.AuthService;
import com.example.backend.service.MeService;
import com.example.backend.service.NotificationService;
import com.example.backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me")
public class MeController {
    private final AuthService authService;
    private final MeService meService;
    private final TicketService ticketService;
    private final NotificationService notificationService;

    public MeController(
            AuthService authService,
            MeService meService,
            TicketService ticketService,
            NotificationService notificationService) {
        this.authService = authService;
        this.meService = meService;
        this.ticketService = ticketService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public AuthDtos.UserDto me() {
        return authService.currentUser(SecurityUtils.current().getId());
    }

    @PatchMapping
    public AuthDtos.UserDto modifierProfil(@Valid @RequestBody AuthDtos.UpdateProfileRequest request) {
        return authService.updateProfile(SecurityUtils.current().getId(), request);
    }

    @GetMapping("/tickets/actif")
    public TicketDtos.TicketSuiviDto ticketActif() {
        return ticketService.ticketActif(SecurityUtils.current());
    }

    @GetMapping("/tickets")
    public List<TicketDtos.TicketSuiviDto> tickets() {
        return ticketService.mesTickets(SecurityUtils.current());
    }

    @GetMapping("/notifications")
    public List<TicketDtos.NotificationDto> notifications() {
        return notificationService.list(SecurityUtils.current().getId());
    }

    @PatchMapping("/notifications/{id}")
    public TicketDtos.NotificationDto marquerNotificationLue(@PathVariable Integer id) {
        return notificationService.markRead(SecurityUtils.current().getId(), id);
    }

    @GetMapping("/appareils")
    public List<AuthDtos.AppareilDto> appareils() {
        return meService.appareils(SecurityUtils.current().getId());
    }

    @PostMapping("/appareils")
    public AuthDtos.AppareilDto enregistrerAppareil(
            @Valid @RequestBody AuthDtos.AppareilRequest request) {
        return meService.enregistrerAppareil(SecurityUtils.current().getId(), request);
    }

    @DeleteMapping("/appareils/{token}")
    public void supprimerAppareil(@PathVariable String token) {
        UserPrincipal principal = SecurityUtils.current();
        meService.supprimerAppareil(principal.getId(), token);
    }
}
