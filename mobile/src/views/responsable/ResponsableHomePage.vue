
<template>
  <ion-page>

    <ion-header>
      <ion-toolbar color="primary">
        <ion-title>QueueFree - Responsable</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">

      <h1>Bonjour {{ utilisateurConnecte?.prenom }} !</h1>

      <p>Bienvenue dans votre espace Responsable.</p>

      <ion-card>
        <ion-card-header>
          <ion-card-title>Gestion des files</ion-card-title>
        </ion-card-header>

        <ion-card-content>

          <p>Mes services</p>
          <p>Tickets en attente</p>
          <p>Appeler le prochain client</p>
          <p>Historique des passages</p>

        </ion-card-content>
      </ion-card>

      <ion-button
        expand="block"
        color="danger"
        @click="deconnexion"
      >
        Se déconnecter
      </ion-button>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonCard,
  IonCardHeader,
  IonCardTitle,
  IonCardContent,
  IonButton
} from '@ionic/vue';

import { useRouter } from 'vue-router';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

const router = useRouter();

const deconnexion = () => {
  authService.deconnexion();
  router.replace('/login');
};
</script>
