
<template>
  <ion-page>

    <ion-header class="ion-no-border">

      <ion-toolbar>

        <ion-buttons slot="start">

          <ion-back-button
            default-href="/client"
            text=""
          />

        </ion-buttons>

        <ion-title>Mon ticket</ion-title>

      </ion-toolbar>

    </ion-header>

    <ion-content>

      <div class="container">

        <!-- TICKET ACTIF -->

        <template v-if="ticket">

          <div class="page-heading">

            <ion-icon
              :icon="checkmarkCircleOutline"
            />

            <h1>Mon ticket actif</h1>

            <p>Suivez votre passage dans la file.</p>

          </div>

          <div class="ticket-card">

            <ion-icon :icon="ticketOutline" />

            <p>Votre numéro de ticket</p>

            <h2>{{ ticket.numero }}</h2>

            <span class="status">
              {{ statutLibelle }}
            </span>

            <div class="ticket-divider"></div>

            <h3>{{ etablissement?.nom }}</h3>

            <p>{{ service?.nom }}</p>

            <small>
              {{ etablissement?.adresse }}
            </small>

          </div>

          <!-- TICKET ACTUELLEMENT APPELE -->

          <div class="section-card current-ticket">

            <span>Ticket actuellement appelé</span>

            <strong>

              {{
                ticketAppele?.numero
                ?? 'Aucun appel'
              }}

            </strong>

          </div>

          <!-- CLIENT EN ATTENTE -->

          <template v-if="ticket.statut === 'EN_ATTENTE'">

            <div class="statistics">

              <div class="stat-box">

                <ion-icon :icon="peopleOutline" />

                <span>Votre position</span>

                <strong>{{ ticket.position }}</strong>

              </div>

              <div class="stat-box">

                <ion-icon :icon="timeOutline" />

                <span>Attente estimée</span>

                <strong>

                  {{ ticket.temps_attente_estime }} min

                </strong>

              </div>

            </div>

            <div
              v-if="departConseille === 0"
              class="departure-alert"
            >

              <ion-icon
                :icon="notificationsOutline"
              />

              <div>

                <h3>Il est temps de partir !</h3>

                <p>
                  Votre passage approche.
                  Rejoignez votre établissement.
                </p>

              </div>

            </div>

            <div v-else class="information">

              <ion-icon :icon="timeOutline" />

              <p>

                Départ conseillé dans environ
                {{ departConseille }} minute(s).

              </p>

            </div>

          </template>

          <!-- CLIENT APPELE -->

          <template v-if="ticket.statut === 'APPELE'">

            <div class="called-card">

              <ion-icon
                :icon="notificationsOutline"
              />

              <h2>
        {{        
             ticket.presence_confirmee
             ? 'Présence confirmée'
             : "C'est votre tour !"
        }}
        </h2>

        <p>
        {{
            ticket.presence_confirmee
            ? 'Veuillez patienter pour votre prise en charge.'
            : 'Présentez-vous au guichet.'
        }}
        </p>

            </div>

        <div
             v-if="!ticket.presence_confirmee"
             class="countdown"
        >
              <ion-icon :icon="timeOutline" />

              <p>Temps restant avant expiration</p>

              <strong>{{ compteARebours }}</strong>

              <div class="progress">

                <div
                  class="progress-value"
                  :style="{
                    width:
                      (secondesRestantes / 300 * 100)
                      + '%'
                  }"
                ></div>

              </div>

              <small>

                Votre ticket expire automatiquement
                après 5 minutes sans confirmation
                de présence.

              </small>

            </div>

          </template>

          <!-- CLIENT EN COURS -->

          <div
            v-if="ticket.statut === 'EN_COURS'"
            class="called-card"
          >

            <ion-icon
              :icon="checkmarkCircleOutline"
            />

            <h2>Traitement en cours</h2>

            <p>Vous êtes actuellement pris en charge.</p>

          </div>

          <!-- INFORMATIONS -->

          <div class="section-card">

            <h2>Informations du ticket</h2>

            <div class="detail-row">

              <span>Personnes devant vous</span>

              <strong>

                {{ Math.max(0, ticket.position - 1) }}

              </strong>

            </div>

            <div class="detail-row">

              <span>Temps de déplacement</span>

              <strong>
                {{ ticket.temps_deplacement }} min
              </strong>

            </div>

            <div class="detail-row">

              <span>Report utilisé</span>

              <strong>

                {{ ticket.passage_reporte ? 'Oui' : 'Non' }}

              </strong>

            </div>

          </div>

          <!-- GESTION DU TICKET -->

          <div class="section-card">

            <h2>Gérer mon ticket</h2>

            <ion-button
              expand="block"
              fill="outline"
              :disabled="
                ticket.passage_reporte ||
                ticket.statut !== 'EN_ATTENTE'
              "
              @click="confirmerReport"
            >

              Reporter mon passage

            </ion-button>

            <p class="note">

              {{
                ticket.passage_reporte
                  ? 'Vous avez déjà utilisé votre report.'
                  : 'Un seul report est autorisé.'
              }}

            </p>

            <ion-button
              expand="block"
              fill="outline"
              color="danger"
              :disabled="ticket.statut === 'EN_COURS'"
              @click="confirmerAnnulation"
            >

              Annuler mon ticket

            </ion-button>

          </div>

          <!-- SIMULATION POUR LES TESTS -->

          <div
            v-if="modeSimulation &&
                  ticket.statut === 'EN_ATTENTE'"
            class="simulation-card"
          >

            <h2>Mode démonstration</h2>

            <p>

              Simulez le traitement des clients
              pour tester la progression de la file.

            </p>

            <ion-button
              expand="block"
              color="warning"
              @click="simulerPassage"
            >

              Simuler le passage d'un client

            </ion-button>

          </div>

        </template>

        <!-- TICKET EXPIRE -->

        <template
          v-else-if="dernierTicket?.statut === 'EXPIRE'"
        >

          <div class="expired-card">

            <ion-icon
              :icon="closeCircleOutline"
            />

            <h1>Ticket expiré</h1>

            <h2>{{ dernierTicket.numero }}</h2>

            <p>

              Vous ne vous êtes pas présenté
              dans le délai de 5 minutes.

            </p>

          </div>

          <ion-button
            expand="block"
            @click="router.replace('/client')"
          >

            Prendre un nouveau ticket

          </ion-button>

        </template>

        <!-- AUCUN TICKET -->

        <div v-else class="empty-state">

          <ion-icon :icon="ticketOutline" />

          <h1>Aucun ticket actif</h1>

          <p>
            Rejoignez une nouvelle file d'attente.
          </p>

          <ion-button
            expand="block"
            @click="router.replace('/client')"
          >

            Prendre un ticket

          </ion-button>

        </div>

        <p v-if="message" class="message">
          {{ message }}
        </p>

        <p v-if="erreur" class="error">
          {{ erreur }}
        </p>

        <ion-button
          expand="block"
          fill="outline"
          @click="router.push('/client/notifications')"
        >

          Voir mes notifications

        </ion-button>

        <ion-button
          expand="block"
          fill="outline"
          @click="router.push('/client/history')"
        >

          Voir mon historique

        </ion-button>

        <ion-button
          expand="block"
          fill="clear"
          @click="router.replace('/client')"
        >

          Retour à l'accueil

        </ion-button>

      </div>

    </ion-content>

  </ion-page>

</template>

<script setup lang="ts">

import { computed, ref } from 'vue';

import { useRouter } from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonButtons,
  IonBackButton,
  IonContent,
  IonButton,
  IonIcon,
  alertController
} from '@ionic/vue';

import {
  ticketOutline,
  checkmarkCircleOutline,
  peopleOutline,
  timeOutline,
  notificationsOutline,
  closeCircleOutline
} from 'ionicons/icons';

import {
  ticketService
} from '../../services/ticket.service';

import {
  services
} from '../../mocks/services';

import {
  etablissements
} from '../../mocks/etablissements';

const router = useRouter();

// Mode simulation uniquement en développement.

const modeSimulation = false;
const message = ref('');
const erreur = ref('');

const ticket = computed(() =>
  ticketService.getTicketActif()
);

const dernierTicket = computed(() =>
  ticketService.getDernierTicket()
);

const service = computed(() =>
  services.find(
    s => s.id === ticket.value?.id_service
  )
);

const etablissement = computed(() =>
  etablissements.find(
    e => e.id === ticket.value?.id_etablissement
  )
);

const ticketAppele = computed(() => {

  if (!ticket.value) return undefined;

  return ticketService.getTicketAppele(
    ticket.value.id_service
  );
});

const departConseille = computed(() => {

  if (!ticket.value) return 0;

  return ticketService.calculerDepartConseille(
    ticket.value
  );
});

const secondesRestantes = computed(() => {

  if (!ticket.value) return 0;

  return ticketService.getSecondesRestantes(
    ticket.value
  );
});

const compteARebours = computed(() => {

  const minutes = Math.floor(
    secondesRestantes.value / 60
  );

  const secondes =
    secondesRestantes.value % 60;

  return (
    String(minutes).padStart(2, '0') +
    ':' +
    String(secondes).padStart(2, '0')
  );
});

const statutLibelle = computed(() => {

  const libelles = {

    EN_ATTENTE: 'EN ATTENTE',
    APPELE: 'APPELÉ',
    EN_COURS: 'EN COURS',
    TERMINE: 'TERMINÉ',
    ANNULE: 'ANNULÉ',
    EXPIRE: 'EXPIRÉ'

  };

  return ticket.value
    ? libelles[ticket.value.statut]
    : '';

});

// SIMULATION DU PASSAGE

const simulerPassage = () => {

  if (!modeSimulation || !ticket.value) return;

  ticketService.simulerPassageClient(
    ticket.value.id_service
  );
};

// REPORT

const confirmerReport = async () => {

  const alerte = await alertController.create({

    header: 'Reporter votre passage ?',

    message:
      'Vous serez placé à la fin de la file.',

    buttons: [

      {
        text: 'Retour',
        role: 'cancel'
      },

      {
        text: 'Confirmer',

        handler: () => {

          message.value = '';
          erreur.value = '';

          try {

            ticketService.reporterTicket();

            message.value =
              'Votre passage a été reporté.';

          } catch (e) {

            erreur.value =
              e instanceof Error
                ? e.message
                : 'Une erreur est survenue.';

          }

        }
      }
    ]
  });

  await alerte.present();
};

// ANNULATION

const confirmerAnnulation = async () => {

  const alerte = await alertController.create({

    header: 'Annuler votre ticket ?',

    message:
      'Vous perdrez votre place dans la file.',

    buttons: [

      {
        text: 'Retour',
        role: 'cancel'
      },

      {
        text: 'Confirmer',

        handler: () => {

          message.value = '';
          erreur.value = '';

          try {

            ticketService.annulerTicket();

            message.value =
              'Votre ticket a été annulé.';

          } catch (e) {

            erreur.value =
              e instanceof Error
                ? e.message
                : 'Une erreur est survenue.';

          }

        }
      }
    ]
  });

  await alerte.present();
};

</script>

<style scoped>

ion-content {
  --background: #f8fafc;
}

ion-toolbar {
  --background: white;
  --color: #0f172a;
}

ion-back-button {
  --color: #2563eb;
}

.container {
  max-width: 650px;
  margin: auto;
  padding: 24px 20px;
  color: #0f172a;
}

.page-heading {
  text-align: center;
  margin-bottom: 24px;
}

.page-heading ion-icon {
  color: #059669;
  font-size: 62px;
}

h1 {
  font-size: 26px;
  font-weight: 700;
}

.page-heading p {
  color: #64748b;
  font-size: 14px;
}

.ticket-card {
  background: linear-gradient(
    145deg,
    #2563eb,
    #1d4ed8
  );
  color: white;
  border-radius: 22px;
  padding: 28px 20px;
  text-align: center;
  margin-bottom: 20px;
}

.ticket-card > ion-icon {
  font-size: 40px;
}

.ticket-card h2 {
  font-size: 36px;
  letter-spacing: 3px;
  font-weight: 800;
  overflow-wrap: anywhere;
}

.ticket-card h3 {
  font-size: 20px;
  font-weight: 700;
}

.ticket-card p,
.ticket-card small {
  color: #dbeafe;
}

.status {
  display: inline-block;
  padding: 8px 18px;
  border-radius: 20px;
  color: #1d4ed8;
  background: white;
  font-size: 12px;
  font-weight: 700;
}

.ticket-divider {
  border-top: 2px dashed #93c5fd;
  margin: 24px 0;
}

.section-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
}

.section-card h2,
.simulation-card h2 {
  font-size: 17px;
  font-weight: 700;
  margin-top: 0;
}

.current-ticket {
  text-align: center;
}

.current-ticket span {
  display: block;
  color: #64748b;
  font-size: 13px;
  margin-bottom: 12px;
}

.current-ticket strong {
  color: #2563eb;
  font-size: 24px;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-bottom: 20px;
}

.stat-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  background: white;
  padding: 20px 8px;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
}

.stat-box ion-icon {
  color: #2563eb;
  font-size: 27px;
}

.stat-box span {
  color: #64748b;
  font-size: 12px;
}

.stat-box strong {
  color: #2563eb;
  font-size: 27px;
}

.departure-alert,
.information {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 18px;
  border-radius: 14px;
  margin-bottom: 20px;
}

.departure-alert {
  background: #fff7ed;
  color: #c2410c;
}

.information {
  background: #eff6ff;
  color: #1e40af;
}

.departure-alert ion-icon,
.information ion-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.departure-alert h3 {
  font-size: 16px;
  margin: 0 0 8px;
}

.departure-alert p,
.information p {
  font-size: 14px;
  margin: 0;
  line-height: 1.6;
}

.called-card {
  background: #ecfdf5;
  color: #047857;
  border-radius: 16px;
  text-align: center;
  padding: 25px;
  margin-bottom: 20px;
}

.called-card ion-icon {
  font-size: 45px;
}

.called-card h2 {
  font-size: 24px;
  font-weight: 700;
}

.countdown {
  background: white;
  border: 1px solid #fecaca;
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  margin-bottom: 20px;
}

.countdown ion-icon {
  font-size: 30px;
  color: #dc2626;
}

.countdown strong {
  display: block;
  font-size: 48px;
  font-weight: 800;
  color: #dc2626;
  font-variant-numeric: tabular-nums;
}

.countdown small {
  color: #64748b;
  line-height: 1.6;
}

.progress {
  height: 8px;
  border-radius: 8px;
  background: #fee2e2;
  overflow: hidden;
  margin: 20px 0;
}

.progress-value {
  height: 100%;
  background: #dc2626;
  transition: width 1s linear;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 15px 0;
  border-bottom: 1px solid #e2e8f0;
  font-size: 14px;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row span {
  color: #64748b;
}

.note {
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.simulation-card {
  background: #fffbeb;
  border: 1px dashed #f59e0b;
  color: #92400e;
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 20px;
}

.simulation-card p {
  font-size: 13px;
  line-height: 1.6;
}

.expired-card {
  background: #fef2f2;
  color: #dc2626;
  border-radius: 18px;
  padding: 30px 20px;
  text-align: center;
  margin-bottom: 22px;
}

.expired-card ion-icon {
  font-size: 65px;
}

.expired-card h2 {
  font-size: 28px;
  font-weight: 700;
}

.empty-state {
  text-align: center;
  padding: 40px 15px;
}

.empty-state ion-icon {
  font-size: 70px;
  color: #94a3b8;
}

.empty-state p {
  color: #64748b;
}

ion-button {
  --border-radius: 12px;
  min-height: 48px;
  text-transform: none;
  font-weight: 600;
}

.message {
  background: #ecfdf5;
  color: #047857;
  padding: 15px;
  border-radius: 12px;
}

.error {
  background: #fef2f2;
  color: #dc2626;
  padding: 15px;
  border-radius: 12px;
}

</style>
