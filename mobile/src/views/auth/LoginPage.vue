
<template>
  <ion-page>
    <ion-content :fullscreen="true">

      <div class="login-container">

        <div class="brand">
          <div class="logo">
            <ion-icon :icon="ticketOutline" />
          </div>

          <h1>QueueFree</h1>
          <p>Votre temps est précieux.</p>
        </div>

        <div class="login-form">

          <h2>Bienvenue !</h2>
          <p class="subtitle">
            Connectez-vous à votre compte.
          </p>

          <form @submit.prevent="connexion">

            <label>Adresse e-mail</label>

            <ion-input
              v-model="email"
              type="email"
              placeholder="exemple@email.com"
              fill="outline"
              autocomplete="email"
              required
            />

            <label>Mot de passe</label>

            <ion-input
              v-model="password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="Votre mot de passe"
              fill="outline"
              autocomplete="current-password"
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
                  :icon="showPassword ? eyeOffOutline : eyeOutline"
                />
              </ion-button>
            </ion-input>

            <div class="forgot-password">
              <button type="button" @click="forgotPassword">
                Mot de passe oublié ?
              </button>
            </div>

            <p v-if="error" class="error">
              {{ error }}
            </p>

            <ion-button
              expand="block"
              type="submit"
              class="login-button"
            >
              Se connecter
            </ion-button>

          </form>

          <div class="register">
            <p>Pas encore de compte ?</p>

            <button @click="inscription">
              Créer un compte
            </button>
          </div>

        </div>

        <p class="footer">
          QueueFree © 2026
        </p>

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
  ticketOutline,
  eyeOutline,
  eyeOffOutline
} from 'ionicons/icons';

import { authService }
  from '../../services/auth.service';

const router = useRouter();

const email = ref('');
const password = ref('');
const showPassword = ref(false);
const error = ref('');

const connexion = () => {

  error.value = '';

  if (!email.value.trim() || !password.value) {

    error.value = 'Veuillez remplir tous les champs.';
    return;

  }

  try {

    const utilisateur = authService.connexion(
      email.value,
      password.value
    );

    password.value = '';

    switch (utilisateur.role) {

      case 'CLIENT':
        router.replace('/client');
        break;

      case 'MANAGER':
        router.replace('/manager');
        break;

      case 'RESPONSABLE':
        router.replace('/responsable');
        break;

    }

  } catch (e) {

    error.value = e instanceof Error
      ? e.message
      : 'Une erreur est survenue.';

  }

};

const inscription = () => {

  router.push('/register');

};

const forgotPassword = () => {

  alert('Fonctionnalité en cours de développement.');

};

</script>


<style scoped>

ion-content {
  --background: #ffffff;
}

.login-container {
  min-height: 100%;
  max-width: 440px;
  margin: auto;
  padding: 32px 24px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: #0f172a;
}

.brand {
  text-align: center;
  margin-bottom: 32px;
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
  margin: 0 auto 16px;
}

.logo ion-icon {
  font-size: 40px;
}

.brand h1 {
  color: #2563eb;
  font-size: 32px;
  font-weight: 700;
  margin: 0;
}

.brand p {
  color: #64748b;
  font-size: 14px;
}

h2 {
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 8px;
}

.subtitle {
  color: #64748b;
  margin-bottom: 28px;
}

label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin: 18px 0 8px;
}

ion-input {
  --background: #ffffff;
  --color: #0f172a;
  --border-radius: 12px;
  --border-color: #cbd5e1;
  --highlight-color-focused: #2563eb;
  min-height: 54px;
}

.forgot-password {
  text-align: right;
  margin-top: 14px;
}

.forgot-password button,
.register button {
  background: transparent;
  color: #2563eb;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
}

.login-button {
  --background: #2563eb;
  --border-radius: 12px;
  height: 52px;
  margin-top: 26px;
  font-weight: 600;
  text-transform: none;
}

.register {
  text-align: center;
  margin-top: 24px;
}

.register p {
  color: #64748b;
  font-size: 14px;
}

.error {
  color: #dc2626;
  font-size: 13px;
}

.footer {
  text-align: center;
  color: #94a3b8;
  font-size: 12px;
  margin-top: 40px;
}

</style>
