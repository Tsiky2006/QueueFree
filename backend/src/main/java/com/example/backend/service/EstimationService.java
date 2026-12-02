package com.example.backend.service;

import com.example.backend.dto.CatalogueDtos;
import com.example.backend.dto.TicketDtos;
import com.example.backend.model.FileAttente;
import com.example.backend.model.Ticket;
import com.example.backend.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EstimationService {
    private final TicketRepository ticketRepository;

    public EstimationService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public record TicketEstimation(
            Ticket ticket,
            int position,
            int personnesAvant,
            long attenteMinutes
    ) {}

    @Transactional(readOnly = true)
    public Optional<TicketEstimation> estimationFor(Ticket ticket, OffsetDateTime now) {
        if (ticket == null || ticket.getFileAttente() == null) {
            return Optional.empty();
        }
        if (Statuts.TICKET_APPELE.equals(ticket.getStatut())
                || Statuts.TICKET_EN_COURS.equals(ticket.getStatut())) {
            return Optional.of(new TicketEstimation(ticket, 1, 0, 0));
        }
        if (!Statuts.TICKET_EN_ATTENTE.equals(ticket.getStatut())) {
            return Optional.empty();
        }
        List<Ticket> tickets = ticketRepository
                .findByFileAttenteIdFileOrderByOrdrePassageAsc(ticket.getFileAttente().getIdFile());
        return tickets.stream()
                .filter(t -> t.getIdTicket().equals(ticket.getIdTicket()))
                .findFirst()
                .map(t -> compute(t, tickets, now));
    }

    @Transactional(readOnly = true)
    public List<TicketEstimation> estimations(FileAttente file, OffsetDateTime now) {
        List<Ticket> tickets = ticketRepository
                .findByFileAttenteIdFileOrderByOrdrePassageAsc(file.getIdFile());
        List<TicketEstimation> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (Statuts.TICKET_EN_ATTENTE.equals(ticket.getStatut())) {
                result.add(compute(ticket, tickets, now));
            }
        }
        return result;
    }

    private TicketEstimation compute(Ticket ticket, List<Ticket> tickets, OffsetDateTime now) {
        int duree = dureeMoyenne(ticket);
        int personnesAvant = 0;
        long minutes = 0;
        for (Ticket other : tickets) {
            if (other.getIdTicket().equals(ticket.getIdTicket())) {
                continue;
            }
            boolean actif = Statuts.TICKET_APPELE.equals(other.getStatut())
                    || Statuts.TICKET_EN_COURS.equals(other.getStatut());
            boolean devantEnAttente = Statuts.TICKET_EN_ATTENTE.equals(other.getStatut())
                    && other.getOrdrePassage() != null
                    && ticket.getOrdrePassage() != null
                    && other.getOrdrePassage() < ticket.getOrdrePassage();
            if (actif || devantEnAttente) {
                personnesAvant++;
                minutes += contribution(other, duree, now);
            }
        }
        long attente = Math.max(0, Math.round(Math.ceil(minutes)));
        return new TicketEstimation(ticket, personnesAvant + 1, personnesAvant, attente);
    }

    private long contribution(Ticket ticket, int dureeMoyenne, OffsetDateTime now) {
        if (Statuts.TICKET_EN_ATTENTE.equals(ticket.getStatut())) {
            return dureeMoyenne;
        }
        if (Statuts.TICKET_EN_COURS.equals(ticket.getStatut())) {
            long elapsed = 0;
            if (ticket.getHeureDebut() != null) {
                elapsed = Math.max(0, Duration.between(ticket.getHeureDebut(), now).toMinutes());
            }
            return Math.max(0, dureeMoyenne - elapsed);
        }
        if (Statuts.TICKET_APPELE.equals(ticket.getStatut())) {
            long delaiAppel = 0;
            if (ticket.getHeureExpiration() != null && ticket.getHeureExpiration().isAfter(now)) {
                delaiAppel = Math.max(0, Duration.between(now, ticket.getHeureExpiration()).toMinutes());
            }
            return dureeMoyenne + delaiAppel;
        }
        return 0;
    }

    private int dureeMoyenne(Ticket ticket) {
        if (ticket.getFileAttente() == null
                || ticket.getFileAttente().getService() == null
                || ticket.getFileAttente().getService().getDureeMoyenne() == null) {
            return 0;
        }
        return ticket.getFileAttente().getService().getDureeMoyenne();
    }

    @Transactional(readOnly = true)
    public TicketDtos.TicketSuiviDto toSuivi(Ticket ticket, OffsetDateTime now) {
        Optional<TicketEstimation> estimation = estimationFor(ticket, now);
        Integer position = estimation.map(TicketEstimation::position).orElse(null);
        Integer personnesAvant = estimation.map(TicketEstimation::personnesAvant).orElse(null);
        Long attente = estimation.map(TicketEstimation::attenteMinutes).orElse(null);
        OffsetDateTime heurePassage = attente == null ? null : now.plusMinutes(attente);
        FileAttente file = ticket.getFileAttente();
        return new TicketDtos.TicketSuiviDto(
                ticket.getIdTicket(),
                ticket.getNumero(),
                ticket.getStatut(),
                position,
                personnesAvant,
                attente,
                heurePassage,
                ticket.getNombreReports(),
                ticket.getTempsDeplacement(),
                ticket.getOrigine(),
                file == null ? null : file.getIdFile(),
                file == null || file.getService() == null ? null : file.getService().getIdService(),
                file == null || file.getService() == null ? null : file.getService().getNom(),
                file == null || file.getService() == null || file.getService().getEtablissement() == null
                        ? null : file.getService().getEtablissement().getIdEtablissement(),
                file == null || file.getService() == null || file.getService().getEtablissement() == null
                        ? null : file.getService().getEtablissement().getNom(),
                ticket.getDateCreation(),
                ticket.getHeureAppel(),
                ticket.getHeureExpiration(),
                ticket.getHeureDebut(),
                ticket.getHeureFin(),
                ticket.getHeureReport()
        );
    }

    @Transactional(readOnly = true)
    public CatalogueDtos.FileInfoDto fileInfo(FileAttente file, OffsetDateTime now) {
        List<Ticket> tickets = ticketRepository
                .findByFileAttenteIdFileOrderByOrdrePassageAsc(file.getIdFile());
        long attente = tickets.stream()
                .filter(t -> Statuts.TICKET_EN_ATTENTE.equals(t.getStatut())).count();
        long appele = tickets.stream()
                .filter(t -> Statuts.TICKET_APPELE.equals(t.getStatut())).count();
        long enCours = tickets.stream()
                .filter(t -> Statuts.TICKET_EN_COURS.equals(t.getStatut())).count();
        long termine = tickets.stream()
                .filter(t -> Statuts.TICKET_TERMINE.equals(t.getStatut())).count();
        long annule = tickets.stream()
                .filter(t -> Statuts.TICKET_ANNULE.equals(t.getStatut())).count();
        long expire = tickets.stream()
                .filter(t -> Statuts.TICKET_EXPIRE.equals(t.getStatut())).count();
        Ticket courant = tickets.stream()
                .filter(t -> Statuts.TICKET_APPELE.equals(t.getStatut())
                        || Statuts.TICKET_EN_COURS.equals(t.getStatut()))
                .findFirst()
                .orElse(null);
        return new CatalogueDtos.FileInfoDto(
                file.getIdFile(),
                file.getService().getIdService(),
                file.getService().getNom(),
                file.getService().getEtablissement().getIdEtablissement(),
                file.getService().getEtablissement().getNom(),
                file.getDateFile(),
                file.getHeureOuverture(),
                file.getHeureFermeture(),
                file.getDernierNumero(),
                file.getDernierOrdre(),
                file.getStatut(),
                !Statuts.FILE_FERMEE.equals(file.getStatut()),
                Statuts.FILE_OUVERTE.equals(file.getStatut()),
                attente,
                appele,
                enCours,
                termine,
                annule,
                expire,
                courant == null ? null : courant.getIdTicket(),
                courant == null ? null : courant.getNumero()
        );
    }
}
