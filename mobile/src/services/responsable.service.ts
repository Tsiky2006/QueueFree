
import { reactive } from 'vue';

import { authService } from './auth.service';

import {
  ticketService,
  ticketsListe
} from './ticket.service';

import {
  notificationService
} from './notification.service';

import { services } from '../mocks/services';
import { affectations } from '../mocks/affectations';
import { etablissements } from '../mocks/etablissements';

import type { Service } from '../types/service';
import type { Ticket } from '../types/ticket';

const servicesReactifs = reactive(services);

function getResponsable() {

  const utilisateur = authService.getUtilisateur();

  if (
    !utilisateur ||
    utilisateur.role !== 'RESPONSABLE' ||
    utilisateur.id_etablissement === null
  ) {
    throw new Error('Accès non autorisé.');
  }

  return utilisateur;
}

function verifierService(idService: number): Service {

  const responsable = getResponsable();

  const affectation = affectations.value.find(a =>
    a.id_responsable === responsable.id &&
    a.id_service === idService
  );

  const service = servicesReactifs.find(s =>
    s.id === idService &&
    s.id_etablissement === responsable.id_etablissement
  );

  if (!affectation || !service) {
    throw new Error('Ce service ne vous est pas attribué.');
  }

  return service;
}

function prochainId(): number {

  return Math.max(
    0,
    ...ticketsListe.value.map(t => t.id)
  ) + 1;
}

function notifier(
  ticket: Ticket,
  titre: string,
  message: string
): void {

  // Les clients sur place sans compte
  // ne reçoivent pas de notification.

  if (ticket.id_utilisateur > 0) {

    notificationService.ajouter(
      ticket.id_utilisateur,
      titre,
      message
    );
  }
}

export const responsableService = {

  // ETABLISSEMENT

  getEtablissement() {

    const responsable = getResponsable();

    return etablissements.find(
      e => e.id === responsable.id_etablissement
    );
  },

  // SERVICES ATTRIBUES

  getServices(): Service[] {

    const responsable = getResponsable();

    const idsServices = affectations.value
      .filter(a =>
        a.id_responsable === responsable.id
      )
      .map(a => a.id_service);

    return servicesReactifs.filter(s =>
      idsServices.includes(s.id) &&
      s.id_etablissement === responsable.id_etablissement
    );
  },

  // OUVRIR OU FERMER LA FILE

  changerEtatFile(idService: number): void {

    const service = verifierService(idService);

    if (
      !service.file_ouverte &&
      !this.getEtablissement()?.est_ouvert
    ) {
      throw new Error("L'établissement est fermé.");
    }

    service.file_ouverte = !service.file_ouverte;
  },

  // LISTE DES TICKETS

  getTickets(idService: number): Ticket[] {

    verifierService(idService);

    return ticketsListe.value.filter(
      t => t.id_service === idService
    );
  },

  getTicketsEnAttente(idService: number): Ticket[] {

    return this.getTickets(idService)
      .filter(t => t.statut === 'EN_ATTENTE')
      .sort((a, b) => a.position - b.position);
  },

  // TICKET ACTUELLEMENT TRAITE

  getTicketActuel(idService: number): Ticket | undefined {

    return this.getTickets(idService).find(
      t =>
        t.statut === 'APPELE' ||
        t.statut === 'EN_COURS'
    );
  },

  // CREATION D'UN TICKET SUR PLACE

  creerTicketSurPlace(
    idService: number,
    nomClient: string
  ): Ticket {

    const service = verifierService(idService);

    if (
      !service.file_ouverte ||
      !this.getEtablissement()?.est_ouvert
    ) {
      throw new Error('La file est fermée.');
    }

    const id = prochainId();

    const ticket: Ticket = {

      id,

      numero: ticketService.genererNumero(
        idService,
        id
      ),

      id_utilisateur: 0,

      id_service: idService,

      id_etablissement: service.id_etablissement,

      position: ticketService.calculerPosition(idService),

      temps_attente_estime:
        ticketService.calculerAttente(idService),

      temps_deplacement: 0,

      statut: 'EN_ATTENTE',

      date_creation: new Date().toISOString(),

      passage_reporte: false,

      notification_depart_envoyee: true,

      origine: 'SUR_PLACE',

      nom_client: nomClient.trim() || 'Client sur place'

    };

    ticketsListe.value.push(ticket);

    ticketService.recalculerPositions(idService);

    return ticket;
  },

  // TERMINER LE TRAITEMENT FICTIF INITIAL

  terminerTraitementInitial(idService: number): void {

    const service = verifierService(idService);

    if (this.getTicketActuel(idService)) {
      throw new Error('Un ticket est déjà en traitement.');
    }

    service.temps_restant_service = 0;

    ticketService.recalculerPositions(idService);
  },

  // APPELER LE PROCHAIN CLIENT

  appelerProchain(idService: number): Ticket {

    const service = verifierService(idService);

    ticketService.verifierExpirations();

    if (this.getTicketActuel(idService)) {
      throw new Error(
        'Terminez le ticket actuel avant le prochain appel.'
      );
    }

    if (service.temps_restant_service > 0) {
      throw new Error(
        'Terminez le traitement fictif initial.'
      );
    }

    let ticket: Ticket | undefined;

    // Transformer les clients fictifs initiaux
    // en tickets individuels lors de leur appel.

    if (service.nombre_en_attente > 0) {

      const id = prochainId();

      const ticketDemo: Ticket = {

        id,

        numero: ticketService.genererNumero(
          idService,
          id
        ),

        id_utilisateur: 0,

        id_service: idService,

        id_etablissement: service.id_etablissement,

        position: 0,

        temps_attente_estime: 0,

        temps_deplacement: 0,

        statut: 'EN_ATTENTE',

        date_creation: new Date().toISOString(),

        passage_reporte: false,

        notification_depart_envoyee: true,

        origine: 'DEMO',

        nom_client: 'Client fictif'

      };

      service.nombre_en_attente--;

      ticketsListe.value.push(ticketDemo);

      ticket = ticketsListe.value.find(
        t => t.id === id
      );

    } else {

      ticket = this.getTicketsEnAttente(idService)[0];

    }

    if (!ticket) {
      throw new Error('Aucun client en attente.');
    }

    const maintenant = Date.now();

    ticket.statut = 'APPELE';

    ticket.position = 0;

    ticket.temps_attente_estime = 0;

    ticket.presence_confirmee = false;

    ticket.date_appel =
      new Date(maintenant).toISOString();

    ticket.date_expiration =
      new Date(
        maintenant + 5 * 60 * 1000
      ).toISOString();

    notifier(
      ticket,
      "C'est votre tour !",
      `Votre ticket ${ticket.numero} est appelé. Présentez-vous dans les 5 minutes.`
    );

    ticketService.recalculerPositions(idService);

    return ticket;
  },

  // CONFIRMER LA PRESENCE

  confirmerPresence(idService: number): void {

    verifierService(idService);

    ticketService.verifierExpirations();

    const ticket = this.getTicketActuel(idService);

    if (!ticket || ticket.statut !== 'APPELE') {
      throw new Error('Aucun ticket appelé.');
    }

    if (ticket.presence_confirmee) {
      throw new Error('La présence est déjà confirmée.');
    }

    ticket.presence_confirmee = true;

    // Arrêter le mécanisme d'expiration.

    ticket.date_expiration = undefined;

    notifier(
      ticket,
      'Présence confirmée',
      'Votre présence au guichet a été confirmée.'
    );
  },

  // COMMENCER LE TRAITEMENT

  commencerTraitement(idService: number): void {

    const service = verifierService(idService);

    const ticket = this.getTicketActuel(idService);

    if (!ticket || ticket.statut !== 'APPELE') {
      throw new Error('Aucun ticket appelé.');
    }

    if (!ticket.presence_confirmee) {
      throw new Error(
        'Confirmez la présence du client.'
      );
    }

    ticket.statut = 'EN_COURS';

    ticket.date_debut = new Date().toISOString();

    ticket.date_expiration = undefined;

    service.temps_restant_service =
      service.duree_moyenne;

    notifier(
      ticket,
      'Traitement en cours',
      'Votre prise en charge a commencé.'
    );

    ticketService.recalculerPositions(idService);
  },

  // TERMINER LE TRAITEMENT

  terminerTraitement(idService: number): void {

    const service = verifierService(idService);

    const ticket = this.getTicketActuel(idService);

    if (!ticket || ticket.statut !== 'EN_COURS') {
      throw new Error('Aucun traitement en cours.');
    }

    ticket.statut = 'TERMINE';

    ticket.date_fin = new Date().toISOString();

    ticket.position = 0;

    ticket.temps_attente_estime = 0;

    service.temps_restant_service = 0;

    notifier(
      ticket,
      'Traitement terminé',
      `Votre ticket ${ticket.numero} a été traité. Merci de votre visite.`
    );

    ticketService.recalculerPositions(idService);
  },

  // STATISTIQUES

  getStatistiques(idService: number) {

    const tickets = this.getTickets(idService);

    return {

      en_attente:
        ticketService.getNombreEnAttente(idService),

      traites: tickets.filter(
        t => t.statut === 'TERMINE'
      ).length,

      expires: tickets.filter(
        t => t.statut === 'EXPIRE'
      ).length,

      annules: tickets.filter(
        t => t.statut === 'ANNULE'
      ).length

    };
  }

};
