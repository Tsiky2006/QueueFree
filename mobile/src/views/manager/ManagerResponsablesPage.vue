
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

        <ion-title>Responsables</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Mes responsables</h1>

        <ion-button
          expand="block"
          @click="nouveauResponsable"
        >
          + Ajouter un responsable
        </ion-button>

        <form
          v-if="afficherFormulaire"
          class="card"
          @submit.prevent="enregistrer"
        >

          <h2>

            {{ idModification === null
                ? 'Nouveau responsable'
                : 'Modifier le responsable' }}

          </h2>

          <label>Nom</label>

          <ion-input
            v-model="nom"
            fill="outline"
            required
          />

          <label>Prénom</label>

          <ion-input
            v-model="prenom"
            fill="outline"
            required
          />

          <label>Email</label>

          <ion-input
            v-model="email"
            type="email"
            fill="outline"
            required
          />

          <label>Téléphone</label>

          <ion-input
            v-model="telephone"
            type="tel"
            fill="outline"
            required
          />

          <template v-if="idModification === null">

            <label>Mot de passe temporaire</label>

            <ion-input
              v-model="password"
              type="password"
              fill="outline"
              required
            />

            <small>8 caractères minimum.</small>

          </template>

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
          v-for="responsable in responsables"
          :key="responsable.id"
          class="card"
        >

          <div class="person">

            <div class="avatar">
              <ion-icon :icon="personOutline" />
            </div>

            <div>

              <h2>
                {{ responsable.prenom }}
                {{ responsable.nom }}
              </h2>

              <span>Responsable</span>

            </div>

          </div>

          <p>Email : {{ responsable.email }}</p>

          <p>Téléphone : {{ responsable.telephone }}</p>

          <ion-button
            expand="block"
            fill="outline"
            @click="modifier(responsable)"
          >
            Modifier
          </ion-button>

        </div>

        <p v-if="responsables.length === 0">
          Aucun responsable enregistré.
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
  IonInput,
  IonButton,
  IonIcon
} from '@ionic/vue';

import { personOutline } from 'ionicons/icons';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

import type { Utilisateur } from '../../types/utilisateur';

const responsables = computed(() =>
  utilisateurConnecte.value?.role === 'MANAGER'
    ? authService.getResponsables()
    : []
);

const afficherFormulaire = ref(false);

const idModification = ref<number | null>(null);

const nom = ref('');
const prenom = ref('');
const email = ref('');
const telephone = ref('');
const password = ref('');

const message = ref('');
const erreur = ref('');

const nouveauResponsable = () => {

  idModification.value = null;

  nom.value = '';
  prenom.value = '';
  email.value = '';
  telephone.value = '';
  password.value = '';

  erreur.value = '';
  message.value = '';

  afficherFormulaire.value = true;
};

const modifier = (responsable: Utilisateur) => {

  idModification.value = responsable.id;

  nom.value = responsable.nom;
  prenom.value = responsable.prenom;
  email.value = responsable.email;
  telephone.value = responsable.telephone;

  password.value = '';

  erreur.value = '';
  message.value = '';

  afficherFormulaire.value = true;
};

const enregistrer = () => {

  message.value = '';
  erreur.value = '';

  try {

    const data = {

      nom: nom.value ?? '',

      prenom: prenom.value ?? '',

      email: email.value ?? '',

      telephone: telephone.value ?? ''

    };

    if (idModification.value === null) {

      authService.ajouterResponsable({

        ...data,

        password: password.value ?? ''

      });

      message.value =
        'Responsable créé avec succès.';

    } else {

      authService.modifierResponsable(
        idModification.value,
        data
      );

      message.value =
        'Responsable modifié avec succès.';

    }

    password.value = '';

    afficherFormulaire.value = false;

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
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 20px;
  margin: 16px 0;
}

.card h2 {
  font-size: 18px;
  font-weight: 700;
}

.person {
  display: flex;
  align-items: center;
  gap: 15px;
}

.person h2 {
  margin-bottom: 5px;
}

.person span {
  color: #2563eb;
  font-size: 12px;
}

.avatar {
  background: #dbeafe;
  color: #2563eb;
  width: 55px;
  height: 55px;
  border-radius: 50%;
  display: grid;
  place-items: center;
}

.avatar ion-icon {
  font-size: 26px;
}

label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  margin: 15px 0 8px;
}

ion-input {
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

.card p,
small {
  color: #64748b;
  font-size: 13px;
  overflow-wrap: anywhere;
}

.success,
.error {
  padding: 14px;
  border-radius: 10px;
}

.success {
  background: #ecfdf5;
  color: #047857;
}

.error {
  background: #fef2f2;
  color: #dc2626;
}

</style>
