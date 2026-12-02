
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
          Établissements
        </ion-title>

      </ion-toolbar>

    </ion-header>

    <ion-content>

      <div class="container">

        <!-- PROGRESSION -->

        <div class="progress">
          <div class="step active"></div>
          <div class="step active"></div>
          <div class="step active"></div>
          <div class="step"></div>
        </div>

        <p class="step-text">
          Étape 3 sur 4
        </p>

        <!-- CATEGORIE ET LIEU -->

        <div
          v-if="categorie && lieu"
          class="location-card"
        >

          <ion-icon :icon="locationOutline" />

          <div>
            <h3>{{ categorie.nom }}</h3>

            <p>
              {{ lieu.quartier }}, {{ lieu.ville }}
            </p>
          </div>

          <ion-icon :icon="checkmarkCircleOutline" />

        </div>

        <!-- TITRE -->

        <h1>Choisir un établissement</h1>

        <p class="subtitle">
          Sélectionnez l'établissement dans lequel
          vous souhaitez prendre un ticket.
        </p>

        <!-- RECHERCHE -->

        <ion-searchbar
          v-model="recherche"
          placeholder="Rechercher un établissement"
          :debounce="200"
        />

        <p class="result-count">
          {{ etablissementsFiltres.length }}
          établissement(s) trouvé(s)
        </p>

        <!-- LISTE DES ETABLISSEMENTS -->

        <div
          v-for="etablissement in etablissementsFiltres"
          :key="etablissement.id"
          class="establishment-card"
        >

          <div class="card-header">

            <div class="icon-box">

              <ion-icon :icon="iconeCategorie" />

            </div>

            <div class="card-title">

              <h2>{{ etablissement.nom }}</h2>

              <p>{{ etablissement.adresse }}</p>

            </div>

          </div>

          <p class="description">
            {{ etablissement.description }}
          </p>

          <div
            class="status"
            :class="{
              'open': etablissement.est_ouvert,
              'closed': !etablissement.est_ouvert
            }"
          >

            <span class="status-dot"></span>

            {{
              etablissement.est_ouvert
                ? 'Ouvert'
                : 'Fermé'
            }}

          </div>

          <ion-button
            expand="block"
            :disabled="!etablissement.est_ouvert"
            @click="choisirEtablissement(etablissement)"
          >

            Voir les services

            <ion-icon
              slot="end"
              :icon="arrowForwardOutline"
            />

          </ion-button>

        </div>

        <!-- AUCUN RESULTAT -->

        <div
          v-if="etablissementsFiltres.length === 0"
          class="empty-state"
        >

          <ion-icon :icon="businessOutline" />

          <h2>Aucun établissement trouvé</h2>

          <p>
            Aucun établissement ne correspond
            à votre sélection ou à votre recherche.
          </p>

          <ion-button
            fill="outline"
            @click="modifierLieu"
          >
            Modifier le lieu
          </ion-button>

        </div>

      </div>

    </ion-content>

  </ion-page>

</template>

<script setup lang="ts">

import { ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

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
  medkitOutline,
  fitnessOutline,
  libraryOutline,
  locationOutline,
  checkmarkCircleOutline,
  arrowForwardOutline
} from 'ionicons/icons';

import { categories } from '../../mocks/categories';
import { lieux } from '../../mocks/lieux';
import { etablissements } from '../../mocks/etablissements';

import type {
  Etablissement
} from '../../types/etablissement';

const route = useRoute();
const router = useRouter();

const recherche = ref('');

// IDENTIFIANTS RECUS DEPUIS LA ROUTE

const idCategorie = computed(() => {
  return Number(route.params.idCategorie);
});

const idLieu = computed(() => {
  return Number(route.params.idLieu);
});

// CATEGORIE SELECTIONNEE

const categorie = computed(() => {
  return categories.find(
    c => c.id === idCategorie.value
  );
});

// LIEU SELECTIONNE

const lieu = computed(() => {
  return lieux.find(
    l => l.id === idLieu.value
  );
});

// ICONE DE LA CATEGORIE

const iconeCategorie = computed(() => {

  switch (idCategorie.value) {

    case 1:
      return businessOutline;

    case 2:
      return medkitOutline;

    case 3:
      return fitnessOutline;

    case 4:
      return libraryOutline;

    default:
      return businessOutline;

  }

});

// LIEN DE RETOUR

const lienRetour = computed(() => {

  if (!categorie.value) {
    return '/client';
  }

  return '/client/location/' + idCategorie.value;

});

// FILTRAGE DES ETABLISSEMENTS

const etablissementsFiltres = computed(() => {

  const texte = recherche.value
    .toLowerCase()
    .trim();

  return etablissements.filter(e => {

    const memeCategorie =
      e.id_categorie === idCategorie.value;

    const memeLieu =
      e.id_lieu === idLieu.value;

    const correspondRecherche =
      e.nom.toLowerCase().includes(texte) ||
      e.description.toLowerCase().includes(texte) ||
      e.adresse.toLowerCase().includes(texte);

    return (
      memeCategorie &&
      memeLieu &&
      correspondRecherche
    );

  });

});

// SELECTION D'UN ETABLISSEMENT


const choisirEtablissement = (
  etablissement: Etablissement
) => {

  if (!etablissement.est_ouvert) {
    return;
  }

  router.push({
    name: 'ClientServices',
    params: {
      idEtablissement: etablissement.id
    }
  });

};


// MODIFIER LE LIEU

const modifierLieu = () => {

  router.replace(lienRetour.value);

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
  background: #e2e8f0;
  border-radius: 8px;
}

.step.active {
  background: #2563eb;
}

.step-text {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 25px;
}

.location-card {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 18px;
  background: #dbeafe;
  color: #1e40af;
  border-radius: 16px;
  margin-bottom: 28px;
}

.location-card div {
  flex: 1;
}

.location-card ion-icon {
  font-size: 27px;
  flex-shrink: 0;
}

.location-card h3 {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 6px;
}

.location-card p {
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
  color: #64748b;
  line-height: 1.6;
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

.establishment-card {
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
}

.icon-box {
  width: 55px;
  height: 55px;
  flex-shrink: 0;
  border-radius: 14px;
  background: #eff6ff;
  color: #2563eb;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-box ion-icon {
  font-size: 29px;
}

.card-title {
  flex: 1;
}

.card-title h2 {
  color: #0f172a;
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 6px;
}

.card-title p {
  font-size: 12px;
  color: #64748b;
  margin: 0;
}

.description {
  font-size: 14px;
  line-height: 1.6;
  color: #64748b;
  margin: 16px 0;
}

.status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border-radius: 20px;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 14px;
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
  border-radius: 50%;
  background: currentColor;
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
  font-size: 65px;
  color: #94a3b8;
}

.empty-state h2 {
  font-size: 20px;
  font-weight: 700;
}

.empty-state p {
  color: #64748b;
  font-size: 14px;
  line-height: 1.6;
}

.empty-state ion-button {
  --background: transparent;
  --color: #2563eb;
  --border-color: #2563eb;
}

</style>
