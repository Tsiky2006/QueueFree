
<template>
  <ion-page>

    <ion-header>
      <ion-toolbar>

        <ion-title>QueueFree Manager</ion-title>

        <ion-buttons slot="end">
          <ion-button @click="deconnexion">
            <ion-icon
              slot="icon-only"
              :icon="logOutOutline"
            />
          </ion-button>
        </ion-buttons>

      </ion-toolbar>
    </ion-header>

    <ion-content>

      <div class="container">

        <h1>
          Bonjour {{ utilisateurConnecte?.prenom }} 👋
        </h1>

        <p class="muted">
          Bienvenue dans votre espace Manager.
        </p>

        <div class="banner">

          <small>Mon établissement</small>

          <h2>{{ etablissement?.nom }}</h2>

          <p>{{ etablissement?.adresse }}</p>

        </div>

        <h2 class="section-title">Tableau de bord</h2>

        <div class="grid">

          <div
            v-for="stat in statistiques"
            :key="stat.nom"
            class="card stat"
          >
            <ion-icon :icon="stat.icon" />

            <strong>{{ stat.valeur }}</strong>

            <span>{{ stat.nom }}</span>
          </div>

        </div>

        <h2 class="section-title">
          Gestion de l'établissement
        </h2>

        <button
          v-for="menu in menus"
          :key="menu.route"
          class="card menu"
          @click="router.push(menu.route)"
        >

          <div class="menu-icon">
            <ion-icon :icon="menu.icon" />
          </div>

          <div class="menu-text">
            <strong>{{ menu.nom }}</strong>
            <p>{{ menu.description }}</p>
          </div>

          <ion-icon :icon="chevronForwardOutline" />

        </button>

        <ion-button
          expand="block"
          fill="outline"
          color="danger"
          @click="deconnexion"
        >
          Se déconnecter
        </ion-button>

      </div>

    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { computed } from 'vue';

import { useRouter } from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonContent,
  IonButton,
  IonButtons,
  IonIcon
} from '@ionic/vue';

import {
  layersOutline,
  peopleOutline,
  listOutline,
  ticketOutline,
  personAddOutline,
  statsChartOutline,
  chevronForwardOutline,
  logOutOutline
} from 'ionicons/icons';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

import {
  managerService
} from '../../services/manager.service';

const router = useRouter();

const etablissement = computed(() => {

  if (utilisateurConnecte.value?.role !== 'MANAGER') {
    return undefined;
  }

  return managerService.getEtablissement();

});

const statistiques = computed(() => {

  if (utilisateurConnecte.value?.role !== 'MANAGER') {
    return [];
  }

  const stats = managerService.getStatistiques();

  return [

    {
      nom: 'Services',
      valeur: stats.services,
      icon: layersOutline
    },

    {
      nom: 'Responsables',
      valeur: stats.responsables,
      icon: peopleOutline
    },

    {
      nom: 'Files ouvertes',
      valeur: stats.files_ouvertes,
      icon: listOutline
    },

    {
      nom: 'Tickets actifs',
      valeur: stats.tickets_actifs,
      icon: ticketOutline
    }

  ];

});

const menus = [

  {
    nom: 'Gestion des services',
    description: 'Ajouter et modifier les services',
    icon: layersOutline,
    route: '/manager/services'
  },

  {
    nom: 'Gestion des responsables',
    description: 'Créer et modifier les comptes',
    icon: peopleOutline,
    route: '/manager/responsables'
  },

  {
    nom: 'Affectations',
    description: 'Attribuer les services',
    icon: personAddOutline,
    route: '/manager/affectations'
  },

  {
    nom: "Files d'attente",
    description: 'Suivre les files et les tickets',
    icon: listOutline,
    route: '/manager/queues'
  },

  {
    nom: 'Statistiques et historique',
    description: 'Consulter les activités',
    icon: statsChartOutline,
    route: '/manager/statistics'
  }

];

const deconnexion = () => {

  authService.deconnexion();

  router.replace('/login');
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
  font-size: 28px;
  font-weight: 700;
}

.muted {
  color: #64748b;
  font-size: 14px;
}

.banner {
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: white;
  padding: 25px;
  border-radius: 18px;
  margin: 24px 0;
}

.banner h2 {
  font-size: 24px;
  font-weight: 700;
}

.banner p,
.banner small {
  color: #dbeafe;
}

.section-title {
  font-size: 19px;
  font-weight: 700;
  margin: 24px 0 16px;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.card {
  background: white;
  border: 1px solid #e2e8f0;
  padding: 20px;
  border-radius: 15px;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.stat ion-icon {
  color: #2563eb;
  font-size: 28px;
}

.stat strong {
  font-size: 30px;
}

.stat span {
  color: #64748b;
  font-size: 13px;
}

.menu {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 14px;
  text-align: left;
  margin-bottom: 12px;
  color: #0f172a;
  cursor: pointer;
}

.menu-icon {
  background: #eff6ff;
  color: #2563eb;
  padding: 12px;
  border-radius: 12px;
}

.menu-icon ion-icon {
  font-size: 24px;
}

.menu-text {
  flex: 1;
}

.menu-text p {
  color: #64748b;
  font-size: 12px;
  margin-bottom: 0;
}

ion-button {
  --border-radius: 12px;
  text-transform: none;
  min-height: 48px;
}

</style>
