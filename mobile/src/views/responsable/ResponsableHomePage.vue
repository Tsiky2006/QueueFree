
<template>
  <ion-page>

    <ion-header>
      <ion-toolbar>

        <ion-title>QueueFree Responsable</ion-title>

        <ion-buttons slot="end">

          <ion-button @click="deconnexion">

            <ion-icon
              slot="icon-only"
              :icon="logOutOutline"
            />

          </ion-button>

        </ion-buttons>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>
          Bonjour {{ utilisateurConnecte?.prenom }} 👋
        </h1>

        <p class="muted">
          {{ etablissement?.nom }}
        </p>

        <!-- SERVICES ATTRIBUES -->

        <div class="card">

          <h2>Mon service</h2>

          <ion-select
            v-model="idService"
            fill="outline"
            interface="popover"
            placeholder="Choisir un service"
          >

            <ion-select-option
              v-for="s in services"
              :key="s.id"
              :value="s.id"
            >

              {{ s.nom }}

            </ion-select-option>

          </ion-select>

          <p v-if="services.length === 0">

            Aucun service ne vous est attribué.
            Contactez votre Manager.

          </p>

          <div v-if="service" class="row">

            <span
              :class="service.file_ouverte
                ? 'open'
                : 'closed'"
            >

              {{ service.file_ouverte
                  ? 'File ouverte'
                  : 'File fermée' }}

            </span>

            <ion-button
              fill="outline"
              :color="service.file_ouverte
                ? 'danger'
                : 'success'"
              @click="changerEtat"
            >

              {{ service.file_ouverte
                  ? 'Fermer'
                  : 'Ouvrir' }}

            </ion-button>

          </div>

        </div>

        <template v-if="service">

          <!-- STATISTIQUES -->

          <div class="statistics">

            <div class="stat">

              <ion-icon :icon="peopleOutline" />

              <strong>{{ statistiques.en_attente }}</strong>

              <span>En attente</span>

            </div>

            <div class="stat green">

              <ion-icon :icon="checkmarkCircleOutline" />

              <strong>{{ statistiques.traites }}</strong>

              <span>Traités</span>

            </div>

            <div class="stat orange">

              <ion-icon :icon="timeOutline" />

              <strong>{{ statistiques.expires }}</strong>

              <span>Expirés</span>

            </div>

            <div class="stat red">

              <ion-icon :icon="closeCircleOutline" />

              <strong>{{ statistiques.annules }}</strong>

              <span>Annulés</span>

            </div>

          </div>

          <!-- TICKET ACTUEL -->

          <div class="current-ticket">

            <ion-icon :icon="ticketOutline" />

            <p>Ticket actuel</p>

            <template v-if="ticketActuel">

              <h2>{{ ticketActuel.numero }}</h2>

              <p>
                {{ ticketActuel.nom_client
                    || 'Client en ligne' }}
              </p>

              <span class="ticket-status">

                {{ statutActuel }}

              </span>

              <div
                v-if="
                  ticketActuel.statut === 'APPELE' &&
                  !ticketActuel.presence_confirmee
                "
                class="countdown"
              >

                <p>Temps restant avant expiration</p>

                <strong>{{ compteARebours }}</strong>

              </div>

              <p v-if="ticketActuel.presence_confirmee">
                Présence confirmée
              </p>

            </template>

            <template v-else>

              <h2>Aucun ticket</h2>

              <p>Appelez le prochain client.</p>

            </template>

          </div>

          <!-- ACTIONS -->

          <div class="card">

            <h2>Actions du Responsable</h2>

            <ion-button
              expand="block"
              fill="outline"
              :disabled="!service.file_ouverte"
              @click="afficherFormulaire = !afficherFormulaire"
            >

              <ion-icon
                slot="start"
                :icon="addCircleOutline"
              />

              Créer un ticket sur place

            </ion-button>

            <form
              v-if="afficherFormulaire"
              class="form-ticket"
              @submit.prevent="creerTicket"
            >

              <label>Nom du client (facultatif)</label>

              <ion-input
                v-model="nomClient"
                fill="outline"
                placeholder="Nom du client"
              />

              <ion-button
                expand="block"
                type="submit"
              >

                Générer le ticket

              </ion-button>

            </form>

            <ion-button
              v-if="
                !ticketActuel &&
                service.temps_restant_service > 0
              "
              expand="block"
              color="warning"
              @click="terminerInitial"
            >

              Terminer le traitement fictif initial

            </ion-button>

            <ion-button
              expand="block"
              :disabled="
                !!ticketActuel ||
                statistiques.en_attente === 0 ||
                service.temps_restant_service > 0
              "
              @click="appeler"
            >

              <ion-icon
                slot="start"
                :icon="megaphoneOutline"
              />

              Appeler le prochain client

            </ion-button>

            <ion-button
              expand="block"
              color="success"
              :disabled="
                ticketActuel?.statut !== 'APPELE' ||
                !!ticketActuel?.presence_confirmee
              "
              @click="confirmer"
            >

              <ion-icon
                slot="start"
                :icon="personOutline"
              />

              Confirmer la présence

            </ion-button>

            <ion-button
              expand="block"
              :disabled="
                ticketActuel?.statut !== 'APPELE' ||
                !ticketActuel?.presence_confirmee
              "
              @click="commencer"
            >

              <ion-icon
                slot="start"
                :icon="playOutline"
              />

              Commencer le traitement

            </ion-button>

            <ion-button
              expand="block"
              color="success"
              :disabled="
                ticketActuel?.statut !== 'EN_COURS'
              "
              @click="terminer"
            >

              <ion-icon
                slot="start"
                :icon="checkmarkCircleOutline"
              />

              Terminer le traitement

            </ion-button>

            <p class="note">

              Un ticket appelé expire automatiquement
              après 5 minutes si la présence du client
              n'est pas confirmée.

            </p>

          </div>

          <!-- MESSAGES -->

          <p v-if="message" class="success-message">

            {{ message }}

          </p>

          <p v-if="erreur" class="error-message">

            {{ erreur }}

          </p>

          <!-- FILE D'ATTENTE -->

          <h2>File d'attente</h2>

          <div
            v-if="service.nombre_en_attente > 0"
            class="info"
          >

            {{ service.nombre_en_attente }}
            client(s) fictif(s) initialement en attente.

          </div>

          <div
            v-for="ticket in ticketsEnAttente"
            :key="ticket.id"
            class="queue-ticket"
          >

            <ion-icon :icon="ticketOutline" />

            <div class="ticket-info">

              <strong>{{ ticket.numero }}</strong>

              <p>
                {{ ticket.nom_client || 'Client en ligne' }}
              </p>

              <small>
                {{ ticket.temps_attente_estime }} min
              </small>

            </div>

            <span class="position">

              {{ ticket.position }}

            </span>

          </div>

          <p
            v-if="statistiques.en_attente === 0"
            class="muted"
          >

            Aucun client en attente.

          </p>

          <!-- HISTORIQUE -->

          <h2>Historique du service</h2>

          <div
            v-for="ticket in historique"
            :key="ticket.id"
            class="card history-ticket"
          >

            <div class="row">

              <strong>{{ ticket.numero }}</strong>

              <span :class="ticket.statut.toLowerCase()">

                {{ ticket.statut }}

              </span>

            </div>

            <p>
              {{ ticket.nom_client || 'Client en ligne' }}
            </p>

            <small>

              {{ new Date(ticket.date_creation)
                  .toLocaleString('fr-FR') }}

            </small>

          </div>

          <p
            v-if="historique.length === 0"
            class="muted"
          >

            Aucun ticket traité pour le moment.

          </p>

        </template>

        <!-- DECONNEXION -->

        <ion-button
          expand="block"
          color="danger"
          fill="outline"
          @click="deconnexion"
        >

          Se déconnecter

        </ion-button>

      </div>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { ref, computed, watch } from 'vue';

import { useRouter } from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonButtons,
  IonButton,
  IonIcon,
  IonSelect,
  IonSelectOption,
  IonInput,
  onIonViewWillEnter
} from '@ionic/vue';

import {
  logOutOutline,
  peopleOutline,
  ticketOutline,
  timeOutline,
  checkmarkCircleOutline,
  closeCircleOutline,
  addCircleOutline,
  megaphoneOutline,
  personOutline,
  playOutline
} from 'ionicons/icons';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

import {
  responsableService
} from '../../services/responsable.service';

import {
  ticketService
} from '../../services/ticket.service';

const router = useRouter();

const idService = ref<number | null>(null);

const nomClient = ref('');

const afficherFormulaire = ref(false);

const message = ref('');
const erreur = ref('');

const etablissement = computed(() => {

  if (utilisateurConnecte.value?.role !== 'RESPONSABLE') {
    return undefined;
  }

  return responsableService.getEtablissement();
});

const services = computed(() => {

  if (utilisateurConnecte.value?.role !== 'RESPONSABLE') {
    return [];
  }

  return responsableService.getServices();
});

const service = computed(() =>

  services.value.find(
    s => s.id === idService.value
  )

);

const chargerService = () => {

  if (!services.value.some(s => s.id === idService.value)) {

    idService.value =
      services.value[0]?.id ?? null;

  }

};

onIonViewWillEnter(() => {

  chargerService();

  message.value = '';
  erreur.value = '';

});

watch(services, chargerService, {
  immediate: true
});

watch(idService, () => {

  message.value = '';
  erreur.value = '';
  afficherFormulaire.value = false;
  nomClient.value = '';

});

const statistiques = computed(() => {

  if (!service.value) {

    return {
      en_attente: 0,
      traites: 0,
      expires: 0,
      annules: 0
    };
  }

  return responsableService.getStatistiques(
    service.value.id
  );

});

const ticketActuel = computed(() => {

  if (!service.value) return undefined;

  return responsableService.getTicketActuel(
    service.value.id
  );

});

const ticketsEnAttente = computed(() => {

  if (!service.value) return [];

  return responsableService.getTicketsEnAttente(
    service.value.id
  );

});

const historique = computed(() => {

  if (!service.value) return [];

  return responsableService.getTickets(
    service.value.id
  )
    .filter(t =>

      ['TERMINE', 'ANNULE', 'EXPIRE']
        .includes(t.statut)

    )
    .sort((a, b) => b.id - a.id);

});

const statutActuel = computed(() => {

  const ticket = ticketActuel.value;

  if (!ticket) return '';

  if (ticket.statut === 'EN_COURS') {
    return 'EN COURS DE TRAITEMENT';
  }

  if (ticket.presence_confirmee) {
    return 'PRÉSENCE CONFIRMÉE';
  }

  return 'APPELÉ';

});

const compteARebours = computed(() => {

  if (!ticketActuel.value) return '00:00';

  const secondes = ticketService.getSecondesRestantes(
    ticketActuel.value
  );

  const minutes = Math.floor(secondes / 60);

  return (
    String(minutes).padStart(2, '0') +
    ':' +
    String(secondes % 60).padStart(2, '0')
  );

});

// EXECUTION SECURISEE DES ACTIONS

const executer = (
  action: (id: number) => void,
  texte: string
) => {

  message.value = '';
  erreur.value = '';

  try {

    if (!service.value) {
      throw new Error('Sélectionnez un service.');
    }

    action(service.value.id);

    message.value = texte;

  } catch (e) {

    erreur.value = e instanceof Error

      ? e.message

      : 'Une erreur est survenue.';

  }
};

// OUVERTURE ET FERMETURE

const changerEtat = () => {

  executer(
    id => responsableService.changerEtatFile(id),
    'État de la file modifié.'
  );

};

// TICKET SUR PLACE

const creerTicket = () => {

  message.value = '';
  erreur.value = '';

  try {

    if (!service.value) {
      throw new Error('Sélectionnez un service.');
    }

    const ticket = responsableService.creerTicketSurPlace(
      service.value.id,
      nomClient.value ?? ''
    );

    message.value =
      `Ticket ${ticket.numero} créé avec succès.`;

    afficherFormulaire.value = false;

    nomClient.value = '';

  } catch (e) {

    erreur.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }
};

const terminerInitial = () => {

  executer(

    id =>
      responsableService.terminerTraitementInitial(id),

    'Traitement fictif initial terminé.'

  );

};

// APPELER

const appeler = () => {

  executer(

    id => responsableService.appelerProchain(id),

    'Le prochain client a été appelé.'

  );

};

// CONFIRMER LA PRESENCE

const confirmer = () => {

  executer(

    id => responsableService.confirmerPresence(id),

    'Présence du client confirmée.'

  );

};

// COMMENCER

const commencer = () => {

  executer(

    id => responsableService.commencerTraitement(id),

    'Le traitement a commencé.'

  );

};

// TERMINER

const terminer = () => {

  executer(

    id => responsableService.terminerTraitement(id),

    'Le traitement est terminé.'

  );

};

// DECONNEXION

const deconnexion = () => {

  authService.deconnexion();

  router.replace('/login');

};

</script>

<style scoped>

ion-content {
  --background: #f8fafc;
}

ion-toolbar {
  --background: white;
  --color: #2563eb;
}

.container {
  max-width: 650px;
  margin: auto;
  padding: 24px 20px;
  color: #0f172a;
}

h1 {
  font-size: 28px;
  font-weight: 700;
}

h2 {
  font-size: 19px;
  font-weight: 700;
}

.muted {
  font-size: 14px;
  color: #64748b;
}

.card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 18px;
}

.card h2 {
  margin-top: 0;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 12px;
}

.open,
.closed {
  font-size: 12px;
  padding: 8px 12px;
  border-radius: 20px;
  font-weight: 600;
}

.open {
  color: #047857;
  background: #ecfdf5;
}

.closed {
  color: #dc2626;
  background: #fef2f2;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-bottom: 20px;
}

.stat {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 15px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  color: #2563eb;
}

.stat ion-icon {
  font-size: 27px;
}

.stat strong {
  font-size: 30px;
}

.stat span {
  color: #64748b;
  font-size: 13px;
}

.green {
  color: #059669;
}

.orange {
  color: #d97706;
}

.red {
  color: #dc2626;
}

.current-ticket {
  background: linear-gradient(
    145deg,
    #2563eb,
    #1d4ed8
  );
  border-radius: 20px;
  padding: 25px;
  text-align: center;
  color: white;
  margin-bottom: 20px;
}

.current-ticket > ion-icon {
  font-size: 38px;
}

.current-ticket h2 {
  font-size: 33px;
  font-weight: 800;
  letter-spacing: 2px;
  overflow-wrap: anywhere;
}

.current-ticket p {
  color: #dbeafe;
  font-size: 14px;
}

.ticket-status {
  display: inline-block;
  background: white;
  color: #2563eb;
  border-radius: 20px;
  font-size: 12px;
  padding: 8px 15px;
  font-weight: 700;
}

.countdown {
  border-top: 1px solid #93c5fd;
  padding-top: 15px;
  margin-top: 20px;
}

.countdown strong {
  font-size: 37px;
  font-variant-numeric: tabular-nums;
}

ion-button {
  --border-radius: 10px;
  text-transform: none;
  min-height: 44px;
  margin-top: 10px;
  font-weight: 600;
}

ion-select,
ion-input {
  --border-color: #cbd5e1;
  --border-radius: 10px;
  --background: white;
  --color: #0f172a;
  margin-bottom: 12px;
}

.form-ticket {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 15px;
  margin: 15px 0;
}

label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 10px;
}

.queue-ticket {
  background: white;
  border: 1px solid #e2e8f0;
  padding: 15px;
  border-radius: 14px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.queue-ticket ion-icon {
  font-size: 26px;
  color: #2563eb;
}

.ticket-info {
  flex: 1;
}

.ticket-info p {
  font-size: 13px;
  color: #64748b;
  margin: 6px 0;
}

.ticket-info small {
  color: #64748b;
  font-size: 12px;
}

.position {
  color: #2563eb;
  background: #eff6ff;
  padding: 12px;
  border-radius: 12px;
  font-weight: 700;
}

.note {
  font-size: 12px;
  color: #64748b;
  line-height: 1.6;
}

.info {
  padding: 15px;
  background: #eff6ff;
  color: #1e40af;
  border-radius: 12px;
  margin-bottom: 15px;
  font-size: 13px;
}

.success-message,
.error-message {
  padding: 15px;
  border-radius: 12px;
  font-size: 14px;
}

.success-message {
  background: #ecfdf5;
  color: #047857;
}

.error-message {
  background: #fef2f2;
  color: #dc2626;
}

.history-ticket p,
.history-ticket small {
  color: #64748b;
  font-size: 13px;
}

.termine,
.annule,
.expire {
  padding: 7px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

.termine {
  background: #ecfdf5;
  color: #047857;
}

.annule {
  background: #fef2f2;
  color: #dc2626;
}

.expire {
  background: #fffbeb;
  color: #b45309;
}

</style>
