
<template>
  <ion-page>

    <!-- EN-TETE -->

    <ion-header class="ion-no-border">
      <ion-toolbar>

        <div class="header">

          <div class="brand">
            <div class="brand-logo">
              <ion-icon :icon="ticketOutline" />
            </div>

            <span>QueueFree</span>
          </div>

          <ion-button
            fill="clear"
            aria-label="Notifications"
            @click="notifications"
          >
            <ion-icon
              slot="icon-only"
              :icon="notificationsOutline"
            />
          </ion-button>

        </div>

      </ion-toolbar>
    </ion-header>

    <ion-content :fullscreen="true">

      <div class="container">

        <!-- SALUTATION -->

        <div class="welcome">

          <h1>
            Bonjour {{ utilisateurConnecte?.prenom }} ! 👋
          </h1>

          <p>
            Où souhaitez-vous aller aujourd'hui ?
          </p>

        </div>

        <!-- RECHERCHE -->

        <ion-searchbar
          v-model="recherche"
          placeholder="Rechercher une catégorie"
          :debounce="200"
        />

        <!-- BANNIERE -->

        <div class="banner">

          <div class="banner-content">

            <h2>Gagnez du temps !</h2>

            <p>
              Prenez votre ticket à distance et évitez
              les longues files d'attente.
            </p>

            <button @click="prendreTicket">
              Prendre un ticket
            </button>

          </div>

          <ion-icon
            :icon="ticketOutline"
            class="banner-icon"
          />

        </div>

        <!-- CATEGORIES -->

        <section id="categories">

          <div class="section-title">
            <h2>Nos catégories</h2>
          </div>

          <div class="categories-grid">

            <button
              v-for="categorie in categoriesFiltrees"
              :key="categorie.id"
              class="category-card"
              @click="choisirCategorie(categorie.id)"
            >

              <div
                class="category-icon"
                :style="{
                  background: categorie.background,
                  color: categorie.couleur
                }"
              >
                <ion-icon :icon="icones[categorie.id]" />
              </div>

              <h3>{{ categorie.nom }}</h3>

              <p>{{ categorie.description }}</p>

            </button>

          </div>

          <p
            v-if="categoriesFiltrees.length === 0"
            class="empty-message"
          >
            Aucune catégorie trouvée.
          </p>

        </section>

        <!-- TICKET ACTUEL -->

        <section>

          <div class="section-title">
            <h2>Mon ticket actuel</h2>
          </div>

          <div class="empty-ticket">

            <ion-icon :icon="ticketOutline" />

            <h3>Aucun ticket actif</h3>

            <p>
              Prenez un ticket pour rejoindre
              une file d'attente.
            </p>

          </div>

        </section>

        <!-- DECONNEXION -->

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

    <!-- MENU INFERIEUR -->

    <ion-footer class="ion-no-border">

      <div class="bottom-nav">

        <button class="nav-item active">

          <ion-icon :icon="homeOutline" />

          <span>Accueil</span>

        </button>

        <button
          class="nav-item"
          @click="monTicket"
        >

          <ion-icon :icon="ticketOutline" />

          <span>Ticket</span>

        </button>

        <button
          class="nav-item"
          @click="historique"
        >

          <ion-icon :icon="timeOutline" />

          <span>Historique</span>

        </button>

        <button
          class="nav-item"
          @click="profil"
        >

          <ion-icon :icon="personOutline" />

          <span>Profil</span>

        </button>

      </div>

    </ion-footer>

  </ion-page>
</template>

<script setup lang="ts">

import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonContent,
  IonFooter,
  IonButton,
  IonIcon,
  IonSearchbar
} from '@ionic/vue';

import {
  ticketOutline,
  notificationsOutline,
  homeOutline,
  timeOutline,
  personOutline,
  businessOutline,
  medkitOutline,
  fitnessOutline,
  libraryOutline
} from 'ionicons/icons';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

import { categories } from '../../mocks/categories';

const router = useRouter();

const recherche = ref('');

const icones: Record<number, string> = {
  1: businessOutline,
  2: medkitOutline,
  3: fitnessOutline,
  4: libraryOutline
};

const categoriesFiltrees = computed(() => {

  const texte = recherche.value
    .trim()
    .toLowerCase();

  return categories.filter(categorie =>
    categorie.nom.toLowerCase().includes(texte) ||
    categorie.description.toLowerCase().includes(texte)
  );

});

const choisirCategorie = (id: number) => {

  const categorie = categories.find(
    c => c.id === id
  );

  if (categorie) {
    alert('Catégorie sélectionnée : ' + categorie.nom);
  }

};

const prendreTicket = () => {

  document
    .getElementById('categories')
    ?.scrollIntoView({
      behavior: 'smooth'
    });

};

const notifications = () => {

  alert('Vous avez 0 nouvelle notification.');

};

const monTicket = () => {

  alert('Vous ne possédez aucun ticket actif.');

};

const historique = () => {

  alert('Aucun historique pour le moment.');

};

const profil = () => {

  const utilisateur = utilisateurConnecte.value;

  if (utilisateur) {

    alert(
      utilisateur.prenom + ' ' +
      utilisateur.nom + '\n' +
      utilisateur.email
    );

  }

};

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
  --background: #ffffff;
}

.header {
  max-width: 650px;
  margin: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #2563eb;
  font-size: 22px;
  font-weight: 700;
}

.brand-logo {
  width: 38px;
  height: 38px;
  background: #2563eb;
  color: white;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-logo ion-icon {
  font-size: 24px;
}

.container {
  max-width: 650px;
  margin: auto;
  padding: 22px 18px;
  color: #0f172a;
}

.welcome h1 {
  font-size: 25px;
  font-weight: 700;
  margin: 0 0 8px;
}

.welcome p {
  color: #64748b;
  font-size: 14px;
}

ion-searchbar {
  --background: #ffffff;
  --border-radius: 14px;
  --box-shadow: none;
  --color: #0f172a;
  --placeholder-color: #64748b;
  padding: 0;
  margin: 20px 0;
}

.banner {
  background: linear-gradient(
    135deg,
    #2563eb,
    #1d4ed8
  );
  padding: 22px;
  border-radius: 20px;
  color: white;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 30px;
}

.banner-content {
  flex: 1;
}

.banner h2 {
  margin: 0 0 10px;
  font-size: 21px;
  font-weight: 700;
}

.banner p {
  font-size: 13px;
  line-height: 1.6;
  color: #dbeafe;
}

.banner button {
  background: white;
  color: #2563eb;
  padding: 12px 15px;
  border-radius: 9px;
  font-size: 12px;
  font-weight: 600;
  margin-top: 6px;
  cursor: pointer;
}

.banner-icon {
  font-size: 55px;
  opacity: 0.85;
  flex-shrink: 0;
}

.section-title h2 {
  font-size: 19px;
  font-weight: 700;
  margin: 0 0 16px;
}

section {
  margin-bottom: 28px;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.category-card {
  border: 1px solid #e2e8f0;
  background: white;
  border-radius: 18px;
  padding: 20px 10px;
  text-align: center;
  color: #0f172a;
  cursor: pointer;
  transition: transform 0.2s;
}

.category-card:active {
  transform: scale(0.97);
}

.category-icon {
  width: 55px;
  height: 55px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
}

.category-icon ion-icon {
  font-size: 28px;
}

.category-card h3 {
  font-size: 15px;
  font-weight: 700;
  margin: 0;
}

.category-card p {
  color: #64748b;
  font-size: 11px;
  line-height: 1.5;
  margin-bottom: 0;
}

.empty-ticket {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 24px;
  text-align: center;
}

.empty-ticket ion-icon {
  font-size: 38px;
  color: #94a3b8;
}

.empty-ticket h3 {
  font-size: 16px;
  font-weight: 600;
  color: #334155;
}

.empty-ticket p,
.empty-message {
  color: #64748b;
  font-size: 13px;
}

.bottom-nav {
  background: white;
  display: flex;
  justify-content: space-around;
  border-top: 1px solid #e2e8f0;
  padding: 12px 8px;
  padding-bottom: max(12px, env(safe-area-inset-bottom));
}

.nav-item {
  flex: 1;
  background: transparent;
  color: #94a3b8;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.nav-item ion-icon {
  font-size: 23px;
}

.nav-item span {
  font-size: 11px;
}

.nav-item.active {
  color: #2563eb;
  font-weight: 600;
}

</style>
