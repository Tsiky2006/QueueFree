
import {
  createRouter,
  createWebHistory
} from '@ionic/vue-router';

import type { RouteRecordRaw } from 'vue-router';

import HomePage from '../views/HomePage.vue';

// AUTHENTIFICATION

import LoginPage from '../views/auth/LoginPage.vue';
import RegisterPage from '../views/auth/RegisterPage.vue';

// CLIENT

import ClientHomePage from '../views/client/ClientHomePage.vue';
import LocationPage from '../views/client/LocationPage.vue';
import EstablishmentsPage from '../views/client/EstablishmentsPage.vue';
import ServicesPage from '../views/client/ServicesPage.vue';
import TakeTicketPage from '../views/client/TakeTicketPage.vue';
import MyTicketPage from '../views/client/MyTicketPage.vue';
import HistoryPage from '../views/client/HistoryPage.vue';
import NotificationsPage from '../views/client/NotificationsPage.vue';
import ProfilePage from '../views/client/ProfilePage.vue';

// MANAGER

import ManagerHomePage from '../views/manager/ManagerHomePage.vue';
import ManagerServicesPage from '../views/manager/ManagerServicesPage.vue';
import ManagerResponsablesPage from '../views/manager/ManagerResponsablesPage.vue';
import ManagerAffectationsPage from '../views/manager/ManagerAffectationsPage.vue';
import ManagerQueuesPage from '../views/manager/ManagerQueuesPage.vue';
import ManagerStatisticsPage from '../views/manager/ManagerStatisticsPage.vue';

// RESPONSABLE

import ResponsableHomePage from '../views/responsable/ResponsableHomePage.vue';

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

  // CLIENT

  {
    path: '/client',
    component: ClientHomePage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/location/:idCategorie',
    name: 'ClientLocation',
    component: LocationPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/establishments/:idCategorie/:idLieu',
    name: 'ClientEstablishments',
    component: EstablishmentsPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/services/:idEtablissement',
    name: 'ClientServices',
    component: ServicesPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/take-ticket/:idService',
    name: 'ClientTakeTicket',
    component: TakeTicketPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/ticket',
    name: 'ClientMyTicket',
    component: MyTicketPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/history',
    name: 'ClientHistory',
    component: HistoryPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/notifications',
    name: 'ClientNotifications',
    component: NotificationsPage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  {
    path: '/client/profile',
    name: 'ClientProfile',
    component: ProfilePage,
    meta: {
      requiresAuth: true,
      role: 'CLIENT'
    }
  },

  // MANAGER

  {
    path: '/manager',
    name: 'ManagerHome',
    component: ManagerHomePage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/manager/services',
    name: 'ManagerServices',
    component: ManagerServicesPage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/manager/responsables',
    name: 'ManagerResponsables',
    component: ManagerResponsablesPage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/manager/affectations',
    name: 'ManagerAffectations',
    component: ManagerAffectationsPage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/manager/queues',
    name: 'ManagerQueues',
    component: ManagerQueuesPage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  {
    path: '/manager/statistics',
    name: 'ManagerStatistics',
    component: ManagerStatisticsPage,
    meta: {
      requiresAuth: true,
      role: 'MANAGER'
    }
  },

  // RESPONSABLE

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

router.beforeEach(to => {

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
