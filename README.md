# Smart Procedure Assistant

Assistant intelligent pour les agents : l’agent se connecte, décrit la situation
du client en langage naturel, et l’assistant retourne la procédure adaptée
(étapes à suivre) **avec le document source**, en se basant uniquement sur les
documents de procédure contenus dans l’application.

**Stack** : React (JS) + Spring Boot / Java 21 (architecture en couches
controller → service → repository), RAG
(Gemini via LangChain4j si clé fournie, sinon moteur local), Apache Tika.

Backend (`backend/src/main/java/com/company/smartprocedure/`) :

- `controller/` : Auth, Agent, Department, Document, Search, History
- `service/` : Auth, Agent, Department, Document, Search, Rag,
  Embedding (interface + Gemini/local), VectorSearch, Gemini, Extraction, Indexing
- `repository/` : Agent, Department, Document, SearchHistory, SavedProcedure
  (implémentations JDBC/H2 locales ; MongoDB en profil `prod`)
- `model/` (+ `enums/` DocumentStatus, ClientType), `dto/request|response/`
- `config/` (Security, Mongo, Ai, Cors), `exception/`, `security/` (JWT)
- Configuration : `application.yml`

## Fonctionnement (sans Docker)

Aucun service externe requis par défaut :

- **Persistance locale** : base H2 en fichier (`backend/data/assistant.mv.db`),
  documents, passages vectoriels, utilisateurs, conversations et feedback y sont
  stockés — les données survivent aux redémarrages.
- **Recherche vectorielle locale** : embeddings stockés en base, similarité cosinus.
- **IA** : si `GEMINI_API_KEY` est définie → Gemini (`gemini-3.5-flash-lite` +
  `gemini-embedding-001`, via LangChain4j) ; sinon moteur local de secours
  (hachage lexical + extraction des passages), 100 % hors-ligne.

Au premier démarrage, l’application contient déjà **10 documents de procédure**
(Service Client, RH, Informatique, Finance), indexés automatiquement.
Avec Gemini, cette indexation initiale prend ~30–60 s ; les démarrages suivants
sont immédiats (données persistées).

### Flux d’une recherche

1. L’agent décrit la situation du client.
2. Embedding de la description + recherche vectorielle dans les passages indexés.
3. Filtrage par métadonnées (département, catégorie, type de client) **et par les
   droits de l’agent** (son département, sauf administrateur).
4. Génération ancrée sur les passages (Gemini ou moteur local) : étapes + sources.
5. Si rien de pertinent (score sous le seuil calibré) → demande de précision,
   jamais de réponse inventée.
6. L’agent peut indiquer si la procédure proposée est utile (feedback persisté).

## Comptes de démonstration

| Rôle | Email | Mot de passe | Accès |
|------|-------|--------------|-------|
| Administrateur | `admin@company.local` | `admin123` | Tous départements + gestion des documents |
| Agent Service Client | `agent.sc@company.local` | `agent123` | Service Client uniquement |
| Agent RH | `agent.rh@company.local` | `agent123` | RH uniquement |
| Agent Informatique | `agent.info@company.local` | `agent123` | Informatique uniquement |
| Agent Finance | `agent.fin@company.local` | `agent123` | Finance uniquement |

## Démarrage

```powershell
# Backend — http://localhost:8080
cd backend
mvn spring-boot:run

# Frontend — http://localhost:5173
cd ../frontend
npm install   # première fois
npm run dev
```

Pour utiliser Gemini (déjà détecté automatiquement si la clé est dans
l’environnement), définissez éventuellement :

```powershell
$env:GEMINI_API_KEY = "votre-clé"
$env:GEMINI_CHAT_MODEL = "gemini-3.5-flash-lite"          # optionnel
$env:GEMINI_EMBEDDING_MODEL = "gemini-embedding-001"     # optionnel
$env:APP_JWT_SECRET = "un-secret-long-et-aleatoire"      # production
$env:APP_DB_URL = "jdbc:h2:file:./data/assistant"        # optionnel
```

## API REST (toutes authentifiées sauf login/health)

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/auth/login` | Connexion agent → jeton |
| GET | `/api/auth/me` | Agent connecté |
| POST | `/api/search` | Recherche intelligente d’une procédure (conversation multi-tour : `conversationId`) |
| POST | `/api/feedback` | Retour utile / non utile sur une réponse |
| GET | `/api/conversations` | Mes conversations passées (historique) |
| GET | `/api/conversations/{id}` | Historique d’une conversation |
| POST / GET / DELETE | `/api/saved` | « Mes procédures » : enregistrer / lister / retirer |
| POST | `/api/auth/change-password` | Changer son mot de passe |
| POST | `/api/documents/upload` | Importer et indexer un fichier PDF/TXT/DOCX (admin) |
| POST | `/api/documents/text` | Indexer un document depuis un texte JSON (admin) |
| GET | `/api/documents` | Liste des documents |
| GET | `/api/documents/{id}` | Détail + texte intégral |
| DELETE | `/api/documents/{id}` | Supprimer un document et son index (admin) |
| GET | `/api/departments` | Départements du corpus |
| GET | `/api/health` | État du backend |

Exemple :

```bash
curl -X POST http://localhost:8080/api/search -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"situation":"Un client souhaite résilier son abonnement avant la fin de son engagement"}'
```

## Interface (5 pages)

- **Recherche IA** (accueil) : hero, barre de recherche « Analyser », filtres
  département / type de client / catégorie, conversation, carte de procédure
  (étapes, informations complémentaires, sources ouvrables, enregistrement,
  feedback) et panneau droit « Informations utiles » + « Historique récent ».
- **Mes procédures** : procédures enregistrées par l’agent.
- **Documents** : parcourir/ouvrir les documents du corpus (+ import admin).
- **Historique** : anciennes recherches, réouverture en un clic.
- **Paramètres** : profil, changement de mot de passe, préférences de recherche.

Structure : sidebar sombre (navigation, déconnexion) + header (notifications,
profil agent) + zone centrale + panneau de résultats à droite.

## Tests

```powershell
cd backend && mvn test     # orchestration RAG, persistance locale, JWT, ACL
cd frontend && npm run build
```

Un jeu de questions d’évaluation est fourni dans `evaluation/questions.csv`
(situations avec le document attendu, pour mesurer la pertinence du moteur).

## Plus tard (non utilisé pour l’instant)

Le profil `prod` (MongoDB + ChromaDB via Docker, voir `optional/docker-compose.yml`)
reste dans le code mais n’est pas requis : le mode local ci-dessus est le mode
actuel, sans Docker. Adaptateurs Mongo/Chroma présents et compilés, non exécutés.

## Limites connues

- Sans clé Gemini, le moteur local est lexical (synonymes éloignés moins bien
  classés) et la « génération » est une extraction des passages.
- Recherche vectorielle locale : cosinus calculé en mémoire sur l’ensemble des
  passages — adaptée au volume actuel, à optimiser (index dédié) si le corpus
  grandit fortement.
- OCR non intégré : les PDF 100 % scannés ne contiennent pas de texte extractible.
- Comptes et secret JWT de démonstration : à remplacer en production.
