
import { ref } from 'vue';

import { utilisateurs } from '../mocks/utilisateurs';

import type {
  Utilisateur,
  CompteFictif,
  Inscription
} from '../types/utilisateur';

const comptes: CompteFictif[] = [...utilisateurs];

export const utilisateurConnecte =
  ref<Utilisateur | null>(null);

export const authService = {

  connexion(email: string, password: string): Utilisateur {

    const compte = comptes.find(
      u =>
        u.email.toLowerCase() === email.trim().toLowerCase() &&
        u.password === password
    );

    if (!compte) {
      throw new Error('Email ou mot de passe incorrect.');
    }

    const { password: _, ...utilisateur } = compte;

    utilisateurConnecte.value = utilisateur;

    return utilisateur;

  },

  inscription(data: Inscription): void {

    const existe = comptes.some(
      u => u.email.toLowerCase() ===
        data.email.trim().toLowerCase()
    );

    if (existe) {
      throw new Error('Cette adresse e-mail est déjà utilisée.');
    }

    const nouveauCompte: CompteFictif = {

      id: Math.max(0, ...comptes.map(u => u.id)) + 1,

      nom: data.nom.trim(),
      prenom: data.prenom.trim(),
      email: data.email.trim().toLowerCase(),
      telephone: data.telephone.trim(),
      password: data.password,

      role: 'CLIENT',
      id_etablissement: null

    };

    comptes.push(nouveauCompte);

  },

  deconnexion(): void {

    utilisateurConnecte.value = null;

  },

  getUtilisateur(): Utilisateur | null {

    return utilisateurConnecte.value;

  },

  estConnecte(): boolean {

    return utilisateurConnecte.value !== null;

  }

};
