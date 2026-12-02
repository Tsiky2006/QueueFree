
<template>
  <ion-page>
    <ion-content :fullscreen="true">

      <div class="register-container">

        <ion-button
          fill="clear"
          class="back-button"
          @click="retourConnexion"
        >
          <ion-icon
            slot="start"
            :icon="arrowBackOutline"
          />
          Retour
        </ion-button>

        <div class="brand">

          <div class="logo">
            <ion-icon :icon="personAddOutline" />
          </div>

          <h1>Créer un compte</h1>

          <p>Rejoignez QueueFree dès maintenant.</p>

        </div>

        <form @submit.prevent="inscription">

          <label>Nom</label>
          <ion-input
            v-model="nom"
            placeholder="Votre nom"
            fill="outline"
            required
          />

          <label>Prénom</label>
          <ion-input
            v-model="prenom"
            placeholder="Votre prénom"
            fill="outline"
            required
          />

          <label>Adresse e-mail</label>
          <ion-input
            v-model="email"
            type="email"
            placeholder="exemple@email.com"
            fill="outline"
            required
          />

          <label>Téléphone</label>
          <ion-input
            v-model="telephone"
            type="tel"
            placeholder="034 00 000 00"
            fill="outline"
            required
          />

          <label>Mot de passe</label>
          <ion-input
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            placeholder="Votre mot de passe"
            fill="outline"
            required
          >
            <ion-button
              slot="end"
              fill="clear"
              type="button"
              aria-label="Afficher ou masquer le mot de passe"
              @click="showPassword = !showPassword"
            >
              <ion-icon
                :icon="showPassword
                  ? eyeOffOutline
                  : eyeOutline"
              />
            </ion-button>
          </ion-input>

          <label>Confirmer le mot de passe</label>
          <ion-input
            v-model="confirmPassword"
            :type="showPassword ? 'text' : 'password'"
            placeholder="Confirmez votre mot de passe"
            fill="outline"
            required
          />

          <p v-if="error" class="error">
            {{ error }}
          </p>

          <ion-button
            expand="block"
            type="submit"
            class="register-button"
          >
            Créer mon compte
          </ion-button>

        </form>

        <div class="login-link">

          <p>Déjà un compte ?</p>

          <button @click="retourConnexion">
            Se connecter
          </button>

        </div>

        <p class="footer">QueueFree © 2026</p>

      </div>

    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import {
  IonPage,
  IonContent,
  IonInput,
  IonButton,
  IonIcon
} from '@ionic/vue';

import {
  personAddOutline,
  arrowBackOutline,
  eyeOutline,
  eyeOffOutline
} from 'ionicons/icons';

import { authService }
  from '../../services/auth.service';

const router = useRouter();

const nom = ref('');
const prenom = ref('');
const email = ref('');
const telephone = ref('');
const password = ref('');
const confirmPassword = ref('');

const showPassword = ref(false);
const error = ref('');

const inscription = () => {

  error.value = '';

  if (
    !nom.value.trim() ||
    !prenom.value.trim() ||
    !email.value.trim() ||
    !telephone.value.trim() ||
    !password.value ||
    !confirmPassword.value
  ) {

    error.value = 'Veuillez remplir tous les champs.';
    return;

  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  if (!emailRegex.test(email.value.trim())) {

    error.value = 'Adresse e-mail invalide.';
    return;

  }

  if (password.value.length < 6) {

    error.value =
      'Le mot de passe doit contenir au moins 6 caractères.';
    return;

  }

  if (password.value !== confirmPassword.value) {

    error.value =
      'Les mots de passe ne correspondent pas.';
    return;

  }

  try {

    authService.inscription({

      nom: nom.value,
      prenom: prenom.value,
      email: email.value,
      telephone: telephone.value,
      password: password.value

    });

    alert('Votre compte de démonstration a été créé !');

    password.value = '';
    confirmPassword.value = '';

    router.replace('/login');

  } catch (e) {

    error.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }

};

const retourConnexion = () => {

  router.replace('/login');

};

</script>


<style scoped>

ion-content {
  --background: #ffffff;
}

.register-container {
  max-width: 440px;
  margin: auto;
  padding: 24px;
  box-sizing: border-box;
  color: #0f172a;
}

.back-button {
  --color: #2563eb;
  text-transform: none;
}

.brand {
  text-align: center;
  margin: 20px 0 30px;
}

.logo {
  width: 75px;
  height: 75px;
  background: #2563eb;
  color: white;
  border-radius: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.logo ion-icon {
  font-size: 38px;
}

h1 {
  font-size: 28px;
  font-weight: 700;
  margin: 0;
}

.brand p {
  font-size: 14px;
  color: #64748b;
}

label {
  display: block;
  margin: 16px 0 8px;
  font-size: 14px;
  font-weight: 600;
}

ion-input {
  --background: #ffffff;
  --color: #0f172a;
  --border-color: #cbd5e1;
  --border-radius: 12px;
  --highlight-color-focused: #2563eb;
  min-height: 54px;
}

.register-button {
  --background: #2563eb;
  --border-radius: 12px;
  height: 52px;
  margin-top: 26px;
  font-weight: 600;
  text-transform: none;
}

.login-link {
  text-align: center;
  margin-top: 24px;
}

.login-link p {
  color: #64748b;
  font-size: 14px;
}

.login-link button {
  background: transparent;
  color: #2563eb;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

.error {
  color: #dc2626;
  font-size: 13px;
}

.footer {
  text-align: center;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 30px;
}

</style>
