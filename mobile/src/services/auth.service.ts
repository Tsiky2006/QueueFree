
import { ref } from 'vue';

import type {
  Utilisateur,
  CompteFictif,
  Inscription
} from '../types/utilisateur';

import { utilisateurs } from '../mocks/utilisateurs';

const comptes: CompteFictif[] = utilisateurs.map(
  u => ({ ...u })
);

export const utilisateurConnecte =
  ref<Utilisateur | null>(null);

function sansMotDePasse(compte: CompteFictif): Utilisateur {
  const { password, ...utilisateur } = compte;
  return utilisateur;
}

export const authService = {

  // CONNEXION

  connexion(
    email: string,
    password: string
  ): Utilisateur {

    const compte = comptes.find(u =>
      u.email.toLowerCase() === email.trim().toLowerCase() &&
      u.password === password
    );

    if (!compte) {
      throw new Error(
        'Email ou mot de passe incorrect.'
      );
    }

    const utilisateur = sansMotDePasse(compte);

    utilisateurConnecte.value = utilisateur;

    return utilisateur;
  },

  // INSCRIPTION

  inscription(data: Inscription): Utilisateur {

    const email = data.email.trim().toLowerCase();

    const existe = comptes.some(
      u => u.email.toLowerCase() === email
    );

    if (existe) {
      throw new Error('Cette adresse email est déjà utilisée.');
    }

    const nouveauCompte: CompteFictif = {

      id: Math.max(
        0,
        ...comptes.map(u => u.id)
      ) + 1,

      nom: data.nom.trim(),
      prenom: data.prenom.trim(),
      email,
      telephone: data.telephone.trim(),
      password: data.password,
      role: 'CLIENT',
      id_etablissement: null

    };

    comptes.push(nouveauCompte);

    return sansMotDePasse(nouveauCompte);
  },

  // UTILISATEUR CONNECTE

  getUtilisateur(): Utilisateur | null {

    return utilisateurConnecte.value;
  },

  estConnecte(): boolean {

    return utilisateurConnecte.value !== null;
  },

  // DECONNEXION

  deconnexion(): void {

    utilisateurConnecte.value = null;
  },

  // MODIFICATION DU PROFIL

  modifierProfil(data: {
    nom: string;
    prenom: string;
    email: string;
    telephone: string;
  }): Utilisateur {

    const utilisateur = utilisateurConnecte.value;

    if (!utilisateur) {
      throw new Error('Vous devez être connecté.');
    }

    const compte = comptes.find(
      u => u.id === utilisateur.id
    );

    if (!compte) {
      throw new Error('Compte introuvable.');
    }

    const nom = data.nom.trim();
    const prenom = data.prenom.trim();
    const email = data.email.trim().toLowerCase();
    const telephone = data.telephone.trim();

    if (!nom || !prenom || !email || !telephone) {
      throw new Error(
        'Veuillez remplir tous les champs.'
      );
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      throw new Error('Adresse email invalide.');
    }

    const emailUtilise = comptes.some(u =>
      u.id !== compte.id &&
      u.email.toLowerCase() === email
    );

    if (emailUtilise) {
      throw new Error(
        'Cette adresse email est déjà utilisée.'
      );
    }

    compte.nom = nom;
    compte.prenom = prenom;
    compte.email = email;
    compte.telephone = telephone;

    const profil = sansMotDePasse(compte);

    utilisateurConnecte.value = profil;

    return profil;
  },

  // MODIFICATION DU MOT DE PASSE

  modifierMotDePasse(
    ancienPassword: string,
    nouveauPassword: string
  ): void {

    const utilisateur = utilisateurConnecte.value;

    if (!utilisateur) {
      throw new Error('Vous devez être connecté.');
    }

    const compte = comptes.find(
      u => u.id === utilisateur.id
    );

    if (!compte) {
      throw new Error('Compte introuvable.');
    }

    if (compte.password !== ancienPassword) {
      throw new Error(
        'Votre ancien mot de passe est incorrect.'
      );
    }

    if (nouveauPassword.length < 8) {
      throw new Error(
        'Le mot de passe doit contenir au moins 8 caractères.'
      );
    }

    if (ancienPassword === nouveauPassword) {
      throw new Error(
        'Choisissez un nouveau mot de passe différent.'
      );
    }

    compte.password = nouveauPassword;
  }

};
