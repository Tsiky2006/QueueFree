
export interface Service {
  id: number;
  id_etablissement: number;
  nom: string;
  description: string;
  duree_moyenne: number;
  nombre_en_attente: number;
  temps_restant_service: number;
  file_ouverte: boolean;
}
