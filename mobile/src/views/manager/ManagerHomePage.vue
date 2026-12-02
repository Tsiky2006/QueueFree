
<template>
  <ion-page>

    <ion-header>
      <ion-toolbar color="primary">
        <ion-title>QueueFree - Manager</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">

      <h1>Bonjour {{ utilisateurConnecte?.prenom }} !</h1>

      <p>Bienvenue dans votre espace Manager.</p>

      <ion-card>
        <ion-card-header>
          <ion-card-title>Administration</ion-card-title>
        </ion-card-header>

        <ion-card-content>

          <p>Gestion des services</p>
          <p>Gestion des responsables</p>
          <p>Gestion des affectations</p>
          <p>Statistiques</p>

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
