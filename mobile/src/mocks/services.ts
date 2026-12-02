
import type { Service } from '../types/service';

import { etablissements } from './etablissements';

type ModeleService = Omit<
  Service,
  'id' | 'id_etablissement'
>;

const modeles: Record<number, ModeleService[]> = {

  // BANQUES

  1: [
    {
      nom: "Retrait d'argent",
      description: 'Retrait au guichet bancaire',
      duree_moyenne: 5,
      nombre_en_attente: 5,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: "Dépôt d'argent",
      description: 'Dépôt sur un compte bancaire',
      duree_moyenne: 5,
      nombre_en_attente: 3,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: 'Ouverture de compte',
      description: "Création d'un compte bancaire",
      duree_moyenne: 15,
      nombre_en_attente: 2,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: 'Service clientèle',
      description: 'Informations et assistance',
      duree_moyenne: 10,
      nombre_en_attente: 0,
      temps_restant_service: 0,
      file_ouverte: false
    }
  ],

  // HOPITAUX

  2: [
    {
      nom: 'Consultation générale',
      description: 'Consultation médicale non urgente',
      duree_moyenne: 15,
      nombre_en_attente: 4,
      temps_restant_service: 5,
      file_ouverte: true
    },
    {
      nom: 'Laboratoire',
      description: 'Analyses médicales',
      duree_moyenne: 10,
      nombre_en_attente: 3,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: 'Accueil administratif',
      description: 'Inscription et renseignements',
      duree_moyenne: 5,
      nombre_en_attente: 2,
      temps_restant_service: 0,
      file_ouverte: true
    }
  ],

  // DENTISTES

  3: [
    {
      nom: 'Consultation dentaire',
      description: 'Consultation et diagnostic',
      duree_moyenne: 20,
      nombre_en_attente: 2,
      temps_restant_service: 5,
      file_ouverte: true
    },
    {
      nom: 'Soins dentaires',
      description: 'Soins dentaires non urgents',
      duree_moyenne: 30,
      nombre_en_attente: 1,
      temps_restant_service: 0,
      file_ouverte: true
    }
  ],

  // ADMINISTRATIONS

  4: [
    {
      nom: 'Demande de documents',
      description: 'Certificats et documents administratifs',
      duree_moyenne: 10,
      nombre_en_attente: 6,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: 'Dépôt de dossier',
      description: 'Dépôt de dossiers administratifs',
      duree_moyenne: 5,
      nombre_en_attente: 3,
      temps_restant_service: 0,
      file_ouverte: true
    },
    {
      nom: 'Renseignements',
      description: 'Informations administratives',
      duree_moyenne: 5,
      nombre_en_attente: 2,
      temps_restant_service: 0,
      file_ouverte: true
    }
  ]

};

export const services: Service[] =
  etablissements.flatMap(etablissement => {

    const liste =
      modeles[etablissement.id_categorie] ?? [];

    return liste.map((service, index) => ({
      ...service,

      id: etablissement.id * 100 + index + 1,

      id_etablissement: etablissement.id,

      file_ouverte:
        etablissement.est_ouvert &&
        service.file_ouverte
    }));

  });
