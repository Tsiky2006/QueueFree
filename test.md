# QueueFree — URLs à tester

URL de base : `http://localhost:8080`

## Authentification

Les routes protégées attendent l’en-tête :

```http
Authorization: Bearer <TOKEN>
```

Comptes de démonstration (mot de passe commun `Demo1234!`) :

| Rôle | Email |
|---|---|
| Client | `client1@example.com` à `client5@example.com` |
| Manager | `manager.bni@example.com`, `manager.hopital@example.com`, `manager.dentiste@example.com` |
| Responsable | `responsable.bni@example.com`, `responsable.consultation@example.com`, `responsable.dentaire@example.com`, `responsable.laboratoire@example.com`, `responsable.cabinet@example.com` |

> Pour tester en dehors des horaires d’ouverture, démarrer l’application avec `QUEUE_ENFORCE_HOURS=false`.

---

## 1. Authentification — public

| Méthode | URL | Description | Corps |
|---|---|---|---|
| POST | `/api/auth/register` | Inscription client | `nom`, `prenom`, `email`, `motDePasse`, `telephone`, `adresse` |
| POST | `/api/auth/login` | Connexion | `email`, `motDePasse` |

Exemple :

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"client1@example.com","motDePasse":"Demo1234!"}'
```

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nom":"Test","prenom":"Client","email":"nouveau@example.com","motDePasse":"Password1!","telephone":"0340000000"}'
```

---

## 2. Catalogue — public en GET

| Méthode | URL | Description | Paramètres |
|---|---|---|---|
| GET | `/api/categories` | Liste des catégories | — |
| GET | `/api/lieux` | Liste des lieux | `ville`, `quartier` (optionnels) |
| GET | `/api/lieux/villes` | Liste des villes | — |
| GET | `/api/lieux/quartiers` | Liste des quartiers | `ville` (optionnel) |
| GET | `/api/etablissements` | Recherche d’établissements | `categorieId`, `categorie`, `ville`, `quartier`, `q`, `statut` |
| GET | `/api/etablissements/{id}` | Détail d’un établissement | — |
| GET | `/api/etablissements/{id}/services` | Services actifs d’un établissement | — |
| GET | `/api/services/{id}` | Détail d’un service | — |
| GET | `/api/services/{id}/file` | File du jour d’un service | — |
| GET | `/api/files/{id}` | Détail d’une file | Authentification requise |

Exemples :

```bash
curl "http://localhost:8080/api/lieux?ville=Antananarivo&quartier=Analakely"
curl "http://localhost:8080/api/lieux/quartiers?ville=Antananarivo"
curl "http://localhost:8080/api/etablissements?categorie=Banque&ville=Antananarivo&quartier=Analakely"
curl "http://localhost:8080/api/etablissements/1/services"
curl "http://localhost:8080/api/services/1/file"
```

---

## 3. Espace client / utilisateur connecté

| Méthode | URL | Description | Auth |
|---|---|---|---|
| GET | `/api/me` | Profil courant | Connecté |
| PATCH | `/api/me` | Modifier le profil | Connecté |
| GET | `/api/me/tickets/actif` | Ticket actif du client | Client |
| GET | `/api/me/tickets` | Historique des tickets du client | Client |
| GET | `/api/me/notifications` | Notifications du compte | Connecté |
| PATCH | `/api/me/notifications/{id}` | Marquer une notification comme lue | Connecté |
| GET | `/api/me/appareils` | Appareils push du compte | Connecté |
| POST | `/api/me/appareils` | Enregistrer un appareil push | Connecté |
| DELETE | `/api/me/appareils/{token}` | Désactiver un appareil push | Connecté |

Exemples :

```bash
curl http://localhost:8080/api/me -H "Authorization: Bearer $TOKEN"
curl http://localhost:8080/api/me/tickets/actif -H "Authorization: Bearer $TOKEN"
curl http://localhost:8080/api/me/tickets -H "Authorization: Bearer $TOKEN"
curl http://localhost:8080/api/me/notifications -H "Authorization: Bearer $TOKEN"
```

```bash
curl -X PATCH http://localhost:8080/api/me \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nom":"RAKOTO","prenom":"Jean","telephone":"0340000000","adresse":"Antananarivo"}'
```

```bash
curl -X POST http://localhost:8080/api/me/appareils \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tokenPush":"ExponentPushToken[xxxxxxxx]","plateforme":"android"}'
```

```bash
curl -X PATCH http://localhost:8080/api/me/notifications/1 \
  -H "Authorization: Bearer $TOKEN"
```

```bash
curl -X DELETE "http://localhost:8080/api/me/appareils/ExponentPushToken%5Bxxxxxxxx%5D" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 4. Tickets — client et personnel

| Méthode | URL | Description | Auth |
|---|---|---|---|
| POST | `/api/files/{idFile}/tickets` | Prendre un ticket dans une file | Client ou personnel autorisé |
| GET | `/api/tickets/{id}` | Suivi d’un ticket | Propriétaire ou personnel autorisé |
| POST | `/api/tickets/{id}/report` | Reporter le ticket (une seule fois, avant appel) | Client propriétaire |
| POST | `/api/tickets/{id}/annulation` | Annuler un ticket en attente | Client propriétaire |

Client mobile :

```bash
curl -X POST http://localhost:8080/api/files/1/tickets \
  -H "Authorization: Bearer $TOKEN_CLIENT" \
  -H "Content-Type: application/json" \
  -d '{"tempsDeplacement":10,"origine":"MOBILE"}'
```

Ticket sur place créé par le personnel :

```bash
curl -X POST http://localhost:8080/api/files/1/tickets \
  -H "Authorization: Bearer $TOKEN_PERSONNEL" \
  -H "Content-Type: application/json" \
  -d '{"origine":"SUR_PLACE"}'
```

```bash
curl http://localhost:8080/api/tickets/1 -H "Authorization: Bearer $TOKEN"
curl -X POST http://localhost:8080/api/tickets/1/report -H "Authorization: Bearer $TOKEN_CLIENT"
curl -X POST http://localhost:8080/api/tickets/1/annulation -H "Authorization: Bearer $TOKEN_CLIENT"
```

---

## 5. Administration — Manager / Responsable

### Établissement

| Méthode | URL | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/etablissement` | Établissement du manager | Manager |
| PATCH | `/api/admin/etablissement` | Modifier l’établissement | Manager |

```bash
curl http://localhost:8080/api/admin/etablissement -H "Authorization: Bearer $TOKEN_MANAGER"
```

```bash
curl -X PATCH http://localhost:8080/api/admin/etablissement \
  -H "Authorization: Bearer $TOKEN_MANAGER" \
  -H "Content-Type: application/json" \
  -d '{"description":"Nouvelle description","telephone":"0200000000","heureOuverture":"08:00:00","heureFermeture":"17:00:00"}'
```

### Services

| Méthode | URL | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/services` | Services du périmètre | Manager ou Responsable |
| POST | `/api/admin/services` | Créer un service | Manager |
| PATCH | `/api/admin/services/{id}` | Modifier un service | Manager |
| DELETE | `/api/admin/services/{id}` | Désactiver un service | Manager |

```bash
curl http://localhost:8080/api/admin/services -H "Authorization: Bearer $TOKEN"
```

```bash
curl -X POST http://localhost:8080/api/admin/services \
  -H "Authorization: Bearer $TOKEN_MANAGER" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Nouveau service","description":"Test","dureeMoyenne":10,"heureOuverture":"08:00:00","heureFermeture":"16:00:00","prefixeTicket":"N","statut":true}'
```

```bash
curl -X PATCH http://localhost:8080/api/admin/services/1 \
  -H "Authorization: Bearer $TOKEN_MANAGER" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Service modifie","dureeMoyenne":15}'
```

```bash
curl -X DELETE http://localhost:8080/api/admin/services/1 -H "Authorization: Bearer $TOKEN_MANAGER"
```

### Responsables et affectations

| Méthode | URL | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/responsables` | Responsables de l’établissement | Manager |
| POST | `/api/admin/responsables` | Créer un responsable | Manager |
| GET | `/api/admin/affectations` | Affectations du périmètre | Manager ou Responsable |
| POST | `/api/admin/affectations` | Affecter un responsable à un service | Manager |
| DELETE | `/api/admin/affectations/{id}` | Désactiver une affectation | Manager |

```bash
curl http://localhost:8080/api/admin/responsables -H "Authorization: Bearer $TOKEN_MANAGER"
```

```bash
curl -X POST http://localhost:8080/api/admin/responsables \
  -H "Authorization: Bearer $TOKEN_MANAGER" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Nouveau","prenom":"Responsable","email":"responsable.test@example.com","motDePasse":"Password1!","telephone":"0340000000"}'
```

```bash
curl http://localhost:8080/api/admin/affectations -H "Authorization: Bearer $TOKEN"
```

```bash
curl -X POST http://localhost:8080/api/admin/affectations \
  -H "Authorization: Bearer $TOKEN_MANAGER" \
  -H "Content-Type: application/json" \
  -d '{"idResponsable":2,"idService":1}'
```

```bash
curl -X DELETE http://localhost:8080/api/admin/affectations/1 -H "Authorization: Bearer $TOKEN_MANAGER"
```

### Files d’attente

| Méthode | URL | Description | Auth |
|---|---|---|---|
| POST | `/api/admin/services/{id}/files` | Ouvrir la file du jour d’un service | Manager ou Responsable affecté |
| GET | `/api/admin/services/{id}/tickets` | Tickets du jour d’un service | Manager ou Responsable affecté |
| GET | `/api/admin/files/{id}` | Détail d’une file | Manager ou Responsable affecté |
| GET | `/api/admin/files/{id}/tickets` | Tickets d’une file | Manager ou Responsable affecté |
| POST | `/api/admin/files/{id}/fermeture` | Fermer une file | Manager ou Responsable affecté |
| POST | `/api/admin/files/{id}/appel` | Appeler le prochain ticket | Manager ou Responsable affecté |

```bash
curl -X POST http://localhost:8080/api/admin/services/1/files -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl http://localhost:8080/api/admin/services/1/tickets -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl http://localhost:8080/api/admin/files/1 -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl http://localhost:8080/api/admin/files/1/tickets -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

Fermeture simple (les tickets actifs continuent) :

```bash
curl -X POST "http://localhost:8080/api/admin/files/1/fermeture?definitive=false" \
  -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

Fermeture définitive :

```bash
curl -X POST "http://localhost:8080/api/admin/files/1/fermeture?definitive=true" \
  -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

```bash
curl -X POST http://localhost:8080/api/admin/files/1/appel -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

> `POST /api/admin/files/{id}/appel` retourne `204 No Content` si aucun ticket n’est en attente.

### Traitement des tickets

| Méthode | URL | Description | Auth |
|---|---|---|---|
| POST | `/api/admin/tickets/{id}/debut` | Démarrer le service | Manager ou Responsable affecté |
| POST | `/api/admin/tickets/{id}/fin` | Terminer le service | Manager ou Responsable affecté |
| POST | `/api/admin/tickets/{id}/expiration` | Marquer un ticket appelé comme absent | Manager ou Responsable affecté |

```bash
curl -X POST http://localhost:8080/api/admin/tickets/1/debut -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl -X POST http://localhost:8080/api/admin/tickets/1/fin -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl -X POST http://localhost:8080/api/admin/tickets/1/expiration -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

### Historique et statistiques

| Méthode | URL | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/historique` | Historique filtré | Manager ou Responsable |
| GET | `/api/admin/statistiques` | Statistiques filtrées | Manager ou Responsable |

Paramètres : `serviceId`, `ticketId`, `action`, `from`, `to` pour l’historique ; `serviceId`, `from`, `to` pour les statistiques.

```bash
curl "http://localhost:8080/api/admin/historique" -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl "http://localhost:8080/api/admin/historique?action=CREATION" -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl "http://localhost:8080/api/admin/historique?serviceId=1&from=2026-12-01T00:00:00%2B03:00&to=2026-12-31T23:59:59%2B03:00" -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

```bash
curl "http://localhost:8080/api/admin/statistiques" -H "Authorization: Bearer $TOKEN_PERSONNEL"
curl "http://localhost:8080/api/admin/statistiques?serviceId=1" -H "Authorization: Bearer $TOKEN_PERSONNEL"
```

---

## 6. Accès à vérifier

| Cas | Attendu |
|---|---|
| Requête sans token sur une route protégée | `401 Unauthorized` |
| Token invalide ou expiré | `401 Unauthorized` |
| Client sur `/api/admin/**` | `403 Forbidden` |
| Responsable sur un service non affecté | `403 Forbidden` |
| Manager sur un autre établissement | `403 Forbidden` |
| Client sur le ticket d’un autre client | `403 Forbidden` |
| Ticket actif supplémentaire pour le même client | `409 Conflict` |
| Deuxième report du même ticket | `409 Conflict` |
| File fermée manuellement | `409 Conflict` |
| Service ou établissement désactivé | `409 Conflict` |
| Ressource inexistante | `404 Not Found` |
| Corps de requête invalide | `400 Bad Request` |

---

## 7. Scénario complet conseillé

1. `POST /api/auth/login` avec `client1@example.com`.
2. `GET /api/categories`, `/api/lieux`, `/api/etablissements`, `/api/etablissements/{id}/services`.
3. `POST /api/admin/services/{id}/files` avec un manager/responsable pour ouvrir la file.
4. `POST /api/files/{idFile}/tickets` avec le client.
5. `GET /api/tickets/{id}` et `GET /api/me/tickets/actif`.
6. `POST /api/tickets/{id}/report`, puis vérifier le refus du deuxième report.
7. `POST /api/admin/files/{idFile}/appel` avec le personnel.
8. `POST /api/admin/tickets/{id}/debut`, puis `POST /api/admin/tickets/{id}/fin`.
9. Vérifier `GET /api/me/notifications`, `/api/admin/historique` et `/api/admin/statistiques`.
10. Tester l’expiration avec un ticket appelé et `POST /api/admin/tickets/{id}/expiration`, ou attendre la tâche planifiée.
