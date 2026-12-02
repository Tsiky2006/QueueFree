package com.example.backend.service;

import com.example.backend.model.Affectation;
import com.example.backend.model.FileAttente;
import com.example.backend.model.Service;
import com.example.backend.model.Ticket;
import com.example.backend.repository.AffectationRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.security.UserPrincipal;
import com.example.backend.web.ApiException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@org.springframework.stereotype.Service
public class AuthorizationService {
    private final AffectationRepository affectationRepository;
    private final ServiceRepository serviceRepository;

    public AuthorizationService(
            AffectationRepository affectationRepository,
            ServiceRepository serviceRepository) {
        this.affectationRepository = affectationRepository;
        this.serviceRepository = serviceRepository;
    }

    public void requireClient(UserPrincipal principal) {
        if (!principal.isClient()) {
            throw ApiException.forbidden("Cette operation est reservee aux clients");
        }
    }

    public void requireStaff(UserPrincipal principal) {
        if (!principal.isStaff()) {
            throw ApiException.forbidden("Cette operation est reservee au personnel");
        }
    }

    public void requireManager(UserPrincipal principal) {
        if (!principal.isManager()) {
            throw ApiException.forbidden("Cette operation est reservee au manager");
        }
    }

    public Integer requireManagerEstablishment(UserPrincipal principal) {
        requireManager(principal);
        if (principal.getIdEtablissement() == null) {
            throw ApiException.forbidden("Aucun etablissement n'est rattache a ce manager");
        }
        return principal.getIdEtablissement();
    }

    public boolean canManageService(UserPrincipal principal, Service service) {
        if (principal == null || service == null) {
            return false;
        }
        if (principal.isManager()) {
            return principal.getIdEtablissement() != null
                    && service.getEtablissement() != null
                    && principal.getIdEtablissement().equals(service.getEtablissement().getIdEtablissement());
        }
        if (principal.isResponsable()) {
            return affectationRepository.existsByResponsableIdUtilisateurAndServiceIdServiceAndStatutTrue(
                    principal.getId(), service.getIdService());
        }
        return false;
    }

    public void requireCanManageService(UserPrincipal principal, Service service) {
        requireStaff(principal);
        if (!canManageService(principal, service)) {
            throw ApiException.forbidden("Vous ne pouvez pas gerer ce service");
        }
    }

    public void requireCanManageFile(UserPrincipal principal, FileAttente file) {
        if (file == null || file.getService() == null) {
            throw ApiException.notFound("File introuvable");
        }
        requireCanManageService(principal, file.getService());
    }

    public void requireCanAccessTicket(UserPrincipal principal, Ticket ticket) {
        if (principal.isClient()) {
            if (ticket.getClient() == null
                    || !principal.getId().equals(ticket.getClient().getIdUtilisateur())) {
                throw ApiException.forbidden("Ce ticket ne vous appartient pas");
            }
            return;
        }
        requireStaff(principal);
        requireCanManageFile(principal, ticket.getFileAttente());
    }

    public void requireTicketOwner(UserPrincipal principal, Ticket ticket) {
        requireClient(principal);
        if (ticket.getClient() == null
                || !principal.getId().equals(ticket.getClient().getIdUtilisateur())) {
            throw ApiException.forbidden("Ce ticket ne vous appartient pas");
        }
    }

    @Transactional(readOnly = true)
    public List<Integer> accessibleServiceIds(UserPrincipal principal) {
        if (principal.isManager()) {
            if (principal.getIdEtablissement() == null) {
                return List.of();
            }
            return serviceRepository
                    .findByEtablissementIdEtablissementOrderByNomAsc(principal.getIdEtablissement())
                    .stream()
                    .map(Service::getIdService)
                    .toList();
        }
        if (principal.isResponsable()) {
            return affectationRepository
                    .findByResponsableIdUtilisateurAndStatutTrue(principal.getId())
                    .stream()
                    .map(Affectation::getService)
                    .filter(s -> Boolean.TRUE.equals(s.getStatut()))
                    .map(Service::getIdService)
                    .distinct()
                    .toList();
        }
        return List.of();
    }
}
