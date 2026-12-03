
<template>
  <ion-page>

    <ion-header>
      <ion-toolbar>

        <ion-buttons slot="start">
          <ion-back-button
            default-href="/manager"
            text=""
          />
        </ion-buttons>

        <ion-title>Files d'attente</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Suivi des files</h1>

        <p>Consultez les files de votre établissement.</p>

        <div
          v-for="service in services"
          :key="service.id"
          class="card"
        >

          <div class="row">

            <h2>{{ service.nom }}</h2>

            <span
              :class="service.file_ouverte
                ? 'open'
                : 'closed'"
            >
              {{ service.file_ouverte
                  ? 'Ouverte'
                  : 'Fermée' }}
            </span>

          </div>

          <p>

            Responsable :
            {{ nomResponsable(service.id) }}

          </p>

          <div class="statistics">

            <div>

              <strong>
                {{ ticketService.getNombreEnAttente(service.id) }}
              </strong>

              <span>En attente</span>

            </div>

            <div>

              <strong>
                {{ ticketService.calculerAttente(service.id) }} min
              </strong>

              <span>Attente estimée</span>

            </div>

          </div>

          <ion-button
            expand="block"
            fill="outline"
            @click="ouvrirDetails(service.id)"
          >

            {{ serviceSelectionne === service.id
                ? 'Masquer les tickets'
                : 'Voir les tickets' }}

          </ion-button>

          <div v-if="serviceSelectionne === service.id">

            <p v-if="service.nombre_en_attente > 0">
              {{ service.nombre_en_attente }}
              client(s) fictif(s) initialement en attente.
            </p>

            <div
              v-for="ticket in ticketsDuService(service.id)"
              :key="ticket.id"
              class="ticket"
            >

              <div class="row">

                <strong>{{ ticket.numero }}</strong>

                <span>{{ ticket.statut }}</span>

              </div>

              <p v-if="ticket.statut === 'EN_ATTENTE'">

                Position : {{ ticket.position }}

              </p>

            </div>

            <p
              v-if="ticketsDuService(service.id).length === 0"
            >
              Aucun ticket individuel enregistré.
            </p>

          </div>

        </div>

      </div>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { ref, computed } from 'vue';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonButtons,
  IonBackButton,
  IonContent,
  IonButton
} from '@ionic/vue';

import { managerService } from '../../services/manager.service';

import { ticketService } from '../../services/ticket.service';

import { utilisateurConnecte } from '../../services/auth.service';

const serviceSelectionne = ref<number | null>(null);

const services = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getServices()
    : []
);

const affectations = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getAffectations()
    : []
);

const responsables = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getResponsables()
    : []
);

const tickets = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getTickets()
    : []
);

const nomResponsable = (idService: number) => {

  const affectation = affectations.value.find(
    a => a.id_service === idService
  );

  const responsable = responsables.value.find(
    r => r.id === affectation?.id_responsable
  );

  return responsable

    ? `${responsable.prenom} ${responsable.nom}`

    : 'Non affecté';
};

const ticketsDuService = (idService: number) =>

  tickets.value.filter(

    t =>
      t.id_service === idService &&
      ['EN_ATTENTE', 'APPELE', 'EN_COURS']
        .includes(t.statut)

  );

const ouvrirDetails = (id: number) => {

  serviceSelectionne.value =

    serviceSelectionne.value === id
      ? null
      : id;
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
  font-size: 26px;
  font-weight: 700;
}

.card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 18px;
}

h2 {
  font-size: 17px;
  font-weight: 700;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.open,
.closed {
  padding: 7px 12px;
  border-radius: 20px;
  font-size: 12px;
}

.open {
  color: #047857;
  background: #ecfdf5;
}

.closed {
  color: #dc2626;
  background: #fef2f2;
}

p {
  color: #64748b;
  font-size: 14px;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin: 20px 0;
}

.statistics div {
  background: #eff6ff;
  padding: 15px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.statistics strong {
  color: #2563eb;
  font-size: 24px;
}

.statistics span {
  color: #64748b;
  font-size: 12px;
}

.ticket {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 14px;
  margin-top: 12px;
}

.ticket span {
  font-size: 12px;
  color: #2563eb;
}

ion-button {
  --border-radius: 10px;
  text-transform: none;
}

</style>
