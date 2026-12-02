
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

        <ion-title>Prendre un ticket</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div
        v-if="service && etablissement"
        class="container"
      >

        <div class="establishment-info">

          <ion-icon :icon="businessOutline" />

          <div>
            <h3>{{ etablissement.nom }}</h3>
            <p>{{ etablissement.adresse }}</p>
          </div>

        </div>

        <h1>{{ service.nom }}</h1>

        <p class="subtitle">
          {{ service.description }}
        </p>

        <div
          class="status"
          :class="{ closed: !fileOuverte }"
        >

          {{
            fileOuverte
              ? '● File ouverte'
              : '● File fermée'
          }}

        </div>

        <div class="statistics">

          <div class="stat-box">

            <ion-icon :icon="peopleOutline" />

            <span>Votre future position</span>

            <strong>{{ position }}</strong>

          </div>

          <div class="stat-box">

            <ion-icon :icon="timeOutline" />

            <span>Attente estimée</span>

            <strong>{{ attente }} min</strong>

          </div>

        </div>

        <div class="form-card">

          <h2>Temps de déplacement</h2>

          <p>
            Combien de minutes vous faut-il
            pour rejoindre l'établissement ?
          </p>

          <ion-input
            v-model="tempsDeplacement"
            type="number"
            :min="0"
            :max="1440"
            placeholder="Exemple : 15"
            fill="outline"
            aria-label="Temps de déplacement"
          />

          <p class="unit">En minutes</p>

        </div>

        <div
          v-if="deplacementValide"
          class="information"
          :class="{
            warning: departConseille === 0
          }"
        >

          <ion-icon :icon="notificationsOutline" />

          <div>

            <h3>Départ conseillé</h3>

            <p v-if="departConseille > 0">

              Partez dans environ
              {{ departConseille }} minute(s).

            </p>

            <p v-else>

              Partez dès maintenant pour éviter
              de manquer votre passage.

            </p>

            <small>
              Une marge de sécurité de 5 minutes
              est prise en compte.
            </small>

          </div>

        </div>

        <div
          v-if="ticketActif"
          class="warning-box"
        >

          <h3>Vous avez déjà un ticket actif</h3>

          <p>
            Vous ne pouvez pas prendre
            plusieurs tickets simultanément.
          </p>

          <ion-button
            expand="block"
            fill="outline"
            @click="voirTicket"
          >
            Voir mon ticket
          </ion-button>

        </div>

        <p
          v-if="erreur"
          class="error-message"
        >
          {{ erreur }}
        </p>

        <p class="note">
          Le temps d'attente est une estimation
          et peut évoluer.
        </p>

      </div>

      <div
        v-else
        class="container"
      >

        <h1>Service introuvable</h1>

        <ion-button
          expand="block"
          @click="router.replace('/client')"
        >
          Retour à l'accueil
        </ion-button>

      </div>

    </ion-content>

    <ion-footer
      v-if="service && etablissement"
      class="ion-no-border"
    >

      <div class="footer">

        <ion-button
          expand="block"
          :disabled="
            !fileOuverte ||
            !deplacementValide ||
            !!ticketActif ||
            confirmationEnCours
          "
          @click="confirmerTicket"
        >

          <ion-icon
            slot="start"
            :icon="ticketOutline"
          />

          Confirmer mon ticket

        </ion-button>

      </div>

    </ion-footer>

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
  IonFooter,
  IonButton,
  IonIcon,
  IonInput
} from '@ionic/vue';

import {
  businessOutline,
  peopleOutline,
  timeOutline,
  notificationsOutline,
  ticketOutline
} from 'ionicons/icons';

import {
  services
} from '../../mocks/services';

import {
  etablissements
} from '../../mocks/etablissements';

import {
  ticketService
} from '../../services/ticket.service';

const route = useRoute();
const router = useRouter();

const tempsDeplacement =
  ref<string | number | null | undefined>('');

const erreur = ref('');
const confirmationEnCours = ref(false);

const idService = Number(
  route.params.idService
);

const service = computed(() =>
  services.find(
    s => s.id === idService
  )
);

const etablissement = computed(() =>
  etablissements.find(
    e => e.id === service.value?.id_etablissement
  )
);

const fileOuverte = computed(() =>

  !!service.value?.file_ouverte &&
  !!etablissement.value?.est_ouvert

);

const position = computed(() =>
  ticketService.calculerPosition(idService)
);

const attente = computed(() =>
  ticketService.calculerAttente(idService)
);

const deplacementValide = computed(() => {

  const valeur = tempsDeplacement.value;

  if (
    valeur == null ||
    String(valeur).trim() === ''
  ) {
    return false;
  }

  const nombre = Number(valeur);

  return (
    Number.isInteger(nombre) &&
    nombre >= 0 &&
    nombre <= 1440
  );

});

const departConseille = computed(() =>

  Math.max(
    0,
    attente.value -
    Number(tempsDeplacement.value) -
    5
  )

);

const ticketActif = computed(() =>
  ticketService.getTicketActif()
);

const lienRetour = computed(() => {

  if (!etablissement.value) {
    return '/client';
  }

  return (
    '/client/services/' +
    etablissement.value.id
  );

});

const voirTicket = () => {

  router.push({
    name: 'ClientMyTicket'
  });

};

const confirmerTicket = async () => {

  erreur.value = '';

  if (
    confirmationEnCours.value ||
    !deplacementValide.value ||
    !fileOuverte.value ||
    ticketActif.value
  ) {
    return;
  }

  confirmationEnCours.value = true;

  try {

    ticketService.prendreTicket(
      idService,
      Number(tempsDeplacement.value)
    );

    await router.replace({
      name: 'ClientMyTicket'
    });

  } catch (error) {

    erreur.value =
      error instanceof Error
        ? error.message
        : 'Une erreur est survenue.';

  } finally {

    confirmationEnCours.value = false;

  }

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

.establishment-info {
  display: flex;
  align-items: center;
  gap: 15px;
  background: #dbeafe;
  color: #1e40af;
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 25px;
}

.establishment-info ion-icon {
  font-size: 30px;
  flex-shrink: 0;
}

.establishment-info h3 {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 7px;
}

.establishment-info p {
  font-size: 13px;
  margin: 0;
}

h1 {
  font-size: 27px;
  font-weight: 700;
  margin-bottom: 12px;
}

.subtitle {
  color: #64748b;
  font-size: 14px;
}

.status {
  display: inline-block;
  background: #ecfdf5;
  color: #047857;
  border-radius: 20px;
  padding: 7px 13px;
  font-size: 12px;
  font-weight: 600;
  margin: 10px 0 20px;
}

.status.closed {
  background: #fef2f2;
  color: #dc2626;
}

.statistics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-bottom: 22px;
}

.stat-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px 8px;
}

.stat-box ion-icon {
  font-size: 27px;
  color: #2563eb;
}

.stat-box span {
  font-size: 12px;
  color: #64748b;
  text-align: center;
}

.stat-box strong {
  font-size: 27px;
  color: #2563eb;
}

.form-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 20px;
  margin-bottom: 20px;
}

.form-card h2 {
  font-size: 17px;
  font-weight: 700;
  margin-top: 0;
}

.form-card p {
  font-size: 13px;
  line-height: 1.6;
  color: #64748b;
}

ion-input {
  --background: white;
  --color: #0f172a;
  --border-color: #cbd5e1;
  --border-radius: 10px;
  min-height: 55px;
}

.unit {
  text-align: right;
  margin-bottom: 0;
}

.information {
  display: flex;
  gap: 12px;
  padding: 18px;
  border-radius: 14px;
  background: #eff6ff;
  color: #1e40af;
}

.information.warning {
  background: #fff7ed;
  color: #c2410c;
}

.information ion-icon {
  font-size: 25px;
  flex-shrink: 0;
}

.information h3 {
  font-size: 15px;
  font-weight: 700;
  margin: 0 0 8px;
}

.information p {
  font-size: 13px;
  line-height: 1.5;
  margin: 0 0 8px;
}

.information small {
  font-size: 11px;
}

.warning-box {
  background: #fff7ed;
  color: #c2410c;
  padding: 18px;
  border-radius: 14px;
  margin-top: 18px;
}

.warning-box h3 {
  font-size: 16px;
}

.warning-box p {
  font-size: 14px;
}

.error-message {
  color: #dc2626;
  font-size: 14px;
}

.note {
  color: #64748b;
  font-size: 12px;
  text-align: center;
  line-height: 1.6;
  margin-top: 22px;
}

ion-footer {
  background: white;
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

ion-button {
  --background: #2563eb;
  --border-radius: 12px;
  height: 50px;
  font-weight: 600;
  text-transform: none;
}

ion-button[fill="outline"] {
  --background: transparent;
  --color: #2563eb;
  --border-color: #2563eb;
}

</style>
