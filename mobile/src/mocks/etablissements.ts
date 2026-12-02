
import type { Etablissement } from '../types/etablissement';

export const etablissements: Etablissement[] = [

  // BANQUES

  {
    id: 1,
    nom: 'Banque Horizon',
    description: 'Services bancaires et opérations courantes',
    adresse: 'Analakely, Antananarivo',
    id_categorie: 1,
    id_lieu: 1,
    est_ouvert: true
  },
  {
    id: 2,
    nom: 'Banque Nova',
    description: 'Services financiers et gestion de comptes',
    adresse: 'Analakely, Antananarivo',
    id_categorie: 1,
    id_lieu: 1,
    est_ouvert: true
  },
  {
    id: 3,
    nom: 'Banque Horizon',
    description: 'Retraits, dépôts et services bancaires',
    adresse: 'Anosy, Antananarivo',
    id_categorie: 1,
    id_lieu: 2,
    est_ouvert: true
  },
  {
    id: 4,
    nom: 'Banque Horizon',
    description: 'Services bancaires aux particuliers',
    adresse: 'Centre-ville, Antsirabe',
    id_categorie: 1,
    id_lieu: 6,
    est_ouvert: true
  },
  {
    id: 5,
    nom: 'Banque Nova',
    description: 'Opérations bancaires et assistance',
    adresse: 'Centre-ville, Antsirabe',
    id_categorie: 1,
    id_lieu: 6,
    est_ouvert: false
  },

  // HOPITAUX

  {
    id: 6,
    nom: 'Centre médical Horizon',
    description: 'Consultations médicales non urgentes',
    adresse: 'Analakely, Antananarivo',
    id_categorie: 2,
    id_lieu: 1,
    est_ouvert: true
  },
  {
    id: 7,
    nom: 'Clinique Santé Plus',
    description: 'Consultations et examens médicaux',
    adresse: 'Anosy, Antananarivo',
    id_categorie: 2,
    id_lieu: 2,
    est_ouvert: true
  },
  {
    id: 8,
    nom: 'Centre médical Nova',
    description: 'Consultations médicales non urgentes',
    adresse: 'Centre-ville, Antsirabe',
    id_categorie: 2,
    id_lieu: 6,
    est_ouvert: true
  },

  // DENTISTES

  {
    id: 9,
    nom: 'Cabinet Dentaire Sourire',
    description: 'Consultations et soins dentaires',
    adresse: 'Analakely, Antananarivo',
    id_categorie: 3,
    id_lieu: 1,
    est_ouvert: true
  },
  {
    id: 10,
    nom: 'Dental Plus',
    description: 'Soins et consultations dentaires',
    adresse: 'Ankorondrano, Antananarivo',
    id_categorie: 3,
    id_lieu: 4,
    est_ouvert: true
  },

  // ADMINISTRATIONS

  {
    id: 11,
    nom: 'Centre administratif Horizon',
    description: 'Demandes de documents administratifs',
    adresse: 'Analakely, Antananarivo',
    id_categorie: 4,
    id_lieu: 1,
    est_ouvert: true
  },
  {
    id: 12,
    nom: 'Bureau administratif Nova',
    description: 'Services administratifs aux citoyens',
    adresse: 'Centre-ville, Antsirabe',
    id_categorie: 4,
    id_lieu: 6,
    est_ouvert: true
  }

];
