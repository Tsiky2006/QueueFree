package com.example.backend.service;

import com.example.backend.dto.AdminDtos;
import com.example.backend.dto.AuthDtos;
import com.example.backend.dto.CatalogueDtos;
import com.example.backend.dto.TicketDtos;
import com.example.backend.model.Affectation;
import com.example.backend.model.Categorie;
import com.example.backend.model.Etablissement;
import com.example.backend.model.FileAttente;
import com.example.backend.model.Historique;
import com.example.backend.model.Lieu;
import com.example.backend.model.Role;
import com.example.backend.model.Service;
import com.example.backend.model.Ticket;
import com.example.backend.model.Utilisateur;
import com.example.backend.repository.AffectationRepository;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.repository.EtablissementRepository;
import com.example.backend.repository.FileAttenteRepository;
import com.example.backend.repository.HistoriqueRepository;
import com.example.backend.repository.LieuRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.TicketRepository;
import com.example.backend.repository.UtilisateurRepository;
import com.example.backend.security.UserPrincipal;
import com.example.backend.web.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@org.springframework.stereotype.Service
public class AdminService {
    private static final OffsetDateTime EPOCH = OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final EtablissementRepository etablissementRepository;
    private final CategorieRepository categorieRepository;
    private final LieuRepository lieuRepository;
    private final ServiceRepository serviceRepository;
    private final AffectationRepository affectationRepository;
    private final FileAttenteRepository fileAttenteRepository;
    private final TicketRepository ticketRepository;
    private final HistoriqueRepository historiqueRepository;
    private final AuthorizationService authorizationService;
    private final CatalogueService catalogueService;
    private final EstimationService estimationService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public AdminService(
            UtilisateurRepository utilisateurRepository,
            RoleRepository roleRepository,
            EtablissementRepository etablissementRepository,
            CategorieRepository categorieRepository,
            LieuRepository lieuRepository,
            ServiceRepository serviceRepository,
            AffectationRepository affectationRepository,
            FileAttenteRepository fileAttenteRepository,
            TicketRepository ticketRepository,
            HistoriqueRepository historiqueRepository,
            AuthorizationService authorizationService,
            CatalogueService catalogueService,
            EstimationService estimationService,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.etablissementRepository = etablissementRepository;
        this.categorieRepository = categorieRepository;
        this.lieuRepository = lieuRepository;
        this.serviceRepository = serviceRepository;
        this.affectationRepository = affectationRepository;
        this.fileAttenteRepository = fileAttenteRepository;
        this.ticketRepository = ticketRepository;
        this.historiqueRepository = historiqueRepository;
        this.authorizationService = authorizationService;
        this.catalogueService = catalogueService;
        this.estimationService = estimationService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CatalogueDtos.EtablissementDto etablissement(UserPrincipal principal) {
        Integer id = authorizationService.requireManagerEstablishment(principal);
        return catalogueService.toDto(catalogueService.getEtablissement(id), true);
    }

    @Transactional
    public CatalogueDtos.EtablissementDto modifierEtablissement(
            UserPrincipal principal, AdminDtos.UpdateEtablissementRequest request) {
        Integer id = authorizationService.requireManagerEstablishment(principal);
        Etablissement etablissement = etablissementRepository.findByIdForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("Etablissement introuvable"));
        if (request.nom() != null && !request.nom().isBlank()) {
            etablissement.setNom(request.nom().trim());
        }
        if (request.description() != null) {
            etablissement.setDescription(request.description());
        }
        if (request.adresse() != null && !request.adresse().isBlank()) {
            etablissement.setAdresse(request.adresse().trim());
        }
        if (request.telephone() != null) {
            etablissement.setTelephone(request.telephone());
        }
        if (request.logo() != null) {
            etablissement.setLogo(request.logo());
        }
        if (request.idCategorie() != null) {
            Categorie categorie = categorieRepository.findById(request.idCategorie())
                    .orElseThrow(() -> ApiException.badRequest("Categorie introuvable"));
            etablissement.setCategorie(categorie);
        }
        if (request.idLieu() != null) {
            Lieu lieu = lieuRepository.findById(request.idLieu())
                    .orElseThrow(() -> ApiException.badRequest("Lieu introuvable"));
            etablissement.setLieu(lieu);
        } else if (request.ville() != null && !request.ville().isBlank()
                && request.quartier() != null && !request.quartier().isBlank()) {
            Lieu lieu = lieuRepository
                    .findByVilleIgnoreCaseAndQuartierIgnoreCase(
                            request.ville().trim(), request.quartier().trim())
                    .orElseGet(() -> {
                        Lieu created = new Lieu();
                        created.setVille(request.ville().trim());
                        created.setQuartier(request.quartier().trim());
                        return lieuRepository.save(created);
                    });
            etablissement.setLieu(lieu);
        }
        LocalTime ouverture = request.heureOuverture() == null
                ? etablissement.getHeureOuverture() : request.heureOuverture();
        LocalTime fermeture = request.heureFermeture() == null
                ? etablissement.getHeureFermeture() : request.heureFermeture();
        if (ouverture == null || fermeture == null || !fermeture.isAfter(ouverture)) {
            throw ApiException.badRequest("L'heure de fermeture doit etre posterieure a l'ouverture");
        }
        etablissement.setHeureOuverture(ouverture);
        etablissement.setHeureFermeture(fermeture);
        if (request.statut() != null) {
            etablissement.setStatut(request.statut());
        }
        return catalogueService.toDto(etablissementRepository.save(etablissement), true);
    }

    @Transactional(readOnly = true)
    public List<CatalogueDtos.ServiceDto> services(UserPrincipal principal) {
        authorizationService.requireStaff(principal);
        List<Service> services;
        if (principal.isManager()) {
            Integer id = authorizationService.requireManagerEstablishment(principal);
            services = serviceRepository.findByEtablissementIdEtablissementOrderByNomAsc(id);
        } else {
            services = affectationRepository
                    .findByResponsableIdUtilisateurAndStatutTrue(principal.getId())
                    .stream()
                    .map(Affectation::getService)
                    .distinct()
                    .sorted((a, b) -> a.getNom().compareToIgnoreCase(b.getNom()))
                    .toList();
        }
        return services.stream().map(catalogueService::toDto).toList();
    }

    @Transactional
    public CatalogueDtos.ServiceDto creerService(UserPrincipal principal, AdminDtos.ServiceRequest request) {
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Etablissement etablissement = etablissementRepository.findById(idEtablissement)
                .orElseThrow(() -> ApiException.notFound("Etablissement introuvable"));
        validerHoraires(request.heureOuverture(), request.heureFermeture());
        String nom = request.nom().trim();
        String prefixe = request.prefixeTicket().trim().toUpperCase();
        if (serviceRepository.existsByEtablissementIdEtablissementAndNomIgnoreCase(idEtablissement, nom)) {
            throw ApiException.conflict("Un service portant ce nom existe deja");
        }
        if (serviceRepository.existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCase(
                idEtablissement, prefixe)) {
            throw ApiException.conflict("Ce prefixe de ticket est deja utilise");
        }
        Service service = new Service();
        service.setNom(nom);
        service.setDescription(request.description());
        service.setEtablissement(etablissement);
        service.setDureeMoyenne(request.dureeMoyenne());
        service.setHeureOuverture(request.heureOuverture());
        service.setHeureFermeture(request.heureFermeture());
        service.setPrefixeTicket(prefixe);
        service.setStatut(request.statut() == null || request.statut());
        return catalogueService.toDto(serviceRepository.save(service));
    }

    @Transactional
    public CatalogueDtos.ServiceDto modifierService(
            Integer idService, UserPrincipal principal, AdminDtos.UpdateServiceRequest request) {
        authorizationService.requireManager(principal);
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Service service = serviceRepository.findByIdForUpdate(idService)
                .orElseThrow(() -> ApiException.notFound("Service introuvable"));
        if (!service.getEtablissement().getIdEtablissement().equals(idEtablissement)) {
            throw ApiException.forbidden("Ce service n'appartient pas a votre etablissement");
        }
        if (request.nom() != null && !request.nom().isBlank()) {
            String nom = request.nom().trim();
            if (serviceRepository.existsByEtablissementIdEtablissementAndNomIgnoreCaseAndIdServiceNot(
                    idEtablissement, nom, idService)) {
                throw ApiException.conflict("Un service portant ce nom existe deja");
            }
            service.setNom(nom);
        }
        if (request.description() != null) {
            service.setDescription(request.description());
        }
        if (request.dureeMoyenne() != null) {
            if (request.dureeMoyenne() <= 0) {
                throw ApiException.badRequest("La duree moyenne doit etre positive");
            }
            service.setDureeMoyenne(request.dureeMoyenne());
        }
        LocalTime ouverture = request.heureOuverture() == null
                ? service.getHeureOuverture() : request.heureOuverture();
        LocalTime fermeture = request.heureFermeture() == null
                ? service.getHeureFermeture() : request.heureFermeture();
        validerHoraires(ouverture, fermeture);
        service.setHeureOuverture(ouverture);
        service.setHeureFermeture(fermeture);
        if (request.prefixeTicket() != null && !request.prefixeTicket().isBlank()) {
            String prefixe = request.prefixeTicket().trim().toUpperCase();
            if (serviceRepository.existsByEtablissementIdEtablissementAndPrefixeTicketIgnoreCaseAndIdServiceNot(
                    idEtablissement, prefixe, idService)) {
                throw ApiException.conflict("Ce prefixe de ticket est deja utilise");
            }
            service.setPrefixeTicket(prefixe);
        }
        if (request.statut() != null) {
            service.setStatut(request.statut());
        }
        return catalogueService.toDto(serviceRepository.save(service));
    }

    @Transactional
    public CatalogueDtos.ServiceDto desactiverService(Integer idService, UserPrincipal principal) {
        authorizationService.requireManager(principal);
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Service service = serviceRepository.findByIdForUpdate(idService)
                .orElseThrow(() -> ApiException.notFound("Service introuvable"));
        if (!service.getEtablissement().getIdEtablissement().equals(idEtablissement)) {
            throw ApiException.forbidden("Ce service n'appartient pas a votre etablissement");
        }
        service.setStatut(false);
        return catalogueService.toDto(serviceRepository.save(service));
    }

    @Transactional
    public AuthDtos.UserDto creerResponsable(UserPrincipal principal, AdminDtos.ResponsableRequest request) {
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Etablissement etablissement = etablissementRepository.findById(idEtablissement)
                .orElseThrow(() -> ApiException.notFound("Etablissement introuvable"));
        String email = request.email().trim().toLowerCase();
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Un compte existe deja avec cet email");
        }
        Role role = roleRepository.findByNom(Statuts.ROLE_RESPONSABLE)
                .orElseGet(() -> {
                    Role created = new Role();
                    created.setNom(Statuts.ROLE_RESPONSABLE);
                    return roleRepository.save(created);
                });
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom().trim());
        utilisateur.setPrenom(request.prenom().trim());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(request.telephone());
        utilisateur.setAdresse(request.adresse());
        utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));
        utilisateur.setRole(role);
        utilisateur.setEtablissement(etablissement);
        utilisateur.setStatut(true);
        utilisateur.setDateCreation(OffsetDateTime.now(clock));
        return AuthService.toDto(utilisateurRepository.save(utilisateur));
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.UserDto> responsables(UserPrincipal principal) {
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        return utilisateurRepository
                .findByEtablissementIdEtablissementAndRoleNomOrderByNomAsc(
                        idEtablissement, Statuts.ROLE_RESPONSABLE)
                .stream()
                .map(AuthService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.AffectationDto> affectations(UserPrincipal principal) {
        authorizationService.requireStaff(principal);
        List<Affectation> affectations;
        if (principal.isManager()) {
            Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
            affectations = affectationRepository
                    .findByServiceEtablissementIdEtablissementOrderByResponsableNomAsc(idEtablissement);
        } else {
            affectations = affectationRepository
                    .findByResponsableIdUtilisateurAndStatutTrue(principal.getId());
        }
        return affectations.stream().map(this::toDto).toList();
    }

    @Transactional
    public AdminDtos.AffectationDto affecter(UserPrincipal principal, AdminDtos.AffectationRequest request) {
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Utilisateur responsable = utilisateurRepository.findById(request.idResponsable())
                .orElseThrow(() -> ApiException.notFound("Responsable introuvable"));
        if (responsable.getRole() == null
                || !Statuts.ROLE_RESPONSABLE.equals(responsable.getRole().getNom())) {
            throw ApiException.badRequest("L'utilisateur n'est pas un responsable");
        }
        if (responsable.getEtablissement() == null
                || !idEtablissement.equals(responsable.getEtablissement().getIdEtablissement())) {
            throw ApiException.forbidden("Ce responsable n'appartient pas a votre etablissement");
        }
        Service service = serviceRepository.findById(request.idService())
                .orElseThrow(() -> ApiException.notFound("Service introuvable"));
        if (!idEtablissement.equals(service.getEtablissement().getIdEtablissement())) {
            throw ApiException.forbidden("Ce service n'appartient pas a votre etablissement");
        }
        Affectation affectation = affectationRepository
                .findByResponsableIdUtilisateurAndServiceIdService(
                        request.idResponsable(), request.idService())
                .orElseGet(() -> {
                    Affectation created = new Affectation();
                    created.setResponsable(responsable);
                    created.setService(service);
                    created.setDateAffectation(OffsetDateTime.now(clock));
                    return created;
                });
        affectation.setStatut(true);
        return toDto(affectationRepository.save(affectation));
    }

    @Transactional
    public AdminDtos.AffectationDto desactiverAffectation(Integer idAffectation, UserPrincipal principal) {
        Integer idEtablissement = authorizationService.requireManagerEstablishment(principal);
        Affectation affectation = affectationRepository.findById(idAffectation)
                .orElseThrow(() -> ApiException.notFound("Affectation introuvable"));
        if (!idEtablissement.equals(
                affectation.getService().getEtablissement().getIdEtablissement())) {
            throw ApiException.forbidden("Cette affectation n'appartient pas a votre etablissement");
        }
        affectation.setStatut(false);
        return toDto(affectationRepository.save(affectation));
    }

    @Transactional(readOnly = true)
    public CatalogueDtos.FileInfoDto file(UserPrincipal principal, Integer idFile) {
        FileAttente file = fileAttenteRepository.findById(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));
        authorizationService.requireCanManageFile(principal, file);
        return estimationService.fileInfo(file, OffsetDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public AdminDtos.FileTicketsDto ticketsDuJour(UserPrincipal principal, Integer idService) {
        Service service = serviceRepository.findById(idService)
                .orElseThrow(() -> ApiException.notFound("Service introuvable"));
        authorizationService.requireCanManageService(principal, service);
        FileAttente file = fileAttenteRepository
                .findByServiceIdServiceAndDateFile(idService, LocalDate.now(clock))
                .orElseThrow(() -> ApiException.notFound("Aucune file pour ce service aujourd'hui"));
        return tickets(principal, file.getIdFile());
    }

    @Transactional(readOnly = true)
    public AdminDtos.FileTicketsDto tickets(UserPrincipal principal, Integer idFile) {
        FileAttente file = fileAttenteRepository.findById(idFile)
                .orElseThrow(() -> ApiException.notFound("File introuvable"));
        authorizationService.requireCanManageFile(principal, file);
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<TicketDtos.TicketSuiviDto> tickets = ticketRepository
                .findByFileAttenteIdFileOrderByOrdrePassageAsc(idFile)
                .stream()
                .map(t -> estimationService.toSuivi(t, now))
                .toList();
        return new AdminDtos.FileTicketsDto(estimationService.fileInfo(file, now), tickets);
    }

    @Transactional(readOnly = true)
    public List<TicketDtos.HistoriqueDto> historique(
            UserPrincipal principal, Integer idService, Integer idTicket, String action,
            OffsetDateTime from, OffsetDateTime to) {
        authorizationService.requireStaff(principal);
        List<Integer> accessibles = authorizationService.accessibleServiceIds(principal);
        if (accessibles.isEmpty()) {
            return List.of();
        }
        if (idService != null && !accessibles.contains(idService)) {
            throw ApiException.forbidden("Vous ne pouvez pas consulter ce service");
        }
        Integer serviceFiltre = idService == null ? 0 : idService;
        Integer ticketFiltre = idTicket == null ? 0 : idTicket;
        String actionFiltre = action == null || action.isBlank() ? "" : action.trim();
        OffsetDateTime debut = from == null ? EPOCH : from;
        OffsetDateTime fin = to == null ? OffsetDateTime.now(clock).plusYears(100) : to;
        return historiqueRepository.search(
                        accessibles, serviceFiltre, ticketFiltre, actionFiltre, debut, fin)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketDtos.StatistiquesDto statistiques(
            UserPrincipal principal, Integer idService, OffsetDateTime from, OffsetDateTime to) {
        authorizationService.requireStaff(principal);
        List<Integer> accessibles = authorizationService.accessibleServiceIds(principal);
        if (idService != null) {
            if (!accessibles.contains(idService)) {
                throw ApiException.forbidden("Vous ne pouvez pas consulter ce service");
            }
            accessibles = List.of(idService);
        }
        if (accessibles.isEmpty()) {
            return new TicketDtos.StatistiquesDto(0, 0, 0, 0, 0, 0, 0, 0, null, null);
        }
        OffsetDateTime debut = from == null ? EPOCH : from;
        OffsetDateTime fin = to == null ? OffsetDateTime.now(clock).plusYears(100) : to;
        List<Ticket> tickets = ticketRepository.findForStats(accessibles, debut, fin);
        long enAttente = tickets.stream()
                .filter(t -> Statuts.TICKET_EN_ATTENTE.equals(t.getStatut())).count();
        long appele = tickets.stream()
                .filter(t -> Statuts.TICKET_APPELE.equals(t.getStatut())).count();
        long enCours = tickets.stream()
                .filter(t -> Statuts.TICKET_EN_COURS.equals(t.getStatut())).count();
        long termine = tickets.stream()
                .filter(t -> Statuts.TICKET_TERMINE.equals(t.getStatut())).count();
        long expire = tickets.stream()
                .filter(t -> Statuts.TICKET_EXPIRE.equals(t.getStatut())).count();
        long annule = tickets.stream()
                .filter(t -> Statuts.TICKET_ANNULE.equals(t.getStatut())).count();
        long reporte = tickets.stream()
                .filter(t -> t.getNombreReports() != null && t.getNombreReports() > 0).count();
        Double attenteMoyenne = moyenne(tickets, true);
        Double serviceMoyen = moyenne(tickets, false);
        return new TicketDtos.StatistiquesDto(
                tickets.size(), enAttente, appele, enCours, termine, expire, annule, reporte,
                attenteMoyenne, serviceMoyen);
    }

    private Double moyenne(List<Ticket> tickets, boolean attente) {
        List<Long> minutes = tickets.stream()
                .map(t -> {
                    if (attente) {
                        if (t.getDateCreation() == null || t.getHeureDebut() == null) {
                            return null;
                        }
                        return Math.max(0, Duration.between(t.getDateCreation(), t.getHeureDebut()).toMinutes());
                    }
                    if (t.getHeureDebut() == null || t.getHeureFin() == null) {
                        return null;
                    }
                    return Math.max(0, Duration.between(t.getHeureDebut(), t.getHeureFin()).toMinutes());
                })
                .filter(v -> v != null)
                .toList();
        if (minutes.isEmpty()) {
            return null;
        }
        double value = minutes.stream().mapToLong(Long::longValue).average().orElse(0);
        return Math.round(value * 100.0) / 100.0;
    }

    private void validerHoraires(LocalTime ouverture, LocalTime fermeture) {
        if (ouverture == null || fermeture == null || !fermeture.isAfter(ouverture)) {
            throw ApiException.badRequest("L'heure de fermeture doit etre posterieure a l'ouverture");
        }
    }

    private AdminDtos.AffectationDto toDto(Affectation affectation) {
        Utilisateur responsable = affectation.getResponsable();
        Service service = affectation.getService();
        return new AdminDtos.AffectationDto(
                affectation.getIdAffectation(),
                responsable.getIdUtilisateur(),
                responsable.getPrenom() + " " + responsable.getNom(),
                responsable.getEmail(),
                service.getIdService(),
                service.getNom(),
                affectation.getStatut(),
                affectation.getDateAffectation()
        );
    }

    private TicketDtos.HistoriqueDto toDto(Historique historique) {
        Ticket ticket = historique.getTicket();
        return new TicketDtos.HistoriqueDto(
                historique.getIdHistorique(),
                ticket.getIdTicket(),
                ticket.getNumero(),
                historique.getUtilisateur() == null ? null : historique.getUtilisateur().getIdUtilisateur(),
                historique.getAncienStatut(),
                historique.getNouveauStatut(),
                historique.getAction(),
                historique.getDateAction()
        );
    }
}
