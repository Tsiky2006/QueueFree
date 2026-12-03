
import { ref, reactive } from 'vue';

import type {
  Utilisateur,
  CompteFictif,
  Inscription
} from '../types/utilisateur';

import { utilisateurs } from '../mocks/utilisateurs';

const comptes = reactive<CompteFictif[]>(
  utilisateurs.map(u => ({ ...u }))
);

export const utilisateurConnecte =
  ref<Utilisateur | null>(null);

function sansMotDePasse(compte: CompteFictif): Utilisateur {

  const { password, ...utilisateur } = compte;

  return utilisateur;
}

function getManager(): Utilisateur {

  const utilisateur = utilisateurConnecte.value;

  if (
    !utilisateur ||
    utilisateur.role !== 'MANAGER' ||
    utilisateur.id_etablissement === null
  ) {
    throw new Error('Accès non autorisé.');
  }

  return utilisateur;
}

function verifierEmail(email: string, id?: number): void {

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    throw new Error('Adresse email invalide.');
  }

  const existe = comptes.some(u =>
    u.email.toLowerCase() === email.toLowerCase() &&
    u.id !== id
  );

  if (existe) {
    throw new Error(
      'Cette adresse email est déjà utilisée.'
    );
  }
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

  // INSCRIPTION CLIENT

  inscription(data: Inscription): Utilisateur {

    const email = data.email.trim().toLowerCase();

    verifierEmail(email);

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
      throw new Error('Tous les champs sont obligatoires.');
    }

    verifierEmail(email, compte.id);

    compte.nom = nom;
    compte.prenom = prenom;
    compte.email = email;
    compte.telephone = telephone;

    utilisateurConnecte.value = sansMotDePasse(compte);

    return utilisateurConnecte.value;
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
      throw new Error('Ancien mot de passe incorrect.');
    }

    if (nouveauPassword.length < 8) {
      throw new Error(
        'Le mot de passe doit contenir au moins 8 caractères.'
      );
    }

    if (ancienPassword === nouveauPassword) {
      throw new Error(
        'Choisissez un mot de passe différent.'
      );
    }

    compte.password = nouveauPassword;
  },

  // LISTE DES RESPONSABLES DU MANAGER

  getResponsables(): Utilisateur[] {

    const manager = getManager();

    return comptes
      .filter(u =>
        u.role === 'RESPONSABLE' &&
        u.id_etablissement === manager.id_etablissement
      )
      .map(sansMotDePasse);
  },

  // CREATION D'UN RESPONSABLE

  ajouterResponsable(data: Inscription): Utilisateur {

    const manager = getManager();

    const nom = data.nom.trim();
    const prenom = data.prenom.trim();
    const email = data.email.trim().toLowerCase();
    const telephone = data.telephone.trim();

    if (!nom || !prenom || !email || !telephone) {
      throw new Error('Tous les champs sont obligatoires.');
    }

    verifierEmail(email);

    if (data.password.length < 8) {
      throw new Error(
        'Le mot de passe doit contenir au moins 8 caractères.'
      );
    }

    const responsable: CompteFictif = {

      id: Math.max(
        0,
        ...comptes.map(u => u.id)
      ) + 1,

      nom,
      prenom,
      email,
      telephone,

      password: data.password,

      role: 'RESPONSABLE',

      id_etablissement: manager.id_etablissement

    };

    comptes.push(responsable);

    return sansMotDePasse(responsable);
  },

  // MODIFICATION D'UN RESPONSABLE

  modifierResponsable(
    id: number,
    data: {
      nom: string;
      prenom: string;
      email: string;
      telephone: string;
    }
  ): void {

    const manager = getManager();

    const compte = comptes.find(u =>
      u.id === id &&
      u.role === 'RESPONSABLE' &&
      u.id_etablissement === manager.id_etablissement
    );

    if (!compte) {
      throw new Error('Responsable introuvable.');
    }

    const nom = data.nom.trim();
    const prenom = data.prenom.trim();
    const email = data.email.trim().toLowerCase();
    const telephone = data.telephone.trim();

    if (!nom || !prenom || !email || !telephone) {
      throw new Error('Tous les champs sont obligatoires.');
    }

    verifierEmail(email, id);

    compte.nom = nom;
    compte.prenom = prenom;
    compte.email = email;
    compte.telephone = telephone;
  }

};
