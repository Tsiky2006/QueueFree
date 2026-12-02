
export type Role = 'CLIENT' | 'MANAGER' | 'RESPONSABLE';

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  role: Role;
  id_etablissement: number | null;
}

export interface CompteFictif extends Utilisateur {
  password: string;
}

export interface Inscription {
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  password: string;
}
