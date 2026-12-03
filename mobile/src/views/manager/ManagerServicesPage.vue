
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

        <ion-title>Gestion des services</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Mes services</h1>

        <ion-button
          expand="block"
          @click="nouveauService"
        >
          + Ajouter un service
        </ion-button>

        <form
          v-if="afficherFormulaire"
          class="card"
          @submit.prevent="enregistrer"
        >

          <h2>
            {{ idModification === null
                ? 'Nouveau service'
                : 'Modifier le service' }}
          </h2>

          <label>Nom du service</label>

          <ion-input
            v-model="nom"
            fill="outline"
            placeholder="Ex : Virement bancaire"
            required
          />

          <label>Description</label>

          <ion-textarea
            v-model="description"
            fill="outline"
            required
          />

          <label>Durée moyenne en minutes</label>

          <ion-input
            v-model="duree"
            type="number"
            min="1"
            fill="outline"
            required
          />

          <ion-button
            expand="block"
            type="submit"
          >
            Enregistrer
          </ion-button>

          <ion-button
            expand="block"
            fill="clear"
            @click="afficherFormulaire = false"
          >
            Annuler
          </ion-button>

        </form>

        <p v-if="message" class="success">
          {{ message }}
        </p>

        <p v-if="erreur" class="error">
          {{ erreur }}
        </p>

        <div
          v-for="service in services"
          :key="service.id"
          class="card"
        >

          <div class="row">

            <h2>{{ service.nom }}</h2>

            <span
              :class="service.file_ouverte ? 'open' : 'closed'"
            >
              {{ service.file_ouverte
                  ? 'Ouverte'
                  : 'Fermée' }}
            </span>

          </div>

          <p>{{ service.description }}</p>

          <p>
            Durée moyenne :
            <strong>{{ service.duree_moyenne }} min</strong>
          </p>

          <p>

            Personnes en attente :

            <strong>
              {{ ticketService.getNombreEnAttente(service.id) }}
            </strong>

          </p>

          <div class="actions">

            <ion-button
              fill="outline"
              @click="modifier(service)"
            >
              Modifier
            </ion-button>

            <ion-button
              fill="outline"
              :color="service.file_ouverte
                ? 'danger'
                : 'success'"
              @click="changerEtat(service.id)"
            >
              {{ service.file_ouverte
                  ? 'Fermer la file'
                  : 'Ouvrir la file' }}
            </ion-button>

          </div>

        </div>

        <p v-if="services.length === 0">
          Aucun service disponible.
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
  IonButton,
  IonInput,
  IonTextarea
} from '@ionic/vue';

import { managerService } from '../../services/manager.service';

import { ticketService } from '../../services/ticket.service';

import { utilisateurConnecte } from '../../services/auth.service';

import type { Service } from '../../types/service';

const services = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? managerService.getServices()
    : []
);

const afficherFormulaire = ref(false);

const idModification = ref<number | null>(null);

const nom = ref('');
const description = ref('');
const duree = ref<string | number>(5);

const message = ref('');
const erreur = ref('');

const nouveauService = () => {

  idModification.value = null;

  nom.value = '';
  description.value = '';
  duree.value = 5;

  message.value = '';
  erreur.value = '';

  afficherFormulaire.value = true;
};

const modifier = (service: Service) => {

  idModification.value = service.id;

  nom.value = service.nom;
  description.value = service.description;
  duree.value = service.duree_moyenne;

  message.value = '';
  erreur.value = '';

  afficherFormulaire.value = true;
};

const enregistrer = () => {

  erreur.value = '';
  message.value = '';

  try {

    const data = {

      nom: nom.value ?? '',

      description: description.value ?? '',

      duree_moyenne: Number(duree.value)

    };

    if (idModification.value === null) {

      managerService.ajouterService(data);

      message.value = 'Service ajouté avec succès.';

    } else {

      managerService.modifierService(
        idModification.value,
        data
      );

      message.value = 'Service modifié avec succès.';

    }

    afficherFormulaire.value = false;

  } catch (e) {

    erreur.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }
};

const changerEtat = (id: number) => {

  erreur.value = '';
  message.value = '';

  try {

    managerService.changerEtatService(id);

    message.value = 'État de la file modifié.';

  } catch (e) {

    erreur.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }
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
  padding: 20px;
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  margin: 16px 0;
}

.card h2 {
  font-size: 18px;
  font-weight: 700;
}

.card p {
  font-size: 14px;
  color: #64748b;
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.open,
.closed {
  font-size: 12px;
  padding: 7px 12px;
  border-radius: 20px;
}

.open {
  background: #ecfdf5;
  color: #047857;
}

.closed {
  background: #fef2f2;
  color: #dc2626;
}

label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  margin: 15px 0 8px;
}

ion-input,
ion-textarea {
  --border-color: #cbd5e1;
  --border-radius: 10px;
  --color: #0f172a;
  --background: white;
  margin-bottom: 12px;
}

ion-button {
  --border-radius: 10px;
  text-transform: none;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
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
