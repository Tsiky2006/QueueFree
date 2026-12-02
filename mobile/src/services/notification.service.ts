import { ref } from 'vue';
import type { Notification } from '../types/notification';
import { notifications } from '../mocks/notifications';
import { authService } from './auth.service';

export const notificationsListe = ref<Notification[]>([
  ...notifications
]);

export const notificationService = {

  ajouter(
    idUtilisateur: number,
    titre: string,
    message: string
  ): void {

    const id = Math.max(
      0,
      ...notificationsListe.value.map(n => n.id)
    ) + 1;

    notificationsListe.value.unshift({
      id,
      id_utilisateur: idUtilisateur,
      titre,
      message,
      date_creation: new Date().toISOString(),
      lue: false
    });
  },

  getNotifications(): Notification[] {

    const utilisateur = authService.getUtilisateur();

    if (!utilisateur) return [];

    return notificationsListe.value.filter(
      n => n.id_utilisateur === utilisateur.id
    );
  },

  getNombreNonLues(): number {

    return this.getNotifications().filter(
      n => !n.lue
    ).length;
  },

  marquerLue(id: number): void {

    const notification = this.getNotifications().find(
      n => n.id === id
    );

    if (notification) {
      notification.lue = true;
    }
  },

  toutMarquerLu(): void {

    this.getNotifications().forEach(n => {
      n.lue = true;
    });
  }

};