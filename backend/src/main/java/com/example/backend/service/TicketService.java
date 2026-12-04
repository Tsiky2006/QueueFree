package com.example.backend.service;

import com.example.backend.dto.TicketDtos;
import com.example.backend.model.FileAttente;
import com.example.backend.model.Historique;
import com.example.backend.model.Service;
import com.example.backend.model.Ticket;
import com.example.backend.model.Utilisateur;
import com.example.backend.repository.FileAttenteRepository;
import com.example.backend.repository.HistoriqueRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.TicketActifExistantException;
import com.example.backend.repository.UtilisateurRepository;
import com.example.backend.security.UserPrincipal;
import com.example.backend.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@org.springframework.stereotype.Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final FileAttenteRepository fileAttenteRepository;
    private final ServiceRepository serviceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final HistoriqueRepository historiqueRepository;
    private final NotificationService notificationService;
    private final EstimationService estimationService;
    private final AuthorizationService authorizationService;
    private final Clock clock;
    private final long callTimeoutMinutes;
    private final long proximityMarginMinutes;
    private final boolean enforceHours;

    public TicketService(
            TicketRepository ticketRepository,
            FileAttenteRepository fileAttenteRepository,
            ServiceRepository serviceRepository,
            UtilisateurRepository utilisateurRepository,
            HistoriqueRepository historiqueRepository,
            NotificationService notificationService,
            EstimationService estimationService,
            AuthorizationService authorizationService,
            Clock clock,
            @Value("${app.queue.call-timeout-minutes:5}") long callTimeoutMinutes,
            @Value("${app.queue.proximity-margin-minutes:5}") long proximityMarginMinutes,
            @Value("${app.queue.enforce-hours:true}") boolean enforceHours) {
        this.ticketRepository = ticketRepository;
        this.fileAttenteRepository = fileAttenteRepository;
        this.serviceRepository = serviceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.historiqueRepository = historiqueRepository;
        this.notificationService = notificationService;
        this.estimationService = estimationService;
        this.authorizationService = authorizationService;
        this.clock = clock;
        this.callTimeoutMinutes = Math.max(1, callTimeoutMinutes);
        this.proximityMarginMinutes = Math.max(0, proximityMarginMinutes);
        this.enforceHours = enforceHours;
    }

    @Transactional
    public TicketDtos.TicketSuiviDto prendreTicket(
            Integer idFile, TicketDtos.CreateTicketRequest request, UserPrincipal principal) {
        FileAttente file = fileAttenteRepository.findByIdForUpdate(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));

        boolean mobile;
        if (principal.isClient()) {
            authorizationService.requireClient(principal);
            mobile = true;
            if (request != null && request.origine() != null
                    && !Statuts.ORIGINE_MOBILE.equalsIgnoreCase(request.origine())) {
                throw ApiException.badRequest("Un client ne peut creer que des tickets mobiles");
            }
            if (ticketRepository.existsByClientIdUtilisateurAndStatutIn(
                    principal.getId(), Statuts.TICKETS_ACTIFS)) {
                throw ApiException.conflict("Vous avez deja un ticket actif");
            }
        } else {
            authorizationService.requireCanManageFile(principal, file);
            String origine = request == null || request.origine() == null
                    ? Statuts.ORIGINE_SUR_PLACE : request.origine().trim().toUpperCase();
            if (Statuts.ORIGINE_MOBILE.equals(origine)) {
                throw ApiException.badRequest("Un ticket mobile doit etre cree par son client");
            }
            if (!Statuts.ORIGINE_SUR_PLACE.equals(origine)) {
                throw ApiException.badRequest("Origine invalide");
            }
            mobile = false;
        }

        Service service = file.getService();
        if (!Boolean.TRUE.equals(service.getStatut())) {
            throw ApiException.conflict("Ce service est desactive");
        }
        if (service.getEtablissement() == null || !Boolean.TRUE.equals(service.getEtablissement().getStatut())) {
            throw ApiException.conflict("Cet etablissement est desactive");
        }

        OffsetDateTime now = OffsetDateTime.now(clock);
        if (file.getDateFile() == null || !file.getDateFile().equals(LocalDate.now(clock))) {
            throw ApiException.conflict("Cette file n'est pas celle du jour");
        }
        if (!dansHoraires(service, now)) {
            throw ApiException.conflict("Le service est ferme a cette heure");
        }

        if (Statuts.FILE_CLOTURE_EN_COURS.equals(file.getStatut())) {
            throw ApiException.conflict("Les nouvelles entrees sont fermees pour cette file");
        }
        if (Statuts.FILE_FERMEE.equals(file.getStatut())) {
            if (Boolean.TRUE.equals(file.getFermetureManuelle())) {
                throw ApiException.conflict("La file a ete fermee par le personnel");
            }
            file.setStatut(Statuts.FILE_OUVERTE);
            file.setHeureOuverture(now);
            file.setHeureFermeture(null);
        }

        int numero = (file.getDernierNumero() == null ? 0 : file.getDernierNumero()) + 1;
        int ordre = (file.getDernierOrdre() == null ? 0 : file.getDernierOrdre()) + 1;
        file.setDernierNumero(numero);
        file.setDernierOrdre(ordre);
        fileAttenteRepository.save(file);

        Ticket ticket = new Ticket();
        ticket.setNumero(numero(service.getPrefixeTicket(), numero));
        ticket.setClient(mobile ? utilisateurRepository.findById(principal.getId())
                .orElseThrow(() -> ApiException.unauthorized("Utilisateur introuvable")) : null);
        ticket.setFileAttente(file);
        ticket.setOrdrePassage(ordre);
        ticket.setStatut(Statuts.TICKET_EN_ATTENTE);
        ticket.setDateCreation(now);
        ticket.setNombreReports(0);
        int tempsDeplacement = request == null || request.tempsDeplacement() == null
                ? 0 : Math.max(0, request.tempsDeplacement());
        ticket.setTempsDeplacement(tempsDeplacement);
        ticket.setOrigine(mobile ? Statuts.ORIGINE_MOBILE : Statuts.ORIGINE_SUR_PLACE);

        try {
            ticket = mobile
                    ? ticketRepository.saveMobileTicket(ticket)
                    : ticketRepository.save(ticket);
        } catch (TicketActifExistantException ex) {
            throw ApiException.conflict("Impossible de creer le ticket : conflit de numero ou ticket actif existant");
        }

        historique(ticket, principal.getId(), null, Statuts.TICKET_EN_ATTENTE, "CREATION", now);
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_CREATION,
                "Ticket cree",
                "Votre numero de ticket est " + ticket.getNumero(),
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_CREATION,
                        "numero", ticket.getNumero())
        );
        notifierToursProches(file, now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional(readOnly = true)
    public TicketDtos.TicketSuiviDto suivi(Integer idTicket, UserPrincipal principal) {
        Ticket ticket = ticketRepository.findById(idTicket)
                .orElseThrow(() -> ApiException.notFound("Ticket introuvable"));
        authorizationService.requireCanAccessTicket(principal, ticket);
        return estimationService.toSuivi(ticket, OffsetDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public TicketDtos.TicketSuiviDto ticketActif(UserPrincipal principal) {
        authorizationService.requireClient(principal);
        Ticket ticket = ticketRepository
                .findFirstByClientIdUtilisateurAndStatutInOrderByDateCreationDesc(
                        principal.getId(), Statuts.TICKETS_ACTIFS)
                .orElseThrow(() -> ApiException.notFound("Aucun ticket actif"));
        return estimationService.toSuivi(ticket, OffsetDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public List<TicketDtos.TicketSuiviDto> mesTickets(UserPrincipal principal) {
        authorizationService.requireClient(principal);
        OffsetDateTime now = OffsetDateTime.now(clock);
        return ticketRepository.findByClientIdUtilisateurOrderByDateCreationDesc(principal.getId())
                .stream()
                .map(t -> estimationService.toSuivi(t, now))
                .toList();
    }

    @Transactional
    public TicketDtos.TicketSuiviDto reporter(Integer idTicket, UserPrincipal principal) {
        LockedTicket locked = lockTicketAndFile(idTicket);
        Ticket ticket = locked.ticket();
        FileAttente file = locked.file();
        authorizationService.requireTicketOwner(principal, ticket);
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (!Statuts.TICKET_EN_ATTENTE.equals(ticket.getStatut())) {
            throw ApiException.conflict("Le report n'est possible qu'avant l'appel du ticket");
        }
        if (ticket.getNombreReports() != null && ticket.getNombreReports() >= 1) {
            throw ApiException.conflict("Ce ticket a deja ete reporte une fois");
        }
        if (Statuts.FILE_FERMEE.equals(file.getStatut())) {
            throw ApiException.conflict("La file est fermee");
        }
        int ordre = (file.getDernierOrdre() == null ? 0 : file.getDernierOrdre()) + 1;
        file.setDernierOrdre(ordre);
        ticket.setOrdrePassage(ordre);
        ticket.setNombreReports(1);
        ticket.setHeureReport(now);
        fileAttenteRepository.save(file);
        historique(ticket, principal.getId(),
                Statuts.TICKET_EN_ATTENTE, Statuts.TICKET_EN_ATTENTE, "REPORT", now);
        notificationService.rearmProximity(ticket.getIdTicket());
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_REPORT,
                "Passage reporte",
                "Vous avez ete replace a la fin de la file. Votre numero reste " + ticket.getNumero() + ".",
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_REPORT)
        );
        notifierToursProches(file, now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional
    public TicketDtos.TicketSuiviDto annuler(Integer idTicket, UserPrincipal principal) {
        LockedTicket locked = lockTicketAndFile(idTicket);
        Ticket ticket = locked.ticket();
        FileAttente file = locked.file();
        authorizationService.requireTicketOwner(principal, ticket);
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (!Statuts.TICKET_EN_ATTENTE.equals(ticket.getStatut())) {
            throw ApiException.conflict("Seul un ticket en attente peut etre annule");
        }
        String ancien = ticket.getStatut();
        ticket.setStatut(Statuts.TICKET_ANNULE);
        historique(ticket, principal.getId(), ancien, Statuts.TICKET_ANNULE, "ANNULATION", now);
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_ANNULATION,
                "Ticket annule",
                "Votre ticket " + ticket.getNumero() + " a ete annule.",
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_ANNULATION)
        );
        autoCloseIfEmpty(file, now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional
    public com.example.backend.dto.CatalogueDtos.FileInfoDto ouvrirFile(
            Integer idService, UserPrincipal principal) {
        Service service = serviceRepository.findByIdForUpdate(idService)
                .orElseThrow(() -> ApiException.notFound("Service introuvable"));
        authorizationService.requireCanManageService(principal, service);
        if (!Boolean.TRUE.equals(service.getStatut())) {
            throw ApiException.conflict("Le service est desactive");
        }
        OffsetDateTime now = OffsetDateTime.now(clock);
        LocalDate today = LocalDate.now(clock);
        FileAttente file = fileAttenteRepository
                .findByServiceAndDateForUpdate(idService, today)
                .orElseGet(() -> {
                    FileAttente created = new FileAttente();
                    created.setService(service);
                    created.setDateFile(today);
                    created.setDernierNumero(0);
                    created.setDernierOrdre(0);
                    return created;
                });
        file.setStatut(Statuts.FILE_OUVERTE);
        file.setFermetureManuelle(false);
        file.setHeureOuverture(now);
        file.setHeureFermeture(null);
        file = fileAttenteRepository.save(file);
        return estimationService.fileInfo(file, now);
    }

    @Transactional
    public com.example.backend.dto.CatalogueDtos.FileInfoDto fermerFile(
            Integer idFile, boolean definitive, UserPrincipal principal) {
        FileAttente file = fileAttenteRepository.findByIdForUpdate(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));
        authorizationService.requireCanManageFile(principal, file);
        OffsetDateTime now = OffsetDateTime.now(clock);
        boolean actifs = ticketRepository.existsByFileAttenteIdFileAndStatutIn(
                idFile, Statuts.TICKETS_ACTIFS);
        file.setFermetureManuelle(true);
        if (definitive || !actifs) {
            file.setStatut(Statuts.FILE_FERMEE);
            file.setHeureFermeture(now);
        } else {
            file.setStatut(Statuts.FILE_CLOTURE_EN_COURS);
        }
        fileAttenteRepository.save(file);
        return estimationService.fileInfo(file, now);
    }

    @Transactional
    public TicketDtos.TicketSuiviDto appelerProchain(Integer idFile, UserPrincipal principal) {
        FileAttente file = fileAttenteRepository.findByIdForUpdate(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));
        authorizationService.requireCanManageFile(principal, file);
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (Statuts.FILE_FERMEE.equals(file.getStatut())) {
            throw ApiException.conflict("La file est fermee");
        }
        expirerEcheancesDeLaFile(file, now);
        if (ticketRepository.existsByFileAttenteIdFileAndStatutIn(idFile, Statuts.TICKETS_TRAITEMENT)) {
            throw ApiException.conflict("Un client est deja pris en charge dans cette file");
        }
        List<Ticket> waiting = ticketRepository.findWaitingForUpdate(idFile);
        if (waiting.isEmpty()) {
            autoCloseIfEmpty(file, now);
            return null;
        }
        Ticket ticket = waiting.get(0);
        String ancien = ticket.getStatut();
        ticket.setStatut(Statuts.TICKET_APPELE);
        ticket.setHeureAppel(now);
        ticket.setHeureExpiration(now.plusMinutes(callTimeoutMinutes));
        historique(ticket, principal.getId(), ancien, Statuts.TICKET_APPELE, "APPEL", now);
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_APPEL,
                "C'est votre tour !",
                "Veuillez vous presenter dans les " + callTimeoutMinutes + " minutes.",
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_APPEL,
                        "expiration", ticket.getHeureExpiration().toString())
        );
        notifierToursProches(file, now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional
    public TicketDtos.TicketSuiviDto demarrer(Integer idTicket, UserPrincipal principal) {
        LockedTicket locked = lockTicketAndFile(idTicket);
        Ticket ticket = locked.ticket();
        authorizationService.requireCanManageFile(principal, locked.file());
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (!Statuts.TICKET_APPELE.equals(ticket.getStatut())) {
            throw ApiException.conflict("Ce ticket n'est pas appele");
        }
        if (ticket.getHeureExpiration() != null && !ticket.getHeureExpiration().isAfter(now)) {
            expirer(ticket, locked.file(), principal.getId(), now);
            autoCloseIfEmpty(locked.file(), now);
            throw ApiException.conflict("Le delai de presentation est depasse");
        }
        String ancien = ticket.getStatut();
        ticket.setStatut(Statuts.TICKET_EN_COURS);
        ticket.setHeureDebut(now);
        historique(ticket, principal.getId(), ancien, Statuts.TICKET_EN_COURS, "DEBUT_SERVICE", now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional
    public TicketDtos.TicketSuiviDto terminer(Integer idTicket, UserPrincipal principal) {
        LockedTicket locked = lockTicketAndFile(idTicket);
        Ticket ticket = locked.ticket();
        authorizationService.requireCanManageFile(principal, locked.file());
        if (!Statuts.TICKET_EN_COURS.equals(ticket.getStatut())) {
            throw ApiException.conflict("Ce ticket n'est pas en cours de traitement");
        }
        OffsetDateTime now = OffsetDateTime.now(clock);
        String ancien = ticket.getStatut();
        ticket.setStatut(Statuts.TICKET_TERMINE);
        ticket.setHeureFin(now);
        historique(ticket, principal.getId(), ancien, Statuts.TICKET_TERMINE, "FIN_SERVICE", now);
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_FIN_SERVICE,
                "Service termine",
                "Merci pour votre visite.",
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_FIN_SERVICE)
        );
        autoCloseIfEmpty(locked.file(), now);
        return estimationService.toSuivi(ticket, now);
    }

    @Transactional
    public TicketDtos.TicketSuiviDto expirerTicket(Integer idTicket, UserPrincipal principal) {
        LockedTicket locked = lockTicketAndFile(idTicket);
        authorizationService.requireCanManageFile(principal, locked.file());
        OffsetDateTime now = OffsetDateTime.now(clock);
        if (!Statuts.TICKET_APPELE.equals(locked.ticket().getStatut())
                || locked.ticket().getHeureExpiration() == null
                || locked.ticket().getHeureExpiration().isAfter(now)) {
            throw ApiException.conflict("Ce ticket ne peut pas encore etre marque absent");
        }
        expirer(locked.ticket(), locked.file(), principal.getId(), now);
        autoCloseIfEmpty(locked.file(), now);
        return estimationService.toSuivi(locked.ticket(), now);
    }

    @Transactional
    public int expirerTicketsAbsents() {
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<Ticket> candidats = ticketRepository
                .findByStatutAndHeureExpirationLessThanEqual(Statuts.TICKET_APPELE, now);
        int count = 0;
        for (Ticket reference : candidats) {
            FileAttente file = fileAttenteRepository
                    .findByIdForUpdate(reference.getFileAttente().getIdFile())
                    .orElse(null);
            if (file == null) {
                continue;
            }
            Ticket ticket = ticketRepository.findByIdForUpdate(reference.getIdTicket()).orElse(null);
            if (ticket == null || !Statuts.TICKET_APPELE.equals(ticket.getStatut())
                    || ticket.getHeureExpiration() == null
                    || ticket.getHeureExpiration().isAfter(now)) {
                continue;
            }
            expirer(ticket, file, null, now);
            autoCloseIfEmpty(file, now);
            count++;
        }
        return count;
    }

    @Transactional
    public void notifierToursProchesPlanifie() {
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<FileAttente> files = fileAttenteRepository.findByDateFileAndStatutIn(
                LocalDate.now(clock), List.of(Statuts.FILE_OUVERTE, Statuts.FILE_CLOTURE_EN_COURS));
        for (FileAttente file : files) {
            notifierToursProches(file, now);
        }
    }

    private void expirerEcheancesDeLaFile(FileAttente file, OffsetDateTime now) {
        List<Ticket> actifs = ticketRepository.findByFileAttenteIdFileAndStatutInOrderByOrdrePassageAsc(
                file.getIdFile(), List.of(Statuts.TICKET_APPELE));
        for (Ticket reference : actifs) {
            if (reference.getHeureExpiration() != null && !reference.getHeureExpiration().isAfter(now)) {
                Ticket ticket = ticketRepository.findByIdForUpdate(reference.getIdTicket()).orElse(null);
                if (ticket != null && Statuts.TICKET_APPELE.equals(ticket.getStatut())
                        && ticket.getHeureExpiration() != null
                        && !ticket.getHeureExpiration().isAfter(now)) {
                    expirer(ticket, file, null, now);
                }
            }
        }
    }

    private void expirer(Ticket ticket, FileAttente file, Integer idUtilisateur, OffsetDateTime now) {
        String ancien = ticket.getStatut();
        ticket.setStatut(Statuts.TICKET_EXPIRE);
        ticket.setHeureExpiration(ticket.getHeureExpiration() == null ? now : ticket.getHeureExpiration());
        historique(ticket, idUtilisateur, ancien, Statuts.TICKET_EXPIRE, "CLIENT_ABSENT", now);
        notificationService.notifyClient(
                ticket,
                Statuts.NOTIF_EXPIRATION,
                "Ticket expire",
                "Vous avez rate votre tour. Vous pouvez prendre un nouveau ticket.",
                Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_EXPIRATION)
        );
    }

    private void notifierToursProches(FileAttente file, OffsetDateTime now) {
        for (EstimationService.TicketEstimation estimation : estimationService.estimations(file, now)) {
            Ticket ticket = estimation.ticket();
            if (ticket.getClient() == null) {
                continue;
            }
            long deplacement = ticket.getTempsDeplacement() == null ? 0 : ticket.getTempsDeplacement();
            if (estimation.attenteMinutes() <= deplacement + proximityMarginMinutes) {
                notificationService.notifyClient(
                        ticket,
                        Statuts.NOTIF_PROXIMITE,
                        "Votre tour approche",
                        "Temps d'attente estime : " + estimation.attenteMinutes()
                                + " minutes. Preparez votre deplacement.",
                        Map.of("idTicket", ticket.getIdTicket(), "type", Statuts.NOTIF_PROXIMITE,
                                "attenteMinutes", estimation.attenteMinutes())
                );
            }
        }
    }

    private void autoCloseIfEmpty(FileAttente file, OffsetDateTime now) {
        boolean actifs = ticketRepository.existsByFileAttenteIdFileAndStatutIn(
                file.getIdFile(), Statuts.TICKETS_ACTIFS);
        if (!actifs) {
            file.setStatut(Statuts.FILE_FERMEE);
            file.setHeureFermeture(now);
            fileAttenteRepository.save(file);
        }
    }

    private LockedTicket lockTicketAndFile(Integer idTicket) {
        Ticket snapshot = ticketRepository.findById(idTicket)
                .orElseThrow(() -> ApiException.notFound("Ticket introuvable"));
        Integer idFile = snapshot.getFileAttente().getIdFile();
        FileAttente file = fileAttenteRepository.findByIdForUpdate(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));
        Ticket ticket = ticketRepository.findByIdForUpdate(idTicket)
                .orElseThrow(() -> ApiException.notFound("Ticket introuvable"));
        return new LockedTicket(ticket, file);
    }

    private void historique(
            Ticket ticket, Integer idUtilisateur, String ancien, String nouveau, String action,
            OffsetDateTime now) {
        Historique historique = new Historique();
        historique.setTicket(ticket);
        if (idUtilisateur != null) {
            Utilisateur utilisateur = utilisateurRepository.findById(idUtilisateur).orElse(null);
            historique.setUtilisateur(utilisateur);
        }
        historique.setAncienStatut(ancien);
        historique.setNouveauStatut(nouveau);
        historique.setAction(action);
        historique.setDateAction(now);
        ticketRepository.save(ticket);
        historiqueRepository.save(historique);
    }

    private boolean dansHoraires(Service service, OffsetDateTime now) {
        if (!enforceHours) {
            return true;
        }
        LocalTime heure = now.toLocalTime();
        if (service.getHeureOuverture() != null && service.getHeureFermeture() != null
                && (heure.isBefore(service.getHeureOuverture()) || !heure.isBefore(service.getHeureFermeture()))) {
            return false;
        }
        var etablissement = service.getEtablissement();
        if (etablissement != null && etablissement.getHeureOuverture() != null
                && etablissement.getHeureFermeture() != null
                && (heure.isBefore(etablissement.getHeureOuverture())
                || !heure.isBefore(etablissement.getHeureFermeture()))) {
            return false;
        }
        return true;
    }

    private String numero(String prefixe, int numero) {
        String prefix = prefixe == null ? "" : prefixe;
        return prefix + String.format("%03d", numero);
    }

    private record LockedTicket(Ticket ticket, FileAttente file) {}
}
