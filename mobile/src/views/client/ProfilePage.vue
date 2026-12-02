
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

        <ion-title>Mon profil</ion-title>

      </ion-toolbar>
    </ion-header>

    <ion-content>
      <div class="container">

        <!-- PROFIL -->

        <div class="profile-header">

          <div class="avatar">
            {{ initiales }}
          </div>

          <h1>
            {{ utilisateurConnecte?.prenom }}
            {{ utilisateurConnecte?.nom }}
          </h1>

          <span class="role">
            Compte Client
          </span>

        </div>

        <!-- INFORMATIONS PERSONNELLES -->

        <form
          class="section-card"
          @submit.prevent="enregistrerProfil"
        >

          <h2>
            <ion-icon :icon="personOutline" />
            Informations personnelles
          </h2>

          <label>Nom</label>

          <ion-input
            v-model="nom"
            fill="outline"
            placeholder="Votre nom"
            aria-label="Nom"
          />

          <label>Prénom</label>

          <ion-input
            v-model="prenom"
            fill="outline"
            placeholder="Votre prénom"
            aria-label="Prénom"
          />

          <label>Adresse email</label>

          <ion-input
            v-model="email"
            type="email"
            fill="outline"
            placeholder="Votre email"
            aria-label="Email"
          />

          <label>Téléphone</label>

          <ion-input
            v-model="telephone"
            type="tel"
            fill="outline"
            placeholder="Votre téléphone"
            aria-label="Téléphone"
          />

          <ion-button
            expand="block"
            type="submit"
          >
            Enregistrer les modifications
          </ion-button>

        </form>

        <!-- MODIFICATION DU MOT DE PASSE -->

        <div class="section-card">

          <h2>
            <ion-icon :icon="lockClosedOutline" />
            Sécurité
          </h2>

          <ion-button
            expand="block"
            fill="outline"
            @click="afficherPassword = !afficherPassword"
          >

            {{
              afficherPassword
                ? 'Fermer'
                : 'Modifier mon mot de passe'
            }}

          </ion-button>

          <form
            v-if="afficherPassword"
            @submit.prevent="changerPassword"
          >

            <label>Ancien mot de passe</label>

            <ion-input
              v-model="ancienPassword"
              type="password"
              fill="outline"
              aria-label="Ancien mot de passe"
            />

            <label>Nouveau mot de passe</label>

            <ion-input
              v-model="nouveauPassword"
              type="password"
              fill="outline"
              aria-label="Nouveau mot de passe"
            />

            <label>Confirmer le mot de passe</label>

            <ion-input
              v-model="confirmationPassword"
              type="password"
              fill="outline"
              aria-label="Confirmation du mot de passe"
            />

            <p class="note">
              8 caractères minimum.
            </p>

            <ion-button
              expand="block"
              type="submit"
            >
              Enregistrer le mot de passe
            </ion-button>

          </form>

        </div>

        <!-- MESSAGES -->

        <p v-if="message" class="success-message">
          {{ message }}
        </p>

        <p v-if="erreur" class="error-message">
          {{ erreur }}
        </p>

        <!-- DECONNEXION -->

        <ion-button
          expand="block"
          color="danger"
          fill="outline"
          @click="deconnexion"
        >

          <ion-icon
            slot="start"
            :icon="logOutOutline"
          />

          Se déconnecter

        </ion-button>

        <p class="version">
          QueueFree — Version 1.0
        </p>

      </div>
    </ion-content>

  </ion-page>
</template>

<script setup lang="ts">

import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';

import {
  IonPage,
  IonHeader,
  IonToolbar,
  IonTitle,
  IonButtons,
  IonBackButton,
  IonContent,
  IonButton,
  IonIcon,
  IonInput,
  alertController,
  onIonViewWillEnter
} from '@ionic/vue';

import {
  personOutline,
  lockClosedOutline,
  logOutOutline
} from 'ionicons/icons';

import {
  authService,
  utilisateurConnecte
} from '../../services/auth.service';

const router = useRouter();

const nom = ref('');
const prenom = ref('');
const email = ref('');
const telephone = ref('');

const ancienPassword = ref('');
const nouveauPassword = ref('');
const confirmationPassword = ref('');

const afficherPassword = ref(false);

const message = ref('');
const erreur = ref('');

const initiales = computed(() => {

  const utilisateur = utilisateurConnecte.value;

  if (!utilisateur) return '';

  return (
    utilisateur.prenom.charAt(0) +
    utilisateur.nom.charAt(0)
  ).toUpperCase();

});

const chargerProfil = () => {

  const utilisateur = authService.getUtilisateur();

  if (!utilisateur) return;

  nom.value = utilisateur.nom;
  prenom.value = utilisateur.prenom;
  email.value = utilisateur.email;
  telephone.value = utilisateur.telephone;

};

onIonViewWillEnter(() => {

  chargerProfil();

  message.value = '';
  erreur.value = '';

  ancienPassword.value = '';
  nouveauPassword.value = '';
  confirmationPassword.value = '';

  afficherPassword.value = false;

});

// ENREGISTRER LES INFORMATIONS

const enregistrerProfil = () => {

  message.value = '';
  erreur.value = '';

  try {

    authService.modifierProfil({

      nom: nom.value ?? '',
      prenom: prenom.value ?? '',
      email: email.value ?? '',
      telephone: telephone.value ?? ''

    });

    chargerProfil();

    message.value =
      'Votre profil a été modifié avec succès.';

  } catch (e) {

    erreur.value =
      e instanceof Error
        ? e.message
        : 'Une erreur est survenue.';

  }

};

// CHANGER LE MOT DE PASSE

const changerPassword = () => {

  message.value = '';
  erreur.value = '';

  if (
    nouveauPassword.value !==
    confirmationPassword.value
  ) {

    erreur.value =
      'Les mots de passe ne correspondent pas.';

    return;
  }

  try {

    authService.modifierMotDePasse(

      ancienPassword.value ?? '',
      nouveauPassword.value ?? ''

    );

    ancienPassword.value = '';
    nouveauPassword.value = '';
    confirmationPassword.value = '';

    afficherPassword.value = false;

    message.value =
      'Votre mot de passe a été modifié.';

  } catch (e) {

    erreur.value =
      e instanceof Error
        ? e.message
        : 'Une erreur est survenue.';

  }

};

// DECONNEXION

const deconnexion = async () => {

  const alerte = await alertController.create({

    header: 'Déconnexion',

    message:
      'Souhaitez-vous vous déconnecter ?',

    buttons: [

      {
        text: 'Annuler',
        role: 'cancel'
      },

      {
        text: 'Confirmer',

        handler: () => {

          authService.deconnexion();

          router.replace('/login');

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

.profile-header {
  text-align: center;
  margin-bottom: 28px;
}

.avatar {
  width: 85px;
  height: 85px;
  border-radius: 50%;
  background: #dbeafe;
  color: #2563eb;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  font-weight: 700;
  margin: 0 auto 15px;
}

.profile-header h1 {
  font-size: 25px;
  font-weight: 700;
  margin-bottom: 10px;
}

.role {
  display: inline-block;
  padding: 7px 15px;
  background: #eff6ff;
  color: #2563eb;
  border-radius: 20px;
  font-size: 12px;
}

.section-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 18px;
  padding: 20px;
  margin-bottom: 20px;
}

.section-card h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 22px;
}

.section-card h2 ion-icon {
  font-size: 23px;
  color: #2563eb;
}

label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 8px;
}

ion-input {
  --background: white;
  --color: #0f172a;
  --border-color: #cbd5e1;
  --border-radius: 10px;
  min-height: 52px;
  margin-bottom: 18px;
}

ion-button {
  --border-radius: 12px;
  min-height: 48px;
  text-transform: none;
  font-weight: 600;
}

.section-card ion-button:not([fill="outline"]) {
  --background: #2563eb;
}

.section-card form {
  margin-top: 22px;
}

.note {
  font-size: 12px;
  color: #64748b;
}

.success-message {
  background: #ecfdf5;
  color: #047857;
  border-radius: 12px;
  padding: 15px;
  font-size: 14px;
}

.error-message {
  background: #fef2f2;
  color: #dc2626;
  border-radius: 12px;
  padding: 15px;
  font-size: 14px;
}

.version {
  text-align: center;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 25px;
}

</style>
