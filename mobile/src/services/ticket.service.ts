
import { ref, reactive } from 'vue';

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

const servicesReactifs = reactive(services);

export const heureActuelle = ref(Date.now());

const statutsActifs: StatutTicket[] = [
  'EN_ATTENTE',
  'APPELE',
  'EN_COURS'
];

let intervalle: ReturnType<typeof setInterval> | null = null;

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

  // NOMBRE DE PERSONNES EN ATTENTE

  getNombreEnAttente(idService: number): number {

    const service = servicesReactifs.find(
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

  calculerPosition(idService: number): number {

    return this.getNombreEnAttente(idService) + 1;
  },

  calculerAttente(idService: number): number {

    const service = servicesReactifs.find(
      s => s.id === idService
    );

    if (!service) return 0;

    return (
      this.getNombreEnAttente(idService) *
      service.duree_moyenne +
      service.temps_restant_service
    );
  },

  // GENERATION DU NUMERO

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

  // PRENDRE UN TICKET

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

    const service = servicesReactifs.find(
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
      throw new Error('La file est fermée.');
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

      numero: this.genererNumero(idService, id),

      id_utilisateur: utilisateur.id,

      id_service: service.id,

      id_etablissement: service.id_etablissement,

      position: this.calculerPosition(service.id),

      temps_attente_estime:
        this.calculerAttente(service.id),

      temps_deplacement: tempsDeplacement,

      statut: 'EN_ATTENTE',

      date_creation: new Date().toISOString(),

      passage_reporte: false,

      notification_depart_envoyee: false

    };

    ticketsListe.value.push(nouveauTicket);

    notificationService.ajouter(
      utilisateur.id,
      'Ticket confirmé',
      `Votre ticket ${nouveauTicket.numero} a été créé.`
    );

    this.verifierNotificationsDepart();

    return nouveauTicket;
  },

  // RECALCUL DES POSITIONS

  recalculerPositions(idService: number): void {

    const service = servicesReactifs.find(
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

    this.verifierNotificationsDepart();
  },

  // ANNULATION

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

    const service = servicesReactifs.find(
      s => s.id === ticket.id_service
    );

    const autreTicketEnCours = ticketsListe.value.some(
      t =>
        t.id_service === ticket.id_service &&
        ['APPELE', 'EN_COURS'].includes(t.statut)
    );

    if (service && !autreTicketEnCours) {
      // Le temps restant des clients fictifs est conservé.
      service.temps_restant_service = Math.max(
        0,
        service.temps_restant_service
      );
    }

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

    ticket.notification_depart_envoyee = false;

    ticketsListe.value.splice(index, 1);
    ticketsListe.value.push(ticket);

    notificationService.ajouter(
      ticket.id_utilisateur,
      'Passage reporté',
      `Votre ticket ${ticket.numero} est placé à la fin de la file.`
    );

    this.recalculerPositions(ticket.id_service);
  },

  // CALCUL DU DEPART CONSEILLE

  calculerDepartConseille(ticket: Ticket): number {

    return Math.max(
      0,
      ticket.temps_attente_estime -
      ticket.temps_deplacement -
      5
    );
  },

  // NOTIFICATION AUTOMATIQUE DE DEPART

  verifierNotificationsDepart(): void {

    ticketsListe.value.forEach(ticket => {

      if (
        ticket.statut !== 'EN_ATTENTE' ||
        ticket.notification_depart_envoyee
      ) {
        return;
      }

      if (
        ticket.temps_attente_estime <=
        ticket.temps_deplacement + 5
      ) {

        ticket.notification_depart_envoyee = true;

        notificationService.ajouter(
          ticket.id_utilisateur,
          'Il est temps de partir !',
          `Votre passage approche. Rejoignez votre établissement. Ticket ${ticket.numero}.`
        );

      }

    });
  },

  // APPELER LE PROCHAIN CLIENT
  // Fonction interne de simulation, à sécuriser
  // côté backend lors de l'intégration.

  appelerProchainClient(idService: number): void {

    const service = servicesReactifs.find(
      s => s.id === idService
    );

    const etablissement = etablissements.find(
      e => e.id === service?.id_etablissement
    );

    if (
      !service ||
      !service.file_ouverte ||
      !etablissement?.est_ouvert
    ) {
      return;
    }

    const ticketOccupe = ticketsListe.value.some(
      t =>
        t.id_service === idService &&
        ['APPELE', 'EN_COURS'].includes(t.statut)
    );

    if (
      ticketOccupe ||
      service.nombre_en_attente > 0 ||
      service.temps_restant_service > 0
    ) {
      return;
    }

    const ticket = ticketsListe.value.find(
      t =>
        t.id_service === idService &&
        t.statut === 'EN_ATTENTE'
    );

    if (!ticket) return;

    const maintenant = Date.now();

    ticket.statut = 'APPELE';
    ticket.position = 0;
    ticket.temps_attente_estime = 0;

    ticket.date_appel =
      new Date(maintenant).toISOString();

    ticket.date_expiration =
      new Date(
        maintenant + 5 * 60 * 1000
      ).toISOString();

    heureActuelle.value = maintenant;

    notificationService.ajouter(
      ticket.id_utilisateur,
      "C'est votre tour !",
      `Votre ticket ${ticket.numero} est appelé. Vous avez 5 minutes pour vous présenter.`
    );

    this.recalculerPositions(idService);
  },

  // TICKET ACTUELLEMENT APPELE

  getTicketAppele(idService: number): Ticket | undefined {

    return ticketsListe.value.find(
      t =>
        t.id_service === idService &&
        t.statut === 'APPELE'
    );
  },

  // SIMULER LE PASSAGE D'UN CLIENT

  simulerPassageClient(idService: number): void {

    const service = servicesReactifs.find(
      s => s.id === idService
    );

    if (!service?.file_ouverte) return;

    const utilisateur = authService.getUtilisateur();

    const ticketActif = this.getTicketActif();

    // Cette fonction est destinée à la démonstration
    // frontend depuis le compte Client.

    if (
      utilisateur?.role !== 'CLIENT' ||
      ticketActif?.id_service !== idService ||
      ticketActif.statut !== 'EN_ATTENTE'
    ) {
      return;
    }

    const ticketOccupe = ticketsListe.value.some(
      t =>
        t.id_service === idService &&
        ['APPELE', 'EN_COURS'].includes(t.statut)
    );

    if (ticketOccupe) return;

    if (service.temps_restant_service > 0) {

      service.temps_restant_service = 0;

    } else if (service.nombre_en_attente > 0) {

      service.nombre_en_attente--;

    }

    this.recalculerPositions(idService);

    if (
      service.nombre_en_attente === 0 &&
      service.temps_restant_service === 0
    ) {

      this.appelerProchainClient(idService);

    }
  },

  // COMPTE A REBOURS

  getSecondesRestantes(ticket: Ticket): number {

    if (!ticket.date_expiration) return 0;

    return Math.max(
      0,
      Math.ceil(
        (
          new Date(ticket.date_expiration).getTime() -
          heureActuelle.value
        ) / 1000
      )
    );
  },

  // EXPIRATION AUTOMATIQUE

  verifierExpirations(): void {

    heureActuelle.value = Date.now();

    ticketsListe.value.forEach(ticket => {

      if (
        ticket.statut === 'APPELE' &&
        ticket.date_expiration &&
        this.getSecondesRestantes(ticket) === 0
      ) {

        ticket.statut = 'EXPIRE';

        ticket.position = 0;

        ticket.temps_attente_estime = 0;

        notificationService.ajouter(
          ticket.id_utilisateur,
          'Ticket expiré',
          `Votre ticket ${ticket.numero} a expiré après 5 minutes d'absence.`
        );

        this.recalculerPositions(
          ticket.id_service
        );

      }

    });
  },

  // DEMARRER LA SURVEILLANCE

  demarrerSurveillance(): void {

    if (intervalle !== null) return;

    this.verifierExpirations();

    this.verifierNotificationsDepart();

    intervalle = setInterval(() => {

      this.verifierExpirations();

      this.verifierNotificationsDepart();

    }, 1000);
  },

  arreterSurveillance(): void {

    if (intervalle !== null) {

      clearInterval(intervalle);

      intervalle = null;

    }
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
          new Date(a.date_creation).getTime() ||
          b.id - a.id
      );
  },

  getDernierTicket(): Ticket | undefined {

    return this.getHistorique()[0];

  }

};
