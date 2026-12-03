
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

        <ion-title>Affectations</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Gestion des affectations</h1>

        <div class="card">

          <h2>Nouvelle affectation</h2>

          <label>Responsable</label>

          <ion-select
            v-model="idResponsable"
            interface="popover"
            fill="outline"
            placeholder="Choisir un responsable"
          >

            <ion-select-option
              v-for="r in responsables"
              :key="r.id"
              :value="r.id"
            >

              {{ r.prenom }} {{ r.nom }}

            </ion-select-option>

          </ion-select>

          <label>Service</label>

          <ion-select
            v-model="idService"
            interface="popover"
            fill="outline"
            placeholder="Choisir un service"
          >

            <ion-select-option
              v-for="s in servicesDisponibles"
              :key="s.id"
              :value="s.id"
            >
              {{ s.nom }}
            </ion-select-option>

          </ion-select>

          <p
            v-if="servicesDisponibles.length === 0"
            class="muted"
          >
            Tous les services possèdent déjà un responsable.
          </p>

          <ion-button
            expand="block"
            :disabled="
              idResponsable === null ||
              idService === null
            "
            @click="affecter"
          >
            Affecter le responsable
          </ion-button>

        </div>

        <p v-if="message" class="success">
          {{ message }}
        </p>

        <p v-if="erreur" class="error">
          {{ erreur }}
        </p>

        <h2>Affectations existantes</h2>

        <div
          v-for="a in affectations"
          :key="a.id"
          class="card"
        >

          <h2>
            {{ nomResponsable(a.id_responsable) }}
          </h2>

          <p>
            Service : {{ nomService(a.id_service) }}
          </p>

          <ion-button
            expand="block"
            fill="outline"
            color="danger"
            @click="supprimer(a.id)"
          >
            Retirer l'affectation
          </ion-button>

        </div>

        <p v-if="affectations.length === 0">
          Aucune affectation enregistrée.
        </p>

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
  IonButton,
  alertController
} from '@ionic/vue';

import { managerService } from '../../services/manager.service';

import { utilisateurConnecte } from '../../services/auth.service';

const idResponsable = ref<number | null>(null);

const idService = ref<number | null>(null);

const message = ref('');
const erreur = ref('');

const responsables = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getResponsables()
    : []
);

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

const servicesDisponibles = computed(() =>

  services.value.filter(s =>

    !affectations.value.some(
      a => a.id_service === s.id
    )

  )

);

const nomResponsable = (id: number) => {

  const r = responsables.value.find(
    r => r.id === id
  );

  return r
    ? `${r.prenom} ${r.nom}`
    : 'Responsable inconnu';
};

const nomService = (id: number) =>

  services.value.find(s => s.id === id)?.nom
  ?? 'Service inconnu';

const affecter = () => {

  message.value = '';
  erreur.value = '';

  try {

    if (
      idResponsable.value === null ||
      idService.value === null
    ) {
      throw new Error(
        'Sélectionnez un responsable et un service.'
      );
    }

    managerService.affecterResponsable(

      idResponsable.value,

      idService.value

    );

    idResponsable.value = null;
    idService.value = null;

    message.value = 'Affectation enregistrée.';

  } catch (e) {

    erreur.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }
};

const supprimer = async (id: number) => {

  const alerte = await alertController.create({

    header: 'Retirer cette affectation ?',

    message:
      'Le responsable ne sera plus affecté à ce service.',

    buttons: [

      {
        text: 'Annuler',
        role: 'cancel'
      },

      {
        text: 'Confirmer',

        handler: () => {

          erreur.value = '';
          message.value = '';

          try {

            managerService.supprimerAffectation(id);

            message.value = 'Affectation retirée.';

          } catch (e) {

            erreur.value = e instanceof Error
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
  font-size: 18px;
  font-weight: 700;
}

.card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 18px;
}

label {
  display: block;
  margin: 16px 0 8px;
  font-size: 13px;
  font-weight: 600;
}

ion-select {
  --border-color: #cbd5e1;
  --border-radius: 10px;
  --background: white;
  --color: #0f172a;
  margin-bottom: 15px;
}

ion-button {
  --border-radius: 10px;
  text-transform: none;
}

p {
  font-size: 14px;
  color: #64748b;
}

.success {
  background: #ecfdf5;
  color: #047857;
  padding: 14px;
  border-radius: 10px;
}

.error {
  background: #fef2f2;
  color: #dc2626;
  padding: 14px;
  border-radius: 10px;
}

</style>
