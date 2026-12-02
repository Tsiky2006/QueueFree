package com.example.backend.web;

import com.example.backend.dto.AdminDtos;
import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.CatalogueDtos;
import com.example.backend.dto.TicketDtos;
import com.example.backend.security.SecurityUtils;
import com.example.backend.service.AdminService;
import com.example.backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final TicketService ticketService;

    public AdminController(AdminService adminService, TicketService ticketService) {
        this.adminService = adminService;
        this.ticketService = ticketService;
    }

    @GetMapping("/etablissement")
    public CatalogueDtos.EtablissementDto etablissement() {
        return adminService.etablissement(SecurityUtils.current());
    }

    @PatchMapping("/etablissement")
    public CatalogueDtos.EtablissementDto modifierEtablissement(
            @Valid @RequestBody AdminDtos.UpdateEtablissementRequest request) {
        return adminService.modifierEtablissement(SecurityUtils.current(), request);
    }

    @GetMapping("/services")
    public List<CatalogueDtos.ServiceDto> services() {
        return adminService.services(SecurityUtils.current());
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogueDtos.ServiceDto creerService(
            @Valid @RequestBody AdminDtos.ServiceRequest request) {
        return adminService.creerService(SecurityUtils.current(), request);
    }

    @PatchMapping("/services/{id}")
    public CatalogueDtos.ServiceDto modifierService(
            @PathVariable Integer id,
            @Valid @RequestBody AdminDtos.UpdateServiceRequest request) {
        return adminService.modifierService(id, SecurityUtils.current(), request);
    }

    @DeleteMapping("/services/{id}")
    public CatalogueDtos.ServiceDto desactiverService(@PathVariable Integer id) {
        return adminService.desactiverService(id, SecurityUtils.current());
    }

    @GetMapping("/responsables")
    public List<AuthDtos.UserDto> responsables() {
        return adminService.responsables(SecurityUtils.current());
    }

    @PostMapping("/responsables")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.UserDto creerResponsable(
            @Valid @RequestBody AdminDtos.ResponsableRequest request) {
        return adminService.creerResponsable(SecurityUtils.current(), request);
    }

    @GetMapping("/affectations")
    public List<AdminDtos.AffectationDto> affectations() {
        return adminService.affectations(SecurityUtils.current());
    }

    @PostMapping("/affectations")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDtos.AffectationDto affecter(
            @Valid @RequestBody AdminDtos.AffectationRequest request) {
        return adminService.affecter(SecurityUtils.current(), request);
    }

    @DeleteMapping("/affectations/{id}")
    public AdminDtos.AffectationDto desactiverAffectation(@PathVariable Integer id) {
        return adminService.desactiverAffectation(id, SecurityUtils.current());
    }

    @PostMapping("/services/{id}/files")
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogueDtos.FileInfoDto ouvrirFile(@PathVariable Integer id) {
        return ticketService.ouvrirFile(id, SecurityUtils.current());
    }

    @GetMapping("/services/{id}/tickets")
    public AdminDtos.FileTicketsDto ticketsDuJour(@PathVariable Integer id) {
        return adminService.ticketsDuJour(SecurityUtils.current(), id);
    }

    @GetMapping("/files/{id}")
    public CatalogueDtos.FileInfoDto file(@PathVariable Integer id) {
        return adminService.file(SecurityUtils.current(), id);
    }

    @GetMapping("/files/{id}/tickets")
    public AdminDtos.FileTicketsDto tickets(@PathVariable Integer id) {
        return adminService.tickets(SecurityUtils.current(), id);
    }

    @PostMapping("/files/{id}/fermeture")
    public CatalogueDtos.FileInfoDto fermerFile(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "false") boolean definitive) {
        return ticketService.fermerFile(id, definitive, SecurityUtils.current());
    }

    @PostMapping("/files/{id}/appel")
    public ResponseEntity<TicketDtos.TicketSuiviDto> appelerProchain(@PathVariable Integer id) {
        TicketDtos.TicketSuiviDto ticket = ticketService.appelerProchain(id, SecurityUtils.current());
        if (ticket == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/tickets/{id}/debut")
    public TicketDtos.TicketSuiviDto demarrer(@PathVariable Integer id) {
        return ticketService.demarrer(id, SecurityUtils.current());
    }

    @PostMapping("/tickets/{id}/fin")
    public TicketDtos.TicketSuiviDto terminer(@PathVariable Integer id) {
        return ticketService.terminer(id, SecurityUtils.current());
    }

    @PostMapping("/tickets/{id}/expiration")
    public TicketDtos.TicketSuiviDto expirer(@PathVariable Integer id) {
        return ticketService.expirerTicket(id, SecurityUtils.current());
    }

    @GetMapping("/historique")
    public List<TicketDtos.HistoriqueDto> historique(
            @RequestParam(required = false) Integer serviceId,
            @RequestParam(required = false) Integer ticketId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) OffsetDateTime from,
            @RequestParam(required = false) OffsetDateTime to) {
        return adminService.historique(
                SecurityUtils.current(), serviceId, ticketId, action, from, to);
    }

    @GetMapping("/statistiques")
    public TicketDtos.StatistiquesDto statistiques(
            @RequestParam(required = false) Integer serviceId,
            @RequestParam(required = false) OffsetDateTime from,
            @RequestParam(required = false) OffsetDateTime to) {
        return adminService.statistiques(SecurityUtils.current(), serviceId, from, to);
    }
}
