export type StatutTicket =
  | 'EN_ATTENTE'
  | 'APPELE'
  | 'EN_COURS'
  | 'TERMINE'
  | 'ANNULE'
  | 'EXPIRE';

export interface Ticket {
  id: number;
  numero: string;
  id_utilisateur: number;
  id_service: number;
  id_etablissement: number;

  position: number;
  temps_attente_estime: number;
  temps_deplacement: number;

  statut: StatutTicket;
  date_creation: string;
  passage_reporte: boolean;

  date_appel?: string;
  date_expiration?: string;
  notification_depart_envoyee?: boolean;

  presence_confirmee?: boolean;
  date_debut?: string;
  date_fin?: string;

  origine?: 'EN_LIGNE' | 'SUR_PLACE' | 'DEMO';
  nom_client?: string;
}