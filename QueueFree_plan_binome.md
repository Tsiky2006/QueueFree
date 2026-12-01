# QueueFree — Plan de développement en binôme

## 1. Objectif

Créer une application mobile de gestion des files d’attente virtuelles. Le client choisit une catégorie, une ville, un quartier, un établissement et un service, prend un ticket à distance et suit son passage. Le personnel fait avancer la file depuis son téléphone.

## 2. Technologies retenues (proposition)

| Partie | Technologie |
|---|---|
| Application mobile Android | React Native + Expo |
| Langage mobile | TypeScript |
| Navigation | Expo Router |
| Backend | Spring Boot (Java 17, version compatible) |
| API | REST / JSON |
| Base de données | PostgreSQL |
| Accès aux données | Spring Data JPA / JDBC pour les fonctions SQL |
| Migrations | Flyway |
| Authentification | Spring Security + JWT |
| Actualisation | Polling toutes les 5 secondes au premier plan |
| Notifications mobiles | Expo Notifications + service d’envoi côté serveur |
| Tests API | Postman |
| IDE | VS Code / IntelliJ IDEA |
| Maquettes | Figma |
| Versionnement | Git / GitHub |
| Build Android | Expo EAS Build ou build Android local |

Pas de Flutter, Dart, Supabase, carte ni GPS. Spring Boot est choisi pour développer et maîtriser notre propre backend. Le choix reste à valider par le binôme.

## 3. Architecture

```text
Application React Native (une seule application)
   ├── Espace Client
   └── Espace Administration
       ├── Manager
       └── Responsable de service
              │
          API REST / JSON (HTTPS en production)
              │
          Spring Boot / Java
              │
          PostgreSQL
```

Trois rôles, deux espaces mobiles. Le manager administre son établissement et affecte les responsables. Le responsable traite uniquement ses services. Le client ne voit que ses propres tickets et les informations publiques des files.

## 4. Membre 1 — Développement mobile (Frontend)

### A. Installation et design
- [ ] Installer Node.js, Expo et les outils de test Android.
- [ ] Initialiser le projet React Native TypeScript.
- [ ] Créer les maquettes Figma et la charte graphique.
- [ ] Configurer Expo Router, les composants communs et les appels HTTP.
- [ ] Prévoir les écrans de chargement, erreurs, listes vides et perte de connexion.

### B. Authentification commune
- [ ] Écran de connexion.
- [ ] Écran d’inscription client.
- [ ] Déconnexion et stockage sécurisé du jeton (Expo SecureStore).
- [ ] Redirection automatique selon le rôle renvoyé par le backend.
- [ ] Profil et modification des informations.

### C. Espace Client
- [ ] Accueil avec catégories : banque, hôpital, administration, dentiste.
- [ ] Sélection de la ville et du quartier.
- [ ] Liste, recherche et détail des établissements.
- [ ] Liste des services d’un établissement.
- [ ] Affichage de la disponibilité, du nombre de personnes et de l’attente estimée.
- [ ] Saisie du temps de déplacement et confirmation de prise de ticket.
- [ ] Écran du ticket : numéro, position, personnes avant soi, heure estimée, statut.
- [ ] Actualisation du ticket toutes les 5 secondes tant que l’écran est actif.
- [ ] Confirmation du report à la fin de la file (une seule fois).
- [ ] Confirmation de l’annulation.
- [ ] Écran « votre tour approche » et écran « c’est votre tour ».
- [ ] Compte à rebours de 5 minutes basé sur l’échéance fournie par le serveur.
- [ ] Écran ticket expiré et bouton nouveau ticket.
- [ ] Écran ticket terminé, historique personnel et notifications.

### D. Espace Administration — Manager
- [ ] Tableau de bord de l’établissement.
- [ ] Consultation et modification des informations de l’établissement.
- [ ] Liste, ajout, modification et désactivation des services.
- [ ] Saisie des horaires et de la durée moyenne par service.
- [ ] Création des comptes responsables et affectation aux services.
- [ ] Consultation des statistiques et de l’historique.

### E. Espace Administration — Responsable
- [ ] Tableau de bord des services affectés.
- [ ] Liste des files et ouverture / fermeture des nouvelles entrées.
- [ ] Liste des tickets et ordre de passage.
- [ ] Création d’un ticket pour un client présent sur place.
- [ ] Bouton « Appeler le suivant ».
- [ ] Bouton « Client présent / Démarrer le service ».
- [ ] Affichage du délai de présentation et bouton « Client absent » après expiration.
- [ ] Bouton « Terminer le service ».
- [ ] Historique et statistiques des services affectés.

### F. Finalisation mobile
- [ ] Enregistrer le jeton de notification du téléphone via l’API.
- [ ] Afficher et traiter les notifications reçues.
- [ ] Tester les deux espaces sur deux téléphones.
- [ ] Générer et installer l’APK de démonstration.

## 5. Membre 2 — Backend et base de données

### A. Initialisation
- [ ] Installer Java 17, Maven et PostgreSQL.
- [ ] Créer le projet Spring Boot avec Web, Security, Validation, Data JPA, PostgreSQL et Flyway.
- [ ] Créer la base queuefree et intégrer les scripts SQL existants sous forme de migrations.
- [ ] Configurer les variables d’environnement et les identifiants de connexion hors Git.
- [ ] Préparer des données fictives de démonstration.

### B. Base de données
- [ ] Créer les 11 tables : role, utilisateur, categorie, lieu, etablissement, service, affectation, file_attente, ticket, historique, notification.
- [ ] Créer les clés primaires, étrangères, contraintes et index.
- [ ] Garantir un seul ticket actif par client et un seul ticket appelé/en cours par file.
- [ ] Garantir l’unicité des numéros et ordres dans chaque file.
- [ ] Sécuriser les transactions de création, report et appel des tickets.
- [ ] Ajouter le stockage des jetons push (table appareil facultative mais recommandée si plusieurs téléphones par compte).
- [ ] Enregistrer et tester les fonctions SQL et la vue de suivi proposées précédemment.

### C. Authentification et autorisations
- [ ] Inscription client et connexion avec mot de passe haché (BCrypt).
- [ ] Génération et validation des JWT.
- [ ] Vérifier le rôle et l’identité depuis le JWT, jamais depuis un identifiant client arbitraire fourni par le mobile.
- [ ] Limiter le manager à son établissement et le responsable aux services affectés.
- [ ] Empêcher les accès aux tickets et notifications d’autres clients.
- [ ] Ne jamais exposer les mots de passe ou secrets via l’API.

### D. Établissements et services
- [ ] API de consultation des catégories, villes, quartiers, établissements et services.
- [ ] API de recherche et filtrage.
- [ ] API manager de modification de l’établissement, gestion des services, horaires et affectations.
- [ ] Contrôler que les affectations concernent le même établissement.
- [ ] Désactiver plutôt que supprimer les services possédant un historique.

### E. Files et tickets
- [ ] Créer / ouvrir / fermer une file journalière par service.
- [ ] Vérifier l’ouverture, les horaires et les permissions avant toute prise de ticket.
- [ ] Générer les numéros et ordres sans doublons.
- [ ] Créer les tickets mobiles et sur place dans la même file.
- [ ] Calculer les positions et estimations côté serveur.
- [ ] Reporter une seule fois avant appel, en conservant le numéro.
- [ ] Annuler un ticket en attente.
- [ ] Appeler le prochain ticket selon l’ordre de passage.
- [ ] Enregistrer l’appel, l’échéance, le début et la fin du service.
- [ ] Expirer les tickets absents après 5 minutes ; prévoir une tâche planifiée serveur et un contrôle lors des actions.
- [ ] Clôturer complètement une file lorsque tous ses tickets actifs sont traités ou annulés.
- [ ] Gérer la reprise d’un nouveau ticket si le service reste ouvert.
- [ ] Enregistrer l’historique de chaque action.

### F. Estimations et notifications
- [ ] Calculer l’attente = durée estimée restante du client en cours + durées moyennes des clients en attente devant soi (tenir compte aussi du délai d’appel éventuel).
- [ ] Calculer l’heure estimée = heure serveur actuelle + attente estimée.
- [ ] Recalculer après chaque appel, report, annulation, expiration ou fin de traitement.
- [ ] Déclencher « tour proche » quand l’attente estimée devient inférieure ou égale au trajet renseigné + 5 minutes.
- [ ] Envoyer les notifications d’appel, report, annulation, expiration et fin de service.
- [ ] Enregistrer les notifications et éviter les doublons, y compris lors des appels simultanés.
- [ ] Réarmer l’alerte de proximité après un report si nécessaire.
- [ ] Configurer l’envoi push Expo côté serveur et gérer les jetons invalides.
- [ ] Fournir les API d’historique et de statistiques filtrées selon le rôle.

### G. Tests et déploiement
- [ ] Tester toutes les API dans Postman.
- [ ] Tester les accès interdits, transactions concurrentes et erreurs métier.
- [ ] Tester l’expiration et les notifications automatiques.
- [ ] Déployer le backend et PostgreSQL sur un environnement accessible aux téléphones.
- [ ] Configurer HTTPS et les paramètres de production.

## 6. Contrat API commun à valider avant de coder

| Méthode | Route | Rôle |
|---|---|---|
| POST | /api/auth/register | Public (client uniquement) |
| POST | /api/auth/login | Public |
| GET / PATCH | /api/me | Connecté |
| GET | /api/categories | Client |
| GET | /api/lieux | Client |
| GET | /api/etablissements | Client |
| GET | /api/etablissements/{id}/services | Client |
| GET | /api/services/{id}/file | Client |
| POST | /api/files/{id}/tickets | Client ou personnel autorisé |
| GET | /api/me/tickets/actif | Client |
| GET | /api/me/tickets | Client |
| GET | /api/tickets/{id} | Propriétaire ou personnel autorisé |
| POST | /api/tickets/{id}/report | Client propriétaire |
| POST | /api/tickets/{id}/annulation | Client propriétaire |
| GET | /api/me/notifications | Connecté |
| PATCH | /api/me/notifications/{id} | Propriétaire |
| POST | /api/me/appareils | Connecté |
| GET / PATCH | /api/admin/etablissement | Manager |
| GET / POST | /api/admin/services | Manager (GET aussi responsable, périmètre affecté) |
| PATCH | /api/admin/services/{id} | Manager |
| POST | /api/admin/responsables | Manager |
| POST | /api/admin/affectations | Manager |
| POST | /api/admin/services/{id}/files | Personnel autorisé |
| POST | /api/admin/files/{id}/fermeture | Personnel autorisé |
| GET | /api/admin/files/{id}/tickets | Personnel autorisé |
| POST | /api/admin/files/{id}/appel | Personnel autorisé |
| POST | /api/admin/tickets/{id}/debut | Personnel autorisé |
| POST | /api/admin/tickets/{id}/fin | Personnel autorisé |
| POST | /api/admin/tickets/{id}/expiration | Personnel autorisé |
| GET | /api/admin/historique | Personnel autorisé |
| GET | /api/admin/statistiques | Personnel autorisé |

Exemple de réponse de suivi à convenir ensemble :

```json
{
  "id": 3,
  "numero": "A003",
  "statut": "EN_ATTENTE",
  "position": 3,
  "personnesAvant": 2,
  "attenteMinutes": 20,
  "heurePassageEstimee": "2026-12-01T08:20:00+03:00",
  "nombreReports": 0,
  "heureExpiration": null
}
```

Données fictives. Les dates réelles viennent du serveur. Utiliser des erreurs HTTP cohérentes (400, 401, 403, 404, 409) et un format JSON commun.

## 7. Tâches communes et ordre de réalisation

| Phase | Membre 1 | Membre 2 | Résultat attendu |
|---|---|---|---|
| 1 | Maquettes, projet Expo | PostgreSQL, projet Spring Boot | Projets initialisés, contrat API validé |
| 2 | Connexion, accueil | Authentification, catalogue | Connexion et recherche opérationnelles |
| 3 | Prise et suivi du ticket | Files, tickets, estimations | Un client peut prendre un ticket |
| 4 | Écrans manager et responsable | Affectations, appel, début, fin | Le personnel fait avancer la file |
| 5 | Report, expiration, notifications | Règles métier et envoi push | Cycle complet et retards gérés |
| 6 | APK, design final | Déploiement, tests API | Démonstration sur deux téléphones |

- [ ] Valider ensemble le modèle de données et les règles de gestion.
- [ ] Créer un dépôt GitHub commun et travailler sur des branches séparées.
- [ ] Intégrer régulièrement le frontend et le backend.
- [ ] Préparer le scénario de soutenance et la documentation.

## 8. Structure du dépôt

```text
QueueFree/
├── mobile/          # React Native / TypeScript — membre 1
├── backend/         # Spring Boot / Java — membre 2
│   └── src/main/resources/db/migration/  # migrations Flyway
├── database/        # scripts SQL de référence et tests
├── docs/            # maquettes, modèle de données, contrat API
├── .gitignore
└── README.md
```

## 9. Tests d’acceptation avant la présentation

- [ ] Un client s’inscrit et se connecte.
- [ ] Le manager crée un service et affecte un responsable.
- [ ] Le responsable ouvre la file.
- [ ] Le client sélectionne Banque > Antananarivo > Analakely > établissement de démonstration > Dépôt de dossier.
- [ ] Le client obtient un ticket visible sur le téléphone du responsable.
- [ ] Avec cinq tickets, A003 reporte son passage et devient cinquième sans changer de numéro.
- [ ] Un nouveau ticket arrive derrière A003 ; un deuxième report est refusé.
- [ ] Le responsable appelle le premier client et les positions se mettent à jour.
- [ ] Un client présent passe en cours puis terminé.
- [ ] Un client absent expire après le délai ; il peut reprendre un ticket.
- [ ] Un client sur place rejoint la même file qu’un client mobile.
- [ ] Un ticket actif supplémentaire est refusé.
- [ ] Une file fermée refuse les nouveaux tickets.
- [ ] Un responsable ne peut pas modifier la file d’un autre établissement.
- [ ] Les notifications arrivent sur un appareil compatible configuré.
- [ ] Les historiques et statistiques reflètent les opérations.

## 10. Périmètre et limites

- MVP : un seul guichet par file, une file par service, trois rôles et deux espaces mobiles.
- Les établissements et comptes managers initiaux sont préenregistrés en base ; pas de troisième espace super-admin.
- Aucun GPS, carte, paiement ou traitement de dossier médical/bancaire.
- Pour la santé, uniquement les services non urgents acceptant les patients sans rendez-vous.
- L’estimation n’est pas une heure garantie. Les données de démonstration ne sont pas des horaires réels.
- Le polling actualise les écrans ouverts ; les alertes en arrière-plan nécessitent les notifications push.
- Mot de passe oublié, photo de profil, statistiques graphiques avancées et WebSocket : améliorations après le MVP.
- Les scripts SQL précédemment proposés restent à exécuter et à tester ; les fonctions de fermeture, la sécurité API, les notifications push et la planification serveur restent à implémenter. Le présent document est un plan de travail, pas une application déjà développée.
