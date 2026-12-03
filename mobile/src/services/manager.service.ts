
import { reactive } from 'vue';

import { authService } from './auth.service';

import {
  ticketService,
  ticketsListe
} from './ticket.service';

import { etablissements } from '../mocks/etablissements';
import { services } from '../mocks/services';
import { affectations } from '../mocks/affectations';

import type { Service } from '../types/service';

export const servicesManager = reactive(services);

function getIdEtablissement(): number {

  const utilisateur = authService.getUtilisateur();

  if (
    !utilisateur ||
    utilisateur.role !== 'MANAGER' ||
    utilisateur.id_etablissement === null
  ) {
    throw new Error('Accès non autorisé.');
  }

  return utilisateur.id_etablissement;
}

interface FormService {
  nom: string;
  description: string;
  duree_moyenne: number;
}

function verifierService(data: FormService): void {

  if (!data.nom.trim() || !data.description.trim()) {
    throw new Error('Tous les champs sont obligatoires.');
  }

  if (
    !Number.isInteger(data.duree_moyenne) ||
    data.duree_moyenne <= 0
  ) {
    throw new Error('Durée moyenne invalide.');
  }
}

export const managerService = {

  // ETABLISSEMENT

  getEtablissement() {

    return etablissements.find(
      e => e.id === getIdEtablissement()
    );
  },

  // SERVICES

  getServices(): Service[] {

    return servicesManager.filter(
      s => s.id_etablissement === getIdEtablissement()
    );
  },

  ajouterService(data: FormService): Service {

    const idEtablissement = getIdEtablissement();

    verifierService(data);

    const existe = this.getServices().some(
      s => s.nom.toLowerCase() ===
        data.nom.trim().toLowerCase()
    );

    if (existe) {
      throw new Error('Ce service existe déjà.');
    }

    const service: Service = {

      id: Math.max(
        0,
        ...servicesManager.map(s => s.id)
      ) + 1,

      id_etablissement: idEtablissement,

      nom: data.nom.trim(),

      description: data.description.trim(),

      duree_moyenne: data.duree_moyenne,

      nombre_en_attente: 0,

      temps_restant_service: 0,

      file_ouverte: false

    };

    servicesManager.push(service);

    return service;
  },

  modifierService(
    id: number,
    data: FormService
  ): void {

    const service = this.getServices().find(
      s => s.id === id
    );

    if (!service) {
      throw new Error('Service introuvable.');
    }

    verifierService(data);

    const existe = this.getServices().some(s =>
      s.id !== id &&
      s.nom.toLowerCase() ===
        data.nom.trim().toLowerCase()
    );

    if (existe) {
      throw new Error('Ce nom est déjà utilisé.');
    }

    service.nom = data.nom.trim();

    service.description = data.description.trim();

    service.duree_moyenne = data.duree_moyenne;

    ticketService.recalculerPositions(id);
  },

  changerEtatService(id: number): void {

    const service = this.getServices().find(
      s => s.id === id
    );

    if (!service) {
      throw new Error('Service introuvable.');
    }

    if (
      !service.file_ouverte &&
      !this.getEtablissement()?.est_ouvert
    ) {
      throw new Error('Votre établissement est fermé.');
    }

    service.file_ouverte = !service.file_ouverte;
  },

  // RESPONSABLES

  getResponsables() {

    return authService.getResponsables();
  },

  // AFFECTATIONS

  getAffectations() {

    const idsServices = this.getServices().map(
      s => s.id
    );

    return affectations.value.filter(
      a => idsServices.includes(a.id_service)
    );
  },

  affecterResponsable(
    idResponsable: number,
    idService: number
  ): void {

    const responsable = this.getResponsables().find(
      r => r.id === idResponsable
    );

    const service = this.getServices().find(
      s => s.id === idService
    );

    if (!responsable || !service) {
      throw new Error(
        'Responsable ou service invalide.'
      );
    }

    const existe = affectations.value.some(
      a => a.id_service === idService
    );

    if (existe) {
      throw new Error(
        'Ce service possède déjà un responsable.'
      );
    }

    affectations.value.push({

      id: Math.max(
        0,
        ...affectations.value.map(a => a.id)
      ) + 1,

      id_responsable: idResponsable,

      id_service: idService

    });
  },

  supprimerAffectation(id: number): void {

    const affectation = this.getAffectations().find(
      a => a.id === id
    );

    if (!affectation) {
      throw new Error('Affectation introuvable.');
    }

    affectations.value = affectations.value.filter(
      a => a.id !== id
    );
  },

  // TICKETS

  getTickets() {

    return ticketsListe.value.filter(
      t => t.id_etablissement === getIdEtablissement()
    );
  },

  // STATISTIQUES

  getStatistiques() {

    const listeServices = this.getServices();

    const tickets = this.getTickets();

    return {

      services: listeServices.length,

      responsables: this.getResponsables().length,

      affectations: this.getAffectations().length,

      files_ouvertes: listeServices.filter(
        s => s.file_ouverte
      ).length,

      personnes_en_attente: listeServices.reduce(
        (total, s) =>
          total + ticketService.getNombreEnAttente(s.id),
        0
      ),

      tickets_total: tickets.length,

      tickets_actifs: tickets.filter(t =>
        ['EN_ATTENTE', 'APPELE', 'EN_COURS']
          .includes(t.statut)
      ).length,

      tickets_termines: tickets.filter(
        t => t.statut === 'TERMINE'
      ).length,

      tickets_annules: tickets.filter(
        t => t.statut === 'ANNULE'
      ).length,

      tickets_expires: tickets.filter(
        t => t.statut === 'EXPIRE'
      ).length

    };
  }

};
