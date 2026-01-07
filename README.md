# ENSET – Gestion des Salles et Examens

Application web full-stack pour la gestion des salles, examens et affectations au sein de l'ENSET Mohammedia. Le projet illustre une architecture client–serveur moderne avec un backend Spring Boot sécurisé (JWT) et un frontend React, ainsi qu'un ensemble complet de tests (unitaires, intégration et sécurité).

## Architecture

- **Backend** : Spring Boot 3, Java 17, Spring Data JPA, Spring Security, JWT
- **Base de données** : PostgreSQL (prod), H2 en mémoire (tests)
- **Frontend** : React 18, Vite, React Router, Axios
- **Tests backend** : JUnit 5, Mockito, MockMvc, Spring Security Test
- **Tests frontend** : Vitest (préconfiguré)

## Prérequis

- Java 17+
- Maven 3.9+
- Node.js 18+
- PostgreSQL 14+ (ou service compatible)

## Backend

### Configuration

Variables d'environnement conseillées (valeurs par défaut dans `backend/src/main/resources/application.properties`) :

- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
- `app.security.jwt.secret`
- `app.security.jwt.expiration-minutes`

### Démarrage (profil par défaut PostgreSQL)

```bash
cd backend
mvn spring-boot:run
```

### Tests backend (profil `test` + H2)

```bash
cd backend
mvn test
```

Les tests couvrent :

- Règles métier (capacités, conflits d'horaires)
- Sécurité (401 sans JWT, 403 rôle, injection SQL)
- Flows REST (création salle, examen, affectation)

### Comptes par défaut

- **admin / admin123** (ROLE_ADMIN)
- **teacher / teacher123** (ROLE_TEACHER)

## Frontend

### Installation & développement

```bash
cd frontend
npm install
npm run dev
```

L'application est accessible sur `http://localhost:5173` et consomme le backend via le proxy `/api` (configuré dans `frontend/vite.config.ts`).

### Tests frontend

```bash
cd frontend
npm run test
```

## Structure

```
backend/
  src/main/java/com/enset/exammanagement
    controller/        # REST API (auth, salles, examens)
    service/           # Services métiers + implémentations
    repository/        # Accès base de données (Spring Data JPA)
    model/             # Entités JPA (Room, Exam, UserAccount, Role)
    security/          # JWT, filtres, configuration Spring Security
    dto/               # Objets de transport (requêtes / réponses)
    exception/         # Gestion d'erreurs et règles métier
    config/            # Initialisation comptes par défaut
  src/test/java/...    # Tests unitaires et intégration (JUnit, MockMvc)
frontend/
  src/pages/           # Pages React (Login, Salles, Examens, Affectations)
  src/services/        # Clients API Axios (auth, salles, examens)
  src/components/      # Layout, protection des routes, etc.
  src/context/         # AuthContext + gestion JWT côté client
```

## Validation

1. Lancer le backend (`mvn spring-boot:run`)
2. Lancer le frontend (`npm run dev`)
3. Se connecter via la page Login avec les comptes fournis
4. Vérifier :
   - CRUD salles (ROLE_ADMIN)
   - CRUD examens (ROLE_ADMIN)
   - Consultation (ROLE_ADMIN / ROLE_TEACHER)
   - Affectation salles (ROLE_ADMIN)
5. Exécuter les tests backend (`mvn test`) pour valider les règles et la sécurité

## Notes

- Les JWT sont générés côté backend et stockés côté frontend (localStorage) pour les appels API.
- Le proxy Vite redirige `/api` vers `http://localhost:8080` en développement.
- Adapter `app.security.jwt.secret` avec une clé robuste en production.
