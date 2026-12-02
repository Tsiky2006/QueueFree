
import { ref } from 'vue';

import type {
  Ticket,
  StatutTicket
} from '../types/ticket';

import { tickets } from '../mocks/tickets';
import { services } from '../mocks/services';
import { etablissements } from '../mocks/etablissements';

import { authService } from './auth.service';
import { notificationService } from './notification.service';

export const ticketsListe = ref<Ticket[]>([
  ...tickets
]);

const statutsActifs: StatutTicket[] = [
  'EN_ATTENTE',
  'APPELE',
  'EN_COURS'
];

export const ticketService = {

  // TICKET ACTIF

  getTicketActif(): Ticket | undefined {

    const utilisateur = authService.getUtilisateur();

    if (!utilisateur) return undefined;

    return ticketsListe.value.find(t =>
      t.id_utilisateur === utilisateur.id &&
      statutsActifs.includes(t.statut)
    );
  },

  possedeTicketActif(): boolean {

    return this.getTicketActif() !== undefined;
  },

  // FILE D'ATTENTE

  getNombreEnAttente(idService: number): number {

    const service = services.find(
      s => s.id === idService
    );

    if (!service) return 0;

    const nouveauxTickets = ticketsListe.value.filter(
      t =>
        t.id_service === idService &&
        t.statut === 'EN_ATTENTE'
    ).length;

    return service.nombre_en_attente + nouveauxTickets;
  },

  // POSITION

  calculerPosition(idService: number): number {

    return this.getNombreEnAttente(idService) + 1;
  },

  // TEMPS D'ATTENTE

  calculerAttente(idService: number): number {

    const service = services.find(
      s => s.id === idService
    );

    if (!service) return 0;

    return (
      this.getNombreEnAttente(idService) *
      service.duree_moyenne +
      service.temps_restant_service
    );
  },

  // NUMERO DU TICKET

  genererNumero(
    idService: number,
    idTicket: number
  ): string {

    return (
      'Q' +
      idService +
      '-' +
      String(idTicket).padStart(3, '0')
    );
  },

  // CREATION DU TICKET

  prendreTicket(
    idService: number,
    tempsDeplacement: number
  ): Ticket {

    const utilisateur = authService.getUtilisateur();

    if (!utilisateur) {
      throw new Error('Vous devez être connecté.');
    }

    if (utilisateur.role !== 'CLIENT') {
      throw new Error(
        'Seuls les clients peuvent prendre un ticket.'
      );
    }

    if (this.possedeTicketActif()) {
      throw new Error(
        'Vous possédez déjà un ticket actif.'
      );
    }

    const service = services.find(
      s => s.id === idService
    );

    if (!service) {
      throw new Error('Service introuvable.');
    }

    const etablissement = etablissements.find(
      e => e.id === service.id_etablissement
    );

    if (
      !etablissement?.est_ouvert ||
      !service.file_ouverte
    ) {
      throw new Error(
        "La file d'attente est fermée."
      );
    }

    if (
      !Number.isInteger(tempsDeplacement) ||
      tempsDeplacement < 0 ||
      tempsDeplacement > 1440
    ) {
      throw new Error(
        'Temps de déplacement invalide.'
      );
    }

    const id = Math.max(
      0,
      ...ticketsListe.value.map(t => t.id)
    ) + 1;

    const nouveauTicket: Ticket = {

      id,

      numero: this.genererNumero(
        service.id,
        id
      ),

      id_utilisateur: utilisateur.id,

      id_service: service.id,

      id_etablissement: service.id_etablissement,

      position: this.calculerPosition(service.id),

      temps_attente_estime:
        this.calculerAttente(service.id),

      temps_deplacement: tempsDeplacement,

      statut: 'EN_ATTENTE',

      date_creation: new Date().toISOString(),

      passage_reporte: false

    };

    ticketsListe.value.push(nouveauTicket);

    notificationService.ajouter(
      utilisateur.id,
      'Ticket confirmé',
      `Votre ticket ${nouveauTicket.numero} a été créé.`
    );

    return nouveauTicket;
  },

  // RECALCUL DES POSITIONS

  recalculerPositions(idService: number): void {

    const service = services.find(
      s => s.id === idService
    );

    if (!service) return;

    const file = ticketsListe.value.filter(
      t =>
        t.id_service === idService &&
        t.statut === 'EN_ATTENTE'
    );

    file.forEach((ticket, index) => {

      ticket.position =
        service.nombre_en_attente + index + 1;

      ticket.temps_attente_estime =
        (ticket.position - 1) *
        service.duree_moyenne +
        service.temps_restant_service;

    });
  },

  // ANNULATION DU TICKET

  annulerTicket(): void {

    const ticket = this.getTicketActif();

    if (!ticket) {
      throw new Error('Aucun ticket actif.');
    }

    if (
      ticket.statut !== 'EN_ATTENTE' &&
      ticket.statut !== 'APPELE'
    ) {
      throw new Error(
        'Ce ticket ne peut plus être annulé.'
      );
    }

    ticket.statut = 'ANNULE';
    ticket.position = 0;
    ticket.temps_attente_estime = 0;

    this.recalculerPositions(ticket.id_service);

    notificationService.ajouter(
      ticket.id_utilisateur,
      'Ticket annulé',
      `Votre ticket ${ticket.numero} a été annulé.`
    );
  },

  // REPORT DU PASSAGE

  reporterTicket(): void {

    const ticket = this.getTicketActif();

    if (!ticket) {
      throw new Error('Aucun ticket actif.');
    }

    if (ticket.statut !== 'EN_ATTENTE') {
      throw new Error(
        'Le report est uniquement possible avant votre appel.'
      );
    }

    if (ticket.passage_reporte) {
      throw new Error(
        'Vous avez déjà utilisé votre report.'
      );
    }

    const index = ticketsListe.value.findIndex(
      t => t.id === ticket.id
    );

    ticket.passage_reporte = true;

    // Déplacer le ticket à la fin de la file
    ticketsListe.value.splice(index, 1);
    ticketsListe.value.push(ticket);

    this.recalculerPositions(ticket.id_service);

    notificationService.ajouter(
      ticket.id_utilisateur,
      'Passage reporté',
      `Votre ticket ${ticket.numero} est placé à la fin de la file.`
    );
  },

  // DEPART CONSEILLE

  calculerDepartConseille(ticket: Ticket): number {

    return Math.max(
      0,
      ticket.temps_attente_estime -
      ticket.temps_deplacement -
      5
    );
  },

  // HISTORIQUE

  getHistorique(): Ticket[] {

    const utilisateur = authService.getUtilisateur();

    if (!utilisateur) return [];

    return ticketsListe.value
      .filter(
        t => t.id_utilisateur === utilisateur.id
      )
      .sort(
        (a, b) =>
          new Date(b.date_creation).getTime() -
          new Date(a.date_creation).getTime()
      );
  }

};
