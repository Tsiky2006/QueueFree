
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

        <ion-title>Statistiques</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Statistiques et historique</h1>

        <p>{{ etablissement?.nom }}</p>

        <div class="statistics">

          <div
            v-for="stat in statistiques"
            :key="stat.nom"
            class="card"
          >

            <strong :style="{ color: stat.couleur }">

              {{ stat.valeur }}

            </strong>

            <span>{{ stat.nom }}</span>

          </div>

        </div>

        <h2>Historique des tickets</h2>

        <ion-select
          v-model="filtre"
          fill="outline"
          interface="popover"
        >

          <ion-select-option value="TOUS">
            Tous les tickets
          </ion-select-option>

          <ion-select-option value="EN_ATTENTE">
            En attente
          </ion-select-option>

          <ion-select-option value="APPELE">
            Appelés
          </ion-select-option>

          <ion-select-option value="EN_COURS">
            En cours
          </ion-select-option>

          <ion-select-option value="TERMINE">
            Terminés
          </ion-select-option>

          <ion-select-option value="ANNULE">
            Annulés
          </ion-select-option>

          <ion-select-option value="EXPIRE">
            Expirés
          </ion-select-option>

        </ion-select>

        <div
          v-for="ticket in historique"
          :key="ticket.id"
          class="ticket"
        >

          <div class="row">

            <strong>{{ ticket.numero }}</strong>

            <span
              class="status"
              :class="ticket.statut.toLowerCase()"
            >
              {{ ticket.statut }}
            </span>

          </div>

          <p>{{ nomService(ticket.id_service) }}</p>

          <small>
            {{ new Date(ticket.date_creation)
                .toLocaleString('fr-FR') }}
          </small>

        </div>

        <div
          v-if="historique.length === 0"
          class="empty"
        >

          <ion-icon :icon="statsChartOutline" />

          <h2>Aucun ticket trouvé</h2>

          <p>Les activités apparaîtront ici.</p>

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
  IonSelect,
  IonSelectOption,
  IonIcon
} from '@ionic/vue';

import { statsChartOutline } from 'ionicons/icons';

import { managerService } from '../../services/manager.service';

import { utilisateurConnecte } from '../../services/auth.service';

const filtre = ref('TOUS');

const etablissement = computed(() =>

  utilisateurConnecte.value?.role === 'MANAGER'

    ? managerService.getEtablissement()

    : undefined

);

const services = computed(() =>

  utilisateurConnecte.value?.role === 'MANAGER'

    ? managerService.getServices()

    : []

);

const statistiques = computed(() => {

  if (utilisateurConnecte.value?.role !== 'MANAGER') {
    return [];
  }

  const stats = managerService.getStatistiques();

  return [

    {
      nom: 'Total des tickets',
      valeur: stats.tickets_total,
      couleur: '#2563eb'
    },

    {
      nom: 'Tickets actifs',
      valeur: stats.tickets_actifs,
      couleur: '#2563eb'
    },

    {
      nom: 'Tickets terminés',
      valeur: stats.tickets_termines,
      couleur: '#059669'
    },

    {
      nom: 'Tickets annulés',
      valeur: stats.tickets_annules,
      couleur: '#dc2626'
    },

    {
      nom: 'Tickets expirés',
      valeur: stats.tickets_expires,
      couleur: '#d97706'
    }

  ];

});

const historique = computed(() => {

  if (utilisateurConnecte.value?.role !== 'MANAGER') {
    return [];
  }

  return managerService.getTickets()

    .filter(t =>

      filtre.value === 'TOUS' ||
      t.statut === filtre.value

    )

    .sort((a, b) =>

      new Date(b.date_creation).getTime() -
      new Date(a.date_creation).getTime()

    );

});

const nomService = (id: number) =>

  services.value.find(s => s.id === id)?.nom
    ?? 'Service inconnu';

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

h2 {
  font-size: 19px;
  font-weight: 700;
  margin: 25px 0 15px;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 13px;
}

.card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 15px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.card strong {
  font-size: 30px;
}

.card span {
  color: #64748b;
  font-size: 12px;
}

ion-select {
  --border-radius: 10px;
  --border-color: #cbd5e1;
  --background: white;
  --color: #0f172a;
  margin-bottom: 20px;
}

.ticket {
  background: white;
  border: 1px solid #e2e8f0;
  padding: 18px;
  border-radius: 14px;
  margin-bottom: 12px;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.status {
  background: #eff6ff;
  color: #2563eb;
  font-size: 11px;
  padding: 7px 11px;
  border-radius: 20px;
}

.status.termine {
  background: #ecfdf5;
  color: #047857;
}

.status.annule {
  background: #fef2f2;
  color: #dc2626;
}

.status.expire {
  background: #fffbeb;
  color: #b45309;
}

p,
small {
  color: #64748b;
  font-size: 13px;
}

.empty {
  padding: 35px 10px;
  text-align: center;
}

.empty ion-icon {
  font-size: 60px;
  color: #94a3b8;
}

</style>
