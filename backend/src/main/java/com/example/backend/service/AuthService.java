package com.example.backend.service;

import com.example.backend.dto.AuthDtos;
import com.example.backend.model.Role;
import com.example.backend.model.Utilisateur;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UtilisateurRepository;
import com.example.backend.security.JwtService;
import com.example.backend.web.ApiException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

@Service
public class AuthService {
    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            Clock clock) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.clock = clock;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (utilisateurRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Un compte existe deja avec cet email");
        }
        Role role = roleRepository.findByNom(Statuts.ROLE_CLIENT)
                .orElseGet(() -> {
                    Role created = new Role();
                    created.setNom(Statuts.ROLE_CLIENT);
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
        utilisateur.setStatut(true);
        utilisateur.setDateCreation(OffsetDateTime.now(clock));
        utilisateur = utilisateurRepository.save(utilisateur);
        return response(utilisateur);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Identifiants invalides"));
        if (!Boolean.TRUE.equals(utilisateur.getStatut())) {
            throw ApiException.forbidden("Compte desactive");
        }
        if (!passwordEncoder.matches(request.motDePasse(), utilisateur.getMotDePasse())) {
            throw ApiException.unauthorized("Identifiants invalides");
        }
        return response(utilisateur);
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserDto currentUser(Integer id) {
        Utilisateur utilisateur = get(id);
        return toDto(utilisateur);
    }

    @Transactional
    public AuthDtos.UserDto updateProfile(Integer id, AuthDtos.UpdateProfileRequest request) {
        Utilisateur utilisateur = get(id);
        if (request.nom() != null && !request.nom().isBlank()) {
            utilisateur.setNom(request.nom().trim());
        }
        if (request.prenom() != null && !request.prenom().isBlank()) {
            utilisateur.setPrenom(request.prenom().trim());
        }
        if (request.telephone() != null) {
            utilisateur.setTelephone(request.telephone());
        }
        if (request.adresse() != null) {
            utilisateur.setAdresse(request.adresse());
        }
        if (request.photo() != null) {
            utilisateur.setPhoto(request.photo());
        }
        return toDto(utilisateurRepository.save(utilisateur));
    }

    @Transactional(readOnly = true)
    public Utilisateur get(Integer id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
    }

    private AuthDtos.AuthResponse response(Utilisateur utilisateur) {
        return new AuthDtos.AuthResponse(
                jwtService.generate(utilisateur),
                "Bearer",
                jwtService.getExpirationSeconds(),
                toDto(utilisateur)
        );
    }

    public static AuthDtos.UserDto toDto(Utilisateur utilisateur) {
        return new AuthDtos.UserDto(
                utilisateur.getIdUtilisateur(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                utilisateur.getEmail(),
                utilisateur.getTelephone(),
                utilisateur.getAdresse(),
                utilisateur.getPhoto(),
                utilisateur.getRole() == null ? null : utilisateur.getRole().getNom(),
                utilisateur.getEtablissement() == null
                        ? null : utilisateur.getEtablissement().getIdEtablissement(),
                utilisateur.getEtablissement() == null
                        ? null : utilisateur.getEtablissement().getNom(),
                utilisateur.getStatut(),
                utilisateur.getDateCreation()
        );
    }
}
