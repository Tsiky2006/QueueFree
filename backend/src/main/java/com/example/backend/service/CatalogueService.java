
package com.example.backend.service;

import com.example.backend.dto.CatalogueDtos;
import com.example.backend.model.Categorie;
import com.example.backend.model.Etablissement;
import com.example.backend.model.FileAttente;
import com.example.backend.model.Lieu;
import com.example.backend.model.Service;

import com.example.backend.repository.CategorieRepository;
import com.example.backend.repository.FirestoreCategorieRepository;
import com.example.backend.repository.EtablissementRepository;
import com.example.backend.repository.FileAttenteRepository;
import com.example.backend.repository.LieuRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.TicketRepository;

import com.example.backend.web.ApiException;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
public class CatalogueService {

    private final CategorieRepository categorieRepository;
    private final FirestoreCategorieRepository firestoreCategorieRepository;
    private final LieuRepository lieuRepository;
    private final EtablissementRepository etablissementRepository;
    private final ServiceRepository serviceRepository;
    private final FileAttenteRepository fileAttenteRepository;
    private final TicketRepository ticketRepository;
    private final EstimationService estimationService;
    private final Clock clock;

    public CatalogueService(
            CategorieRepository categorieRepository,
            FirestoreCategorieRepository firestoreCategorieRepository,
            LieuRepository lieuRepository,
            EtablissementRepository etablissementRepository,
            ServiceRepository serviceRepository,
            FileAttenteRepository fileAttenteRepository,
            TicketRepository ticketRepository,
            EstimationService estimationService,
            Clock clock) {

        this.categorieRepository = categorieRepository;
        this.firestoreCategorieRepository = firestoreCategorieRepository;
        this.lieuRepository = lieuRepository;
        this.etablissementRepository = etablissementRepository;
        this.serviceRepository = serviceRepository;
        this.fileAttenteRepository = fileAttenteRepository;
        this.ticketRepository = ticketRepository;
        this.estimationService = estimationService;
        this.clock = clock;
    }

    // ==========================================
    // 1. CATEGORIES - FIRESTORE
    // ==========================================

    public List<CatalogueDtos.CategorieDto> categories() {

        return firestoreCategorieRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ==========================================
    // 2. LIEUX
    // ==========================================

    @Transactional(readOnly = true)
    public List<CatalogueDtos.LieuDto> lieux(
            String ville, String quartier) {

        List<Lieu> lieux;

        if (ville != null && !ville.isBlank()) {

            lieux = lieuRepository
                    .findByVilleIgnoreCaseOrderByQuartierAsc(
                            ville.trim());

        } else {

            lieux = lieuRepository.findAll(
                    Sort.by("ville")
                            .and(Sort.by("quartier")));
        }

        return lieux.stream()
                .filter(l -> quartier == null
                        || quartier.isBlank()
                        || l.getQuartier()
                            .equalsIgnoreCase(quartier.trim()))
                .map(this::toDto)
                .toList();
    }

    // ==========================================
    // 3. VILLES
    // ==========================================

    @Transactional(readOnly = true)
    public List<String> villes() {

        return lieuRepository.findVilles();
    }

    // ==========================================
    // 4. QUARTIERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<String> quartiers(String ville) {

        return lieuRepository.findQuartiers(
                ville == null || ville.isBlank()
                        ? ""
                        : ville.trim());
    }

    // ==========================================
    // 5. ETABLISSEMENTS
    // ==========================================

    @Transactional(readOnly = true)
    public List<CatalogueDtos.EtablissementDto> etablissements(
            Integer categorieId,
            String categorie,
            String ville,
            String quartier,
            String recherche,
            Boolean statut) {

        Specification<Etablissement> specification =
                (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (categorieId != null) {

                predicates.add(
                    cb.equal(
                        root.get("categorie")
                            .get("idCategorie"),
                        categorieId
                    )
                );
            }

            if (categorie != null && !categorie.isBlank()) {

                predicates.add(
                    cb.equal(
                        cb.lower(
                            root.get("categorie").get("nom")
                        ),
                        categorie.trim().toLowerCase()
                    )
                );
            }

            if (ville != null && !ville.isBlank()) {

                predicates.add(
                    cb.equal(
                        cb.lower(
                            root.get("lieu").get("ville")
                        ),
                        ville.trim().toLowerCase()
                    )
                );
            }

            if (quartier != null && !quartier.isBlank()) {

                predicates.add(
                    cb.equal(
                        cb.lower(
                            root.get("lieu").get("quartier")
                        ),
                        quartier.trim().toLowerCase()
                    )
                );
            }

            if (recherche != null && !recherche.isBlank()) {

                String pattern =
                        "%" + recherche.trim().toLowerCase() + "%";

                predicates.add(
                    cb.or(
                        cb.like(
                            cb.lower(root.get("nom")),
                            pattern
                        ),
                        cb.like(
                            cb.lower(root.get("adresse")),
                            pattern
                        ),
                        cb.like(
                            cb.lower(root.get("description")),
                            pattern
                        )
                    )
                );
            }

            if (statut != null) {

                predicates.add(
                    cb.equal(root.get("statut"), statut)
                );
            }

            return cb.and(
                    predicates.toArray(new Predicate[0]));
        };

        return etablissementRepository
                .findAll(specification, Sort.by("nom"))
                .stream()
                .map(e -> toDto(e, false))
                .toList();
    }

    // ==========================================
    // 6. DETAIL ETABLISSEMENT
    // ==========================================

    @Transactional(readOnly = true)
    public CatalogueDtos.EtablissementDto etablissement(
            Integer id) {

        return toDto(getEtablissement(id), true);
    }

    // ==========================================
    // 7. SERVICES D'UN ETABLISSEMENT
    // ==========================================

    @Transactional(readOnly = true)
    public List<CatalogueDtos.ServiceDto> services(
            Integer idEtablissement) {

        getEtablissement(idEtablissement);

        return serviceRepository
                .findByEtablissementIdEtablissementAndStatutTrueOrderByNomAsc(
                        idEtablissement)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ==========================================
    // 8. DETAIL SERVICE
    // ==========================================

    @Transactional(readOnly = true)
    public CatalogueDtos.ServiceDto service(
            Integer idService) {

        Service service = serviceRepository
                .findById(idService)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Service introuvable"));

        return toDto(service);
    }

    // ==========================================
    // 9. FILE D'ATTENTE D'UN SERVICE
    // ==========================================

    @Transactional(readOnly = true)
    public CatalogueDtos.FileInfoDto fileForService(
            Integer idService) {

        Service service = serviceRepository
                .findById(idService)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Service introuvable"));

        FileAttente file = fileAttenteRepository
                .findByServiceIdServiceAndDateFile(
                        idService,
                        LocalDate.now(clock))
                .orElseThrow(() ->
                        ApiException.notFound(
                            "Aucune file ouverte pour ce service aujourd'hui"));

        return estimationService.fileInfo(
                file,
                OffsetDateTime.now(clock));
    }

    // ==========================================
    // 10. DETAIL FILE D'ATTENTE
    // ==========================================

    @Transactional(readOnly = true)
    public CatalogueDtos.FileInfoDto file(Integer idFile) {

        FileAttente file = fileAttenteRepository
                .findById(idFile)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "File introuvable"));

        return estimationService.fileInfo(
                file,
                OffsetDateTime.now(clock));
    }

    // ==========================================
    // 11. RECUPERER UN ETABLISSEMENT
    // ==========================================

    @Transactional(readOnly = true)
    public Etablissement getEtablissement(Integer id) {

        return etablissementRepository
                .findById(id)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Etablissement introuvable"));
    }

    // ==========================================
    // 12. RECUPERER UN SERVICE
    // ==========================================

    @Transactional(readOnly = true)
    public Service getService(Integer id) {

        return serviceRepository
                .findById(id)
                .orElseThrow(() ->
                        ApiException.notFound(
                                "Service introuvable"));
    }

    // ==========================================
    // 13. CONVERSION CATEGORIE VERS DTO
    // ==========================================

    public CatalogueDtos.CategorieDto toDto(
            Categorie categorie) {

        return new CatalogueDtos.CategorieDto(
                categorie.getIdCategorie(),
                categorie.getNom(),
                categorie.getDescription(),
                categorie.getIcone()
        );
    }

    // ==========================================
    // 14. CONVERSION LIEU VERS DTO
    // ==========================================

    public CatalogueDtos.LieuDto toDto(Lieu lieu) {

        return new CatalogueDtos.LieuDto(
                lieu.getIdLieu(),
                lieu.getVille(),
                lieu.getQuartier()
        );
    }

    // ==========================================
    // 15. CONVERSION ETABLISSEMENT VERS DTO
    // ==========================================

    public CatalogueDtos.EtablissementDto toDto(
            Etablissement etablissement,
            boolean withServices) {

        List<CatalogueDtos.ServiceDto> services =
                withServices

                ? serviceRepository
                    .findByEtablissementIdEtablissementAndStatutTrueOrderByNomAsc(
                        etablissement.getIdEtablissement())
                    .stream()
                    .map(this::toDto)
                    .toList()

                : null;

        return new CatalogueDtos.EtablissementDto(
                etablissement.getIdEtablissement(),
                etablissement.getNom(),
                etablissement.getDescription(),
                etablissement.getAdresse(),
                etablissement.getTelephone(),
                etablissement.getLogo(),

                etablissement.getCategorie() == null
                        ? null
                        : toDto(etablissement.getCategorie()),

                etablissement.getLieu() == null
                        ? null
                        : toDto(etablissement.getLieu()),

                etablissement.getHeureOuverture(),
                etablissement.getHeureFermeture(),
                etablissement.getStatut(),
                services
        );
    }

    // ==========================================
    // 16. CONVERSION SERVICE VERS DTO
    // ==========================================

    public CatalogueDtos.ServiceDto toDto(Service service) {

        Optional<FileAttente> file =
                fileAttenteRepository
                    .findByServiceIdServiceAndDateFile(
                        service.getIdService(),
                        LocalDate.now(clock));

        long enAttente = file
                .map(f ->
                    ticketRepository
                        .countByFileAttenteIdFileAndStatutIn(
                            f.getIdFile(),
                            List.of(Statuts.TICKET_EN_ATTENTE)))
                .orElse(0L);

        return new CatalogueDtos.ServiceDto(
                service.getIdService(),
                service.getNom(),
                service.getDescription(),
                service.getEtablissement()
                        .getIdEtablissement(),
                service.getDureeMoyenne(),
                service.getHeureOuverture(),
                service.getHeureFermeture(),
                service.getPrefixeTicket(),
                service.getStatut(),

                file.map(FileAttente::getIdFile)
                        .orElse(null),

                file.map(FileAttente::getStatut)
                        .orElse(null),

                file.map(f ->
                    Statuts.FILE_OUVERTE.equals(f.getStatut()))
                    .orElse(false),

                enAttente
        );
    }
}
