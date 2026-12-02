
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

        <ion-title>Notifications</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>Mes notifications</h1>

        <div class="top-row">

          <p>
            {{ nombreNonLues }}
            notification(s) non lue(s)
          </p>

          <ion-button
            fill="clear"
            size="small"
            @click="notificationService.toutMarquerLu()"
          >
            Tout marquer lu
          </ion-button>

        </div>

        <button
          v-for="notification in notifications"
          :key="notification.id"
          class="notification-card"
          :class="{ unread: !notification.lue }"
          @click="
            notificationService.marquerLue(notification.id)
          "
        >

          <div class="icon-box">
            <ion-icon :icon="notificationsOutline" />
          </div>

          <div class="notification-content">

            <h2>{{ notification.titre }}</h2>

            <p>{{ notification.message }}</p>

            <small>
              {{ formaterDate(notification.date_creation) }}
            </small>

          </div>

          <span
            v-if="!notification.lue"
            class="dot"
          ></span>

        </button>

        <div
          v-if="notifications.length === 0"
          class="empty-state"
        >

          <ion-icon :icon="notificationsOutline" />

          <h2>Aucune notification</h2>

          <p>
            Vos prochaines notifications
            apparaîtront ici.
          </p>

        </div>

      </div>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { computed } from 'vue';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonButtons,
  IonBackButton,
  IonContent,
  IonIcon,
  IonButton
} from '@ionic/vue';

import {
  notificationsOutline
} from 'ionicons/icons';

import {
  notificationService
} from '../../services/notification.service';

const notifications = computed(() =>
  notificationService.getNotifications()
);

const nombreNonLues = computed(() =>
  notificationService.getNombreNonLues()
);

const formaterDate = (date: string) =>
  new Date(date).toLocaleString('fr-FR');

</script>

<style scoped>

ion-content {
  --background: #f8fafc;
}

ion-toolbar {
  --background: white;
  --color: #0f172a;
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

h1 {
  font-size: 27px;
  font-weight: 700;
}

.top-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 18px;
}

.top-row p {
  color: #64748b;
  font-size: 13px;
}

.notification-card {
  display: flex;
  align-items: flex-start;
  width: 100%;
  text-align: left;
  gap: 13px;
  padding: 18px;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #0f172a;
  margin-bottom: 12px;
  cursor: pointer;
}

.notification-card.unread {
  background: #eff6ff;
  border-color: #bfdbfe;
}

.icon-box {
  width: 45px;
  height: 45px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #dbeafe;
  color: #2563eb;
  border-radius: 12px;
}

.icon-box ion-icon {
  font-size: 24px;
}

.notification-content {
  flex: 1;
}

.notification-content h2 {
  font-size: 16px;
  font-weight: 700;
  margin: 0 0 8px;
}

.notification-content p {
  color: #475569;
  font-size: 13px;
  line-height: 1.6;
  margin: 0 0 8px;
}

.notification-content small {
  color: #64748b;
  font-size: 11px;
}

.dot {
  width: 9px;
  height: 9px;
  flex-shrink: 0;
  border-radius: 50%;
  background: #2563eb;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-state ion-icon {
  font-size: 65px;
  color: #94a3b8;
}

.empty-state p {
  color: #64748b;
}

</style>
