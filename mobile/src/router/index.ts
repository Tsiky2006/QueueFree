
import {
  createRouter,
  createWebHistory
} from '@ionic/vue-router';

import type { RouteRecordRaw } from 'vue-router';

import HomePage from '../views/HomePage.vue';
import LoginPage from '../views/auth/LoginPage.vue';
import RegisterPage from '../views/auth/RegisterPage.vue';

import ClientHomePage
  from '../views/client/ClientHomePage.vue';

import ManagerHomePage
  from '../views/manager/ManagerHomePage.vue';

import ResponsableHomePage
  from '../views/responsable/ResponsableHomePage.vue';

import { authService } from '../services/auth.service';

const routes: Array<RouteRecordRaw> = [

  {
    path: '/',
    redirect: '/home'
  },

  {
    path: '/home',
    component: HomePage
  },

  {
    path: '/login',
    component: LoginPage
  },

  {
    path: '/register',
    component: RegisterPage
  },

  {
    path: '/client',
    component: ClientHomePage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/manager',
    component: ManagerHomePage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/responsable',
    component: ResponsableHomePage,
    meta: {
      requiresAuth: true,
      role: 'RESPONSABLE'
    }
  },

  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }

];

const router = createRouter({

  history: createWebHistory(import.meta.env.BASE_URL),

  routes

});

router.beforeEach((to) => {

  const utilisateur = authService.getUtilisateur();

  if (to.meta.requiresAuth && !utilisateur) {
    return '/login';
  }

  if (
    utilisateur &&
    to.meta.role &&
    utilisateur.role !== to.meta.role
  ) {
    return '/' + utilisateur.role.toLowerCase();
  }

  if (
    utilisateur &&
    ['/login', '/register', '/home'].includes(to.path)
  ) {
    return '/' + utilisateur.role.toLowerCase();
  }

  return true;

});

export default router;
