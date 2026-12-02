
<template>
  <ion-page>
    <ion-content :fullscreen="true">
      <div class="welcome-container">

        <div class="brand">
          <div class="logo">
            <ion-icon :icon="ticketOutline"></ion-icon>
          </div>

          <h1>QueueFree</h1>

          <p class="subtitle">
            Votre temps est précieux.
          </p>

          <p class="description">
            Attendez moins, vivez plus.
          </p>
        </div>

        <div class="footer">
          QueueFree © 2026
        </div>

      </div>
    </ion-content>
  </ion-page>
</template>


<script setup lang="ts">

import {
  IonPage,
  IonContent,
  IonIcon,
  onIonViewDidEnter,
  onIonViewWillLeave
} from '@ionic/vue';

import { ticketOutline } from 'ionicons/icons';
import { useRouter } from 'vue-router';

const router = useRouter();

let timer: ReturnType<typeof setTimeout>;

onIonViewDidEnter(() => {

  clearTimeout(timer);

  timer = setTimeout(() => {
    router.replace('/login');
  }, 3000);

});

onIonViewWillLeave(() => {
  clearTimeout(timer);
});

</script>


<style scoped>

ion-content {
  --background: #2563eb;
}

.welcome-container {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
  color: white;
  text-align: center;
  position: relative;
}

.logo {
  width: 100px;
  height: 100px;
  background: white;
  border-radius: 28px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 24px;
}

.logo ion-icon {
  font-size: 56px;
  color: #2563eb;
}

h1 {
  font-size: 42px;
  font-weight: 700;
  margin: 0;
}

.subtitle {
  font-size: 18px;
  margin-top: 15px;
}

.description {
  color: #dbeafe;
  font-size: 14px;
  margin-top: 8px;
}

.footer {
  position: absolute;
  bottom: 35px;
  font-size: 12px;
  color: #dbeafe;
}

</style>
