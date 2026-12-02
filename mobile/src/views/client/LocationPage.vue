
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

        <ion-title>Choisir un lieu</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <div class="progress">
          <div class="step active"></div>
          <div class="step active"></div>
          <div class="step"></div>
          <div class="step"></div>
        </div>

        <p class="step-text">
          Étape 2 sur 4
        </p>

        <div
          v-if="categorie"
          class="category-box"
          :style="{
            background: categorie.background,
            color: categorie.couleur
          }"
        >

          <ion-icon :icon="businessOutline" />

          <div>
            <span>Catégorie sélectionnée</span>
            <h3>{{ categorie.nom }}</h3>
          </div>

          <ion-icon :icon="checkmarkCircleOutline" />

        </div>

        <h1>Où souhaitez-vous aller ?</h1>

        <p class="subtitle">
          Sélectionnez votre ville et votre quartier
          pour trouver les établissements disponibles.
        </p>

        <div class="form-card">

          <label>Ville</label>

          <ion-select
            v-model="ville"
            placeholder="Sélectionner une ville"
            interface="action-sheet"
            fill="outline"
            aria-label="Ville"
            @ionChange="quartier = ''"
          >

            <ion-select-option
              v-for="v in villes"
              :key="v"
              :value="v"
            >
              {{ v }}
            </ion-select-option>

          </ion-select>

          <label>Quartier</label>

          <ion-select
            v-model="quartier"
            placeholder="Sélectionner un quartier"
            interface="action-sheet"
            fill="outline"
            aria-label="Quartier"
            :disabled="!ville"
          >

            <ion-select-option
              v-for="q in quartiers"
              :key="q"
              :value="q"
            >
              {{ q }}
            </ion-select-option>

          </ion-select>

        </div>

        <div
          v-if="ville && quartier"
          class="summary"
        >

          <ion-icon :icon="locationOutline" />

          <div>
            <h3>Lieu sélectionné</h3>
            <p>{{ quartier }}, {{ ville }}</p>
          </div>

        </div>

        <div class="information">

          <ion-icon
            :icon="informationCircleOutline"
          />

          <p>
            Nous afficherons les établissements
            correspondant à votre catégorie
            et à votre localisation.
          </p>

        </div>

      </div>

    </ion-content>

    <ion-footer class="ion-no-border">

      <div class="footer">

        <ion-button
          expand="block"
          :disabled="!categorie || !ville || !quartier"
          @click="continuer"
        >
          Voir les établissements

          <ion-icon
            slot="end"
            :icon="arrowForwardOutline"
          />

        </ion-button>

      </div>

    </ion-footer>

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
  IonContent,
  IonFooter,
  IonButtons,
  IonBackButton,
  IonButton,
  IonIcon,
  IonSelect,
  IonSelectOption
} from '@ionic/vue';

import {
  businessOutline,
  checkmarkCircleOutline,
  locationOutline,
  informationCircleOutline,
  arrowForwardOutline
} from 'ionicons/icons';

import { categories } from '../../mocks/categories';
import { lieux } from '../../mocks/lieux';

const route = useRoute();
const router = useRouter();

const ville = ref('');
const quartier = ref('');

const categorie = computed(() => {
  const id = Number(route.params.idCategorie);

  return categories.find(c => c.id === id);
});

const villes = computed(() => {
  return [...new Set(
    lieux.map(l => l.ville)
  )];
});

const quartiers = computed(() => {
  return lieux
    .filter(l => l.ville === ville.value)
    .map(l => l.quartier);
});


const continuer = () => {

  const lieu = lieux.find(
    l =>
      l.ville === ville.value &&
      l.quartier === quartier.value
  );

  if (!categorie.value || !lieu) {
    return;
  }

  router.push({
    name: 'ClientEstablishments',
    params: {
      idCategorie: categorie.value.id,
      idLieu: lieu.id
    }
  });

   alert(
    'Catégorie : ' + categorie.value.nom +
    '\nVille : ' + ville.value +
    '\nQuartier : ' + quartier.value +
    '\nIdentifiant du lieu : ' + lieu.id
  );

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
  border-radius: 8px;
  background: #e2e8f0;
}

.step.active {
  background: #2563eb;
}

.step-text {
  color: #64748b;
  font-size: 12px;
  margin-bottom: 25px;
}

.category-box {
  display: flex;
  align-items: center;
  padding: 18px;
  border-radius: 16px;
  gap: 15px;
  margin-bottom: 30px;
}

.category-box ion-icon {
  font-size: 28px;
  flex-shrink: 0;
}

.category-box div {
  flex: 1;
}

.category-box span {
  font-size: 12px;
}

.category-box h3 {
  font-size: 18px;
  font-weight: 700;
  margin: 5px 0 0;
}

h1 {
  font-size: 27px;
  font-weight: 700;
  margin-bottom: 12px;
}

.subtitle {
  color: #64748b;
  font-size: 14px;
  line-height: 1.7;
  margin-bottom: 28px;
}

.form-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 20px;
}

label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 10px;
}

ion-select {
  --background: #ffffff;
  --color: #0f172a;
  --border-color: #cbd5e1;
  --border-radius: 12px;
  --placeholder-color: #64748b;
  min-height: 55px;
  margin-bottom: 22px;
}

ion-select:last-child {
  margin-bottom: 0;
}

.summary {
  display: flex;
  align-items: center;
  gap: 15px;
  background: #ecfdf5;
  color: #047857;
  border-radius: 14px;
  padding: 18px;
  margin-top: 22px;
}

.summary ion-icon {
  font-size: 28px;
}

.summary h3 {
  font-size: 14px;
  font-weight: 700;
  margin: 0 0 6px;
}

.summary p {
  font-size: 13px;
  margin: 0;
}

.information {
  display: flex;
  gap: 12px;
  background: #eff6ff;
  border-radius: 14px;
  padding: 16px;
  margin-top: 22px;
  color: #1e40af;
}

.information ion-icon {
  font-size: 23px;
  flex-shrink: 0;
}

.information p {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
}

.footer {
  max-width: 650px;
  margin: auto;
  padding: 16px 20px;
  padding-bottom: max(
    16px,
    env(safe-area-inset-bottom)
  );
}

ion-footer {
  background: white;
}

ion-button {
  --background: #2563eb;
  --border-radius: 12px;
  height: 52px;
  font-weight: 600;
  text-transform: none;
}

</style>
