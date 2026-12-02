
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

        <ion-title>Historique</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content>
      <div class="container">

        <h1>Mes tickets</h1>

        <p class="subtitle">
          Retrouvez toutes vos réservations.
        </p>

        <ion-segment v-model="filtre">

          <ion-segment-button value="TOUS">
            <ion-label>Tous</ion-label>
          </ion-segment-button>

          <ion-segment-button value="TERMINE">
            <ion-label>Terminés</ion-label>
          </ion-segment-button>

          <ion-segment-button value="ANNULE">
            <ion-label>Annulés</ion-label>
          </ion-segment-button>

        </ion-segment>

        <div
          v-for="ticket in historique"
          :key="ticket.id"
          class="ticket-card"
        >

          <div class="card-header">

            <ion-icon :icon="ticketOutline" />

            <strong>{{ ticket.numero }}</strong>

            <span
              class="status"
              :class="ticket.statut.toLowerCase()"
            >
              {{ ticket.statut }}
            </span>

          </div>

          <h2>
            {{ nomEtablissement(ticket.id_etablissement) }}
          </h2>

          <p>{{ nomService(ticket.id_service) }}</p>

          <p class="date">
            {{ formaterDate(ticket.date_creation) }}
          </p>

          <ion-button
            v-if="
              ['EN_ATTENTE', 'APPELE', 'EN_COURS']
                .includes(ticket.statut)
            "
            expand="block"
            fill="outline"
            @click="router.push('/client/ticket')"
          >
            Voir mon ticket
          </ion-button>

        </div>

        <div
          v-if="historique.length === 0"
          class="empty-state"
        >

          <ion-icon :icon="receiptOutline" />

          <h2>Aucun ticket trouvé</h2>

          <p>Votre historique apparaîtra ici.</p>

        </div>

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
  IonSegment,
  IonSegmentButton,
  IonLabel
} from '@ionic/vue';

import {
  ticketOutline,
  receiptOutline
} from 'ionicons/icons';

import { ticketService } from '../../services/ticket.service';

import { etablissements } from '../../mocks/etablissements';
import { services } from '../../mocks/services';

const router = useRouter();

const filtre = ref('TOUS');

const historique = computed(() => {

  const liste = ticketService.getHistorique();

  if (filtre.value === 'TOUS') {
    return liste;
  }

  return liste.filter(
    t => t.statut === filtre.value
  );
});

const nomEtablissement = (id: number) =>
  etablissements.find(e => e.id === id)?.nom
  ?? 'Établissement';

const nomService = (id: number) =>
  services.find(s => s.id === id)?.nom
  ?? 'Service';

const formaterDate = (date: string) =>
  new Date(date).toLocaleString('fr-FR');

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

h1 {
  font-size: 27px;
  font-weight: 700;
}

.subtitle {
  color: #64748b;
  font-size: 14px;
}

ion-segment {
  margin: 20px 0;
}

.ticket-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 18px;
  margin-bottom: 15px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e2e8f0;
}

.card-header ion-icon {
  color: #2563eb;
  font-size: 24px;
}

.status {
  margin-left: auto;
  padding: 6px 10px;
  border-radius: 20px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 11px;
  font-weight: 600;
}

.status.annule {
  color: #dc2626;
  background: #fef2f2;
}

.status.termine {
  color: #047857;
  background: #ecfdf5;
}

.status.expire {
  color: #b45309;
  background: #fffbeb;
}

.ticket-card h2 {
  font-size: 18px;
  font-weight: 700;
}

.ticket-card p {
  color: #64748b;
  font-size: 14px;
}

.ticket-card .date {
  font-size: 12px;
}

ion-button {
  --border-radius: 10px;
  text-transform: none;
}

.empty-state {
  text-align: center;
  padding: 60px 15px;
}

.empty-state ion-icon {
  font-size: 65px;
  color: #94a3b8;
}

.empty-state p {
  color: #64748b;
}

</style>
