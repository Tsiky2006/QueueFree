
import type { CompteFictif } from '../types/utilisateur';

export const utilisateurs: CompteFictif[] = [
  {
    id: 1,
    nom: 'Rakoto',
    prenom: 'Marie',
    email: 'client@example.com',
    telephone: '0340000001',
    password: 'Demo1234!',
    role: 'CLIENT',
    id_etablissement: null
  },
  {
    id: 2,
    nom: 'Rabe',
    prenom: 'Jean',
    email: 'manager@example.com',
    telephone: '0340000002',
    password: 'Demo1234!',
    role: 'MANAGER',
    id_etablissement: 1
  },
  {
    id: 3,
    nom: 'Rasoa',
    prenom: 'Sarah',
    email: 'responsable@example.com',
    telephone: '0340000003',
    password: 'Demo1234!',
    role: 'RESPONSABLE',
    id_etablissement: 1
  }
];
