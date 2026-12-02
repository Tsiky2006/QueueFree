
<template>
  <ion-page>

    <ion-header class="ion-no-border">
      <ion-toolbar>

        <ion-buttons slot="start">
          <ion-back-button
            :default-href="lienRetour"
            text=""
          />
        </ion-buttons>

        <ion-title>
          Services disponibles
        </ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <div class="progress">
          <div class="step"></div>
          <div class="step"></div>
          <div class="step"></div>
          <div class="step"></div>
        </div>

        <p class="step-text">
          Étape 4 sur 4
        </p>

        <div
          v-if="etablissement"
          class="establishment-info"
        >

          <ion-icon :icon="businessOutline" />

          <div>
            <span>Établissement sélectionné</span>
            <h3>{{ etablissement.nom }}</h3>
            <p>{{ etablissement.adresse }}</p>
          </div>

          <ion-icon :icon="checkmarkCircleOutline" />

        </div>

        <h1>Choisir un service</h1>

        <p class="subtitle">
          Sélectionnez le service dont vous avez
          besoin et consultez le temps d'attente.
        </p>

        <ion-searchbar
          v-model="recherche"
          placeholder="Rechercher un service"
          :debounce="200"
        />

        <p class="result-count">
          {{ servicesFiltres.length }}
          service(s) trouvé(s)
        </p>

        <div
          v-for="service in servicesFiltres"
          :key="service.id"
          class="service-card"
        >

          <div class="card-header">

            <div class="icon-box">
              <ion-icon :icon="fileTrayOutline" />
            </div>

            <div class="card-title">
              <h2>{{ service.nom }}</h2>
              <p>{{ service.description }}</p>
            </div>

          </div>

          <div
            class="status"
            :class="{
              open: serviceDisponible(service),
              closed: !serviceDisponible(service)
            }"
          >

            <span class="status-dot"></span>

            {{
              serviceDisponible(service)
                ? 'File ouverte'
                : 'File fermée'
            }}

          </div>

          <div
            v-if="serviceDisponible(service)"
            class="statistics"
          >

            <div class="stat-box">

              <ion-icon :icon="peopleOutline" />

              <span>En attente</span>

              <strong>
                {{
                  ticketService.getNombreEnAttente(
                    service.id
                  )
                }}
              </strong>

              <small>personne(s)</small>

            </div>

            <div class="stat-box">

              <ion-icon :icon="timeOutline" />

              <span>Attente estimée</span>

              <strong>
                {{
                  ticketService.calculerAttente(
                    service.id
                  )
                }}
              </strong>

              <small>minutes</small>

            </div>

          </div>

          <ion-button
            expand="block"
            :disabled="!serviceDisponible(service)"
            @click="choisirService(service)"
          >

            {{
              serviceDisponible(service)
                ? 'Choisir ce service'
                : 'Service indisponible'
            }}

            <ion-icon
              v-if="serviceDisponible(service)"
              slot="end"
              :icon="arrowForwardOutline"
            />

          </ion-button>

        </div>

        <div
          v-if="servicesFiltres.length === 0"
          class="empty-state"
        >

          <ion-icon :icon="fileTrayOutline" />

          <h2>Aucun service trouvé</h2>

          <p>
            Aucun service ne correspond
            à votre recherche.
          </p>

          <ion-button
            fill="outline"
            @click="router.replace(lienRetour)"
          >
            Retour aux établissements
          </ion-button>

        </div>

        <p v-if="erreur" class="error-message">
          {{ erreur }}
        </p>

      </div>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { ref, computed } from 'vue';

import {
  useRoute,
  useRouter
} from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonButtons,
  IonBackButton,
  IonContent,
  IonIcon,
  IonButton,
  IonSearchbar
} from '@ionic/vue';

import {
  businessOutline,
  checkmarkCircleOutline,
  fileTrayOutline,
  peopleOutline,
  timeOutline,
  arrowForwardOutline
} from 'ionicons/icons';

import {
  etablissements
} from '../../mocks/etablissements';

import {
  services
} from '../../mocks/services';

import type {
  Service
} from '../../types/service';

import {
  ticketService
} from '../../services/ticket.service';

const route = useRoute();
const router = useRouter();

const recherche = ref('');
const erreur = ref('');

const idEtablissement = Number(
  route.params.idEtablissement
);

const etablissement = computed(() =>
  etablissements.find(
    e => e.id === idEtablissement
  )
);

const lienRetour = computed(() => {

  if (!etablissement.value) {
    return '/client';
  }

  return (
    '/client/establishments/' +
    etablissement.value.id_categorie +
    '/' +
    etablissement.value.id_lieu
  );

});

const servicesFiltres = computed(() => {

  const texte = (recherche.value ?? '')
    .toLowerCase()
    .trim();

  return services.filter(service =>

    service.id_etablissement === idEtablissement &&

    (
      service.nom.toLowerCase().includes(texte) ||
      service.description.toLowerCase().includes(texte)
    )

  );

});

const serviceDisponible = (
  service: Service
): boolean => {

  return (
    !!etablissement.value?.est_ouvert &&
    service.file_ouverte
  );

};

// NAVIGATION VERS LA PAGE PRENDRE UN TICKET

const choisirService = async (
  service: Service
) => {

  erreur.value = '';

  console.log('Service sélectionné :', service.id);

  if (!serviceDisponible(service)) {
    return;
  }

  try {

    const resultat = await router.push({
      name: 'ClientTakeTicket',
      params: {
        idService: String(service.id)
      }
    });

    if (resultat) {
      console.error(resultat);
      erreur.value = 'Navigation non effectuée.';
    }

  } catch (error) {

    console.error(
      'Erreur de navigation :',
      error
    );

    erreur.value =
      "Impossible d'ouvrir la page de prise de ticket.";

  }

};

</script>

<style scoped>

ion-content {
  --background: #f8fafc;
}

ion-toolbar {
  --background: #ffffff;
  --color: #0f172a;
}

ion-title {
  font-size: 18px;
  font-weight: 600;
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

.progress {
  display: flex;
  gap: 7px;
  margin-bottom: 10px;
}

.step {
  height: 5px;
  flex: 1;
  background: #2563eb;
  border-radius: 8px;
}

.step-text {
  color: #64748b;
  font-size: 12px;
  margin-bottom: 25px;
}

.establishment-info {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 18px;
  background: #dbeafe;
  color: #1e40af;
  border-radius: 16px;
  margin-bottom: 28px;
}

.establishment-info div {
  flex: 1;
}

.establishment-info ion-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.establishment-info span {
  font-size: 12px;
}

.establishment-info h3 {
  font-size: 18px;
  font-weight: 700;
  margin: 6px 0;
}

.establishment-info p {
  font-size: 13px;
  margin: 0;
}

h1 {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 12px;
}

.subtitle {
  font-size: 14px;
  line-height: 1.6;
  color: #64748b;
  margin-bottom: 20px;
}

ion-searchbar {
  padding: 0;
  --background: white;
  --color: #0f172a;
  --placeholder-color: #64748b;
  --border-radius: 12px;
  --box-shadow: none;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
}

.result-count {
  color: #64748b;
  font-size: 13px;
  margin: 20px 0 14px;
}

.service-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 18px;
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.icon-box {
  width: 50px;
  height: 50px;
  flex-shrink: 0;
  background: #eff6ff;
  color: #2563eb;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-box ion-icon {
  font-size: 27px;
}

.card-title {
  flex: 1;
}

.card-title h2 {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 6px;
}

.card-title p {
  font-size: 13px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border-radius: 20px;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 15px;
}

.status.open {
  color: #047857;
  background: #ecfdf5;
}

.status.closed {
  color: #dc2626;
  background: #fef2f2;
}

.status-dot {
  width: 7px;
  height: 7px;
  background: currentColor;
  border-radius: 50%;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;
}

.stat-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  background: #f8fafc;
  border-radius: 12px;
  padding: 14px 8px;
}

.stat-box ion-icon {
  font-size: 22px;
  color: #2563eb;
}

.stat-box span {
  font-size: 12px;
  color: #64748b;
}

.stat-box strong {
  font-size: 24px;
}

.stat-box small {
  color: #64748b;
  font-size: 11px;
}

ion-button {
  --background: #2563eb;
  --border-radius: 11px;
  height: 45px;
  font-weight: 600;
  text-transform: none;
}

.empty-state {
  text-align: center;
  padding: 50px 20px;
}

.empty-state > ion-icon {
  font-size: 60px;
  color: #94a3b8;
}

.empty-state h2 {
  font-size: 20px;
  font-weight: 700;
}

.empty-state p {
  font-size: 14px;
  color: #64748b;
}

.empty-state ion-button {
  --background: transparent;
  --color: #2563eb;
  --border-color: #2563eb;
}

.error-message {
  color: #dc2626;
  font-size: 14px;
}

</style>
