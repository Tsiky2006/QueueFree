
<template>

  <ion-app>

    <ion-router-outlet />

  </ion-app>

</template>

<script setup lang="ts">

import {
  IonApp,
  IonRouterOutlet
} from '@ionic/vue';

import {
  onMounted,
  onUnmounted
} from 'vue';

import {
  ticketService
} from './services/ticket.service';

onMounted(() => {

  ticketService.demarrerSurveillance();

});

onUnmounted(() => {

  ticketService.arreterSurveillance();

});

</script>
