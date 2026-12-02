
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

        <template v-if="ticket">

          <div class="success-header">
            <ion-icon :icon="checkmarkCircleOutline" />

            <h1>Mon ticket actif</h1>

            <p>Votre place dans la file est réservée.</p>
          </div>

          <div class="ticket-card">

            <ion-icon :icon="ticketOutline" />

            <p>Votre numéro de ticket</p>

            <h2>{{ ticket.numero }}</h2>

            <span class="status">
              {{ ticket.statut }}
            </span>

            <div class="ticket-divider"></div>

            <h3>{{ etablissement?.nom }}</h3>

            <p>{{ service?.nom }}</p>

            <small>{{ etablissement?.adresse }}</small>

          </div>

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

          <div class="details-card">

            <h2>Informations du ticket</h2>

            <div class="detail-row">
              <span>Personnes devant vous</span>
              <strong>
                {{ Math.max(0, ticket.position - 1) }}
              </strong>
            </div>

            <div class="detail-row">
              <span>Déplacement</span>
              <strong>
                {{ ticket.temps_deplacement }} min
              </strong>
            </div>

            <div class="detail-row">
              <span>Départ conseillé</span>
              <strong>
                {{
                  departConseille > 0
                    ? departConseille + ' min'
                    : 'Maintenant'
                }}
              </strong>
            </div>

            <div class="detail-row">
              <span>Report utilisé</span>
              <strong>
                {{ ticket.passage_reporte ? 'Oui' : 'Non' }}
              </strong>
            </div>

          </div>

          <div class="details-card">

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
              <ion-icon
                slot="start"
                :icon="timeOutline"
              />

              Reporter mon passage
            </ion-button>

            <p class="note">
              {{
                ticket.passage_reporte
                  ? 'Vous avez déjà utilisé votre report.'
                  : 'Vous pouvez reporter votre passage une seule fois.'
              }}
            </p>

            <ion-button
              expand="block"
              fill="outline"
              color="danger"
              :disabled="ticket.statut === 'EN_COURS'"
              @click="confirmerAnnulation"
            >
              <ion-icon
                slot="start"
                :icon="closeCircleOutline"
              />

              Annuler mon ticket
            </ion-button>

          </div>

        </template>

        <div v-else class="empty-state">

          <ion-icon :icon="ticketOutline" />

          <h1>Aucun ticket actif</h1>

          <p>
            Vous pouvez rejoindre une nouvelle
            file d'attente.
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

import { ref, computed } from 'vue';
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
  checkmarkCircleOutline,
  ticketOutline,
  peopleOutline,
  timeOutline,
  closeCircleOutline
} from 'ionicons/icons';

import { ticketService } from '../../services/ticket.service';
import { services } from '../../mocks/services';
import { etablissements } from '../../mocks/etablissements';

const router = useRouter();

const message = ref('');
const erreur = ref('');

const ticket = computed(() =>
  ticketService.getTicketActif()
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

const departConseille = computed(() =>
  ticket.value
    ? ticketService.calculerDepartConseille(ticket.value)
    : 0
);

const confirmerReport = async () => {

  const alerte = await alertController.create({

    header: 'Reporter votre passage ?',

    message:
      'Vous serez placé à la fin de la file. Votre numéro restera identique.',

    buttons: [
      {
        text: 'Retour',
        role: 'cancel'
      },
      {
        text: 'Confirmer',
        handler: () => {

          erreur.value = '';
          message.value = '';

          try {

            ticketService.reporterTicket();

            message.value =
              'Votre passage a été reporté avec succès.';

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

const confirmerAnnulation = async () => {

  const alerte = await alertController.create({

    header: 'Annuler votre ticket ?',

    message:
      "Vous perdrez votre place dans la file d'attente.",

    buttons: [
      {
        text: 'Retour',
        role: 'cancel'
      },
      {
        text: 'Confirmer',
        handler: () => {

          erreur.value = '';
          message.value = '';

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

.success-header {
  text-align: center;
  margin-bottom: 24px;
}

.success-header ion-icon {
  font-size: 65px;
  color: #059669;
}

.success-header h1 {
  font-size: 26px;
  font-weight: 700;
}

.success-header p {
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
  margin-bottom: 22px;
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
  background: white;
  color: #1d4ed8;
  border-radius: 20px;
  padding: 8px 18px;
  font-size: 12px;
  font-weight: 700;
}

.ticket-divider {
  border-top: 2px dashed #93c5fd;
  margin: 24px 0;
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
  gap: 10px;
  background: white;
  border: 1px solid #e2e8f0;
  padding: 20px 8px;
  border-radius: 16px;
}

.stat-box ion-icon {
  color: #2563eb;
  font-size: 26px;
}

.stat-box span {
  font-size: 12px;
  color: #64748b;
}

.stat-box strong {
  font-size: 26px;
  color: #2563eb;
}

.details-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 20px;
  margin-bottom: 20px;
}

.details-card h2 {
  font-size: 17px;
  font-weight: 700;
  margin-top: 0;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

ion-button {
  --border-radius: 12px;
  min-height: 48px;
  text-transform: none;
  font-weight: 600;
}

.note {
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.message {
  padding: 15px;
  border-radius: 12px;
  background: #ecfdf5;
  color: #047857;
}

.error {
  padding: 15px;
  border-radius: 12px;
  background: #fef2f2;
  color: #dc2626;
}

.empty-state {
  text-align: center;
  padding: 40px 15px;
}

.empty-state ion-icon {
  font-size: 75px;
  color: #94a3b8;
}

.empty-state p {
  color: #64748b;
  font-size: 14px;
}

</style>
