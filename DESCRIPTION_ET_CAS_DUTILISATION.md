# Smart Procedure Assistant — Description, contexte et cas d’utilisation

## 1. Description claire de l’application

**Smart Procedure Assistant** est un assistant intelligent intégré à un outil
documentaire interne (type **OneSource**) qui contient les procédures de
l’entreprise. Il permet à un agent de service client de **décrire une situation
en langage naturel** et d’obtenir directement :

1. la **procédure adaptée** (les étapes à suivre, numérotées) ;
2. le **document source** d’où proviennent les étapes (titre, passage concerné),
   consultable en un clic pour vérification.

L’agent reste responsable : il lit la procédure, vérifie la source, puis
répond au client. L’application répond **uniquement à partir des documents
présents dans l’application** (RAG) : si aucun document ne correspond, elle
demande une précision au lieu d’inventer une réponse. Chaque agent ne peut
consulter que les documents de **son département** (sauf l’administrateur).

**En une phrase :** *avant, l’agent cherchait manuellement dans des milliers de
documents ; maintenant, il décrit la situation du client et reçoit directement
la bonne procédure, avec sa source.*

### Les 5 pages

| Page | Rôle |
|---|---|
| **Recherche IA** (accueil) | Décrire une situation → procédure + étapes + sources ; filtres département / catégorie / type de client ; feedback |
| **Mes procédures** | Procédures enregistrées par l’agent, réouverture en un clic |
| **Documents** | Parcourir, ouvrir et (admin) importer/supprimer les documents |
| **Historique** | Retrouver et rouvrir ses anciennes recherches |
| **Paramètres** | Profil, changement de mot de passe, préférences de recherche |

### Comptes de démonstration

| Utilisateur | Email | Mot de passe | Droits |
|---|---|---|---|
| Administrateur | `admin@company.local` | `admin123` | Tous départements + gestion des documents |
| Agent Service Client | `agent.sc@company.local` | `agent123` | Service Client uniquement |
| Agent RH | `agent.rh@company.local` | `agent123` | Ressources Humaines uniquement |
| Agent Informatique | `agent.info@company.local` | `agent123` | Informatique uniquement |
| Agent Finance | `agent.fin@company.local` | `agent123` | Finance uniquement |

---

## 2. Contexte

### 2.1 Contexte métier

Dans une entreprise, le **service client est le premier point de contact avec le
client**. L’agent doit répondre **vite et correctement, pendant que le client
attend**. Pour cela, il suit des procédures précises (réclamations, facturation,
modification de contrat, incidents…).

Ces procédures sont réunies dans un outil interne appelé **OneSource**, qui
contient des centaines, voire des milliers de documents, qui évoluent avec les
offres et les règles de l’entreprise.

### 2.2 Le problème

Un agent ne peut pas apprendre tous ces documents par cœur. Chercher une
information reste difficile, car il faut d’abord savoir **dans quel document**
elle se trouve, puis le parcourir pour trouver le bon passage.

- **Pour le client :** attente plus longue, risque de réponse incomplète ou
  fausse, baisse de satisfaction.
- **Pour l’agent :** stress, perte de temps, formation plus difficile
  (surtout pour les nouveaux).

### 2.3 La solution apportée

L’entreprise conserve OneSource et ses documents, et y ajoute une **couche
d’intelligence artificielle fondée sur le RAG** (*Retrieval-Augmented
Generation*) :

1. L’agent pose sa question en langage naturel.
2. Le système recherche les passages pertinents dans les documents internes
   (recherche par le **sens**, via des embeddings), limités aux documents que
   l’agent est autorisé à voir.
3. Un modèle de langage (LLM, Gemini via LangChain4j) rédige la réponse
   **à partir de ces passages uniquement**, avec le lien vers la source.
4. Si rien de pertinent n’est trouvé, l’assistant demande une précision
   au lieu d’inventer.

Cette approche réutilise un modèle existant (aucun entraînement) et met à jour
l’index quand les procédures changent.

### 2.4 Architecture en résumé

```
Agent → Interface React → API Spring Boot → Service RAG
                                              ├─ recherche vectorielle (documents indexés)
                                              └─ LLM Gemini (génération sourcée)
            ← réponse : procédure + étapes + document source
```

- **Indexation** (à l’import et au premier démarrage) : extraction du texte
  (Apache Tika) → découpage en passages → embeddings → stockage local (H2).
- **Recherche** (à chaque question) : embedding de la question → similarité
  cosinus → filtrage (département, catégorie, type de client, droits de
  l’agent) → génération ancrée sur les passages, avec sources.

---

## 3. Cas d’utilisation

### UC1 — Se connecter en tant qu’agent

- **Acteur :** agent (tous départements) ou administrateur
- **Description :** l’utilisateur accède à son espace avec ses identifiants ;
  son département détermine les documents auxquels il aura accès.
- **Préconditions :** l’application est démarrée.
- **Flux principal :**
  1. L’utilisateur saisit son email et son mot de passe.
  2. Le système vérifie les identifiants et ouvre une session (jeton).
  3. L’utilisateur arrive sur la page **Recherche IA**, avec son nom et son
     département affichés dans l’en-tête.
- **Flux alternatifs :** mot de passe incorrect → message d’erreur, accès refusé.
- **Résultat :** session ouverte, accès filtré au département de l’utilisateur.

### UC2 — Rechercher une procédure à partir d’une situation (cas principal)

- **Acteur :** agent connecté
- **Description :** en pleine conversation avec un client, l’agent décrit la
  situation en langage naturel et obtient la procédure à suivre.
- **Préconditions :** session ouverte ; documents indexés présents.
- **Flux principal :**
  1. L’agent tape la situation dans la barre de recherche
     (ex. « Un client souhaite résilier son abonnement avant la fin de son engagement »).
  2. Il peut sélectionner des filtres : département, catégorie, type de client.
  3. Il clique sur **Analyser**.
  4. Le système recherche les passages pertinents **parmi les documents
     autorisés pour son département**.
  5. La procédure s’affiche : titre, étapes numérotées, informations
     complémentaires et sources documentaires.
  6. L’agent ouvre la source pour vérifier, puis applique la procédure.
- **Flux alternatifs :**
  - Question vague ou hors documents → demande de précision (UC3).
  - Questions sur un autre département → aucun document retourné (droits).
- **Résultat :** procédure adaptée affichée en quelques secondes, avec sa source.

### UC3 — Demander des précisions quand la situation est ambiguë

- **Acteur :** agent connecté
- **Description :** si la description ne permet pas d’identifier une procédure
  avec certitude, l’assistant pose une question de précision au lieu de deviner.
- **Flux principal :**
  1. L’agent pose une question vague (ex. « Un client a un problème, que faire ? »).
  2. L’assistant répond : « Précisions nécessaires… » (type de situation,
     département, profil du client).
  3. L’agent ajoute la précision dans la barre de recherche et clique à nouveau
     sur Analyser.
  4. La recherche reprend avec le contexte complet et affiche la procédure.
- **Résultat :** pas de réponse inventée ; la procédure est trouvée après précision.

### UC4 — Consulter le document source

- **Acteur :** agent connecté
- **Description :** vérifier d’où vient la procédure proposée.
- **Flux principal :**
  1. Dans la carte de réponse, l’agent clique sur **« Voir le document »**.
  2. Le document complet s’ouvre (titre, département, catégorie, texte intégral).
  3. L’agent vérifie le passage correspondant, puis referme la fenêtre.
- **Résultat :** réponse traçable jusqu’au document officiel.

### UC5 — Enregistrer une procédure (« Mes procédures »)

- **Acteur :** agent connecté
- **Description :** garder sous la main les procédures fréquentes.
- **Flux principal :**
  1. Sur une réponse de recherche, l’agent clique sur
     **« Enregistrer dans Mes procédures »**.
  2. La procédure apparaît dans la page **Mes procédures** (badge dans le menu).
  3. L’agent peut la rouvrir à tout moment, ou la retirer de sa liste.
- **Résultat :** accès rapide aux procédures utiles, par agent.

### UC6 — Historique et feedback

- **Acteur :** agent connecté
- **Description :** retrouver ses anciennes recherches et évaluer les réponses.
- **Flux principal :**
  1. L’agent ouvre la page **Historique** (ou le panneau « Historique récent »).
  2. Il clique sur une ancienne recherche : la conversation se rouvre.
  3. Sous chaque réponse, il peut indiquer si elle est utile (👍 / 👎).
- **Résultat :** historique personnel persistant ; retours utiles pour améliorer le corpus et les réponses.

### UC7 — Importer un document (administrateur)

- **Acteur :** administrateur uniquement
- **Description :** ajouter une nouvelle procédure au corpus de l’application.
- **Flux principal :**
  1. L’administrateur ouvre la page **Documents** et dépose un fichier
     (PDF, Word, TXT) avec ses métadonnées (titre, département, catégorie,
     type de client).
  2. Le texte est extrait, découpé en passages, et chaque passage est indexé
     (embedding + métadonnées).
  3. Le document est immédiatement retrouvable par la recherche IA.
- **Flux alternatifs :** un agent non administrateur ne voit pas le formulaire
  d’import et se voit refuser l’opération par l’API.
- **Résultat :** le nouveau document fait partie des sources de l’assistant.

### UC8 — Supprimer un document (administrateur)

- **Acteur :** administrateur uniquement
- **Flux principal :**
  1. L’administrateur clique sur **Supprimer** d’un document (confirmation).
  2. Le document et ses passages indexés sont supprimés.
  3. Une recherche sur ce sujet ne retourne plus ce document.
- **Résultat :** corpus à jour, anciennes procédures retirées des réponses.

### UC9 — Paramètres : profil, mot de passe, préférences

- **Acteur :** agent connecté
- **Flux principal :**
  1. Page **Paramètres** : l’agent voit son profil (nom, email, département, rôle).
  2. Il peut changer son mot de passe (ancien + nouveau).
  3. Il peut définir ses filtres de recherche par défaut (département, type de
     client), appliqués automatiquement sur la page Recherche IA.
- **Résultat :** compte et préférences à jour.

### UC10 — Persistance et continuité de service

- **Description :** les documents indexés, les comptes, l’historique et les
  procédures enregistrées sont stockés localement (base H2 en fichier) et
  **survivent au redémarrage** du backend. Si le service IA (Gemini) est
  indisponible ou sans clé, un moteur local prend le relais : l’outil reste
  utilisable.

---

## 4. Questions de test et résultats obtenus

### 4.1 Questions métier (résultat attendu = document en tête des sources)

| # | Utilisateur | Question à poser | Filtres | Résultat obtenu lors des tests | Statut |
|---|---|---|---|---|---|
| 1 | agent.sc | Un client souhaite résilier son abonnement avant la fin de son engagement | — | **Guide de résiliation anticipée** (4 étapes, score ≈ 0,86) | ✅ OK |
| 2 | agent.sc | Un client a déposé une réclamation et conteste la première réponse | — | **Traitement des réclamations clients** | ✅ OK |
| 3 | agent.sc | Un client demande à être remboursé suite à un achat | — | **Remboursement d’un client** | ✅ OK |
| 4 | agent.sc | Un client a changé d’adresse et veut mettre à jour ses coordonnées | — | **Mise à jour des coordonnées client** | ✅ OK |
| 5 | agent.rh | Un employé demande un congé parental pour la naissance de son enfant | — | **Procédure de congé parental** (compte admin/RH) | ✅ OK |
| 6 | agent.rh | Un manager veut inscrire un employé à une formation | — | **Demande de formation** | ✅ OK |
| 7 | agent.info | Un employé a oublié son mot de passe et ne peut plus se connecter | — | **Mot de passe oublié** | ✅ OK |
| 8 | agent.info | Un serveur est tombé en panne de disque dur | — | **Restauration de sauvegarde serveur** | ✅ OK |
| 9 | agent.info | Un employé en télétravail a besoin d’un accès VPN | — | **Accès VPN pour les employés** | ✅ OK |
| 10 | agent.fin | Un employé veut se faire rembourser ses frais de déplacement | — | **Note de frais professionnel** | ✅ OK |

### 4.2 Questions de précision (l’assistant ne doit pas inventer)

| # | Utilisateur | Question | Résultat obtenu | Statut |
|---|---|---|---|---|
| 11 | agent.sc | Un client a un problème, que dois-je faire ? | Demande de précision, aucune procédure proposée | ✅ OK |
| 12 | admin | Recette de tarte au chocolat / Quelle est la météo demain ? | Demande de précision (hors documents) | ✅ OK |
| 13 | admin | Question 1 avec filtre Catégorie = Formation | Demande de précision (filtre respecté, scores ≈ 0,54 < seuil) | ✅ OK |

### 4.3 Sécurité et droits d’accès

| # | Test | Résultat obtenu | Statut |
|---|---|---|---|
| 14 | agent.sc demande un congé parental (document RH) | Aucun document RH retourné, demande de précision | ✅ OK |
| 15 | Recherche sans jeton (non connecté) | Refus **401** | ✅ OK |
| 16 | Connexion avec un mauvais mot de passe | Refus (400) | ✅ OK |
| 17 | `GET /api/agents` avec un compte agent simple | **403 Interdit** | ✅ OK |
| 18 | `GET /api/agents` avec le compte admin | Liste des 5 comptes retournée | ✅ OK |
| 19 | `GET /api/documents/{id inconnu}` | **404** avec message d’erreur | ✅ OK |

### 4.4 Fonctions autour de la recherche

| # | Test | Résultat obtenu | Statut |
|---|---|---|---|
| 20 | Enregistrer la procédure de résiliation (agent.sc) | « saved », visible dans Mes procédures (1 élément) | ✅ OK |
| 21 | Retirer cette procédure enregistrée | « removed », liste vide à nouveau | ✅ OK |
| 22 | Historique : liste des conversations de l’agent | Conversation retrouvée avec son aperçu | ✅ OK |
| 23 | Rouvrir une conversation de l’historique | Messages agent/assistant restaurés (2 messages) | ✅ OK |
| 24 | Envoyer un feedback 👍 sur une réponse | « saved » confirmé | ✅ OK |
| 25 | Changer le mot de passe admin, se reconnecter, remettre l’ancien | « changed » aux deux étapes, connexion OK avec le nouveau | ✅ OK |

### 4.5 Documents (administrateur)

| # | Test | Résultat obtenu | Statut |
|---|---|---|---|
| 26 | Créer un document par texte (« Restauration sauvegarde ») puis le rechercher | Document créé et retrouvé en tête des sources | ✅ OK |
| 27 | Importer un vrai fichier **PDF** (« Facture impayée ») | Texte extrait correctement, document présent dans la liste (11 documents) | ✅ OK |
| 28 | Rechercher le sujet du PDF importé | Le PDF importé arrive en tête des sources | ✅ OK |
| 29 | Supprimer ce document (DELETE) | « deleted », compteur revenu à 10 documents | ✅ OK |
| 30 | Liste des départements (`GET /api/departments`) | Direction, Finance, Informatique, Ressources Humaines, Service Client | ✅ OK |

### 4.6 Persistance et cas limites

| # | Test | Résultat obtenu | Statut |
|---|---|---|---|
| 31 | Redémarrer le backend après indexation | Documents, comptes et historique toujours présents (11 documents persistés avant suppression du document de test) | ✅ OK |
| 32 | Question sans accents / avec fautes : « un client ve resilier son abonement… » | Procédure de résiliation retrouvée | ✅ OK |
| 33 | Question reformulée avec d’autres mots | Procédure retrouvée par le sens (embeddings Gemini) | ✅ OK |
| 34 | PDF 100 % scanné (image) | ⚠️ Limite connue : pas de texte extractible sans OCR | ⚠️ À améliorer |

### 4.7 Synthèse des tests automatisés

- **Tests unitaires et d’intégration backend** (`mvn clean test`) : orchestration
  de la recherche (réponse ancrée + sources, filtre de droits par département),
  persistance locale (documents, vecteurs, utilisateurs, conversations,
  procédures enregistrées), jeton JWT (émission/vérification/altération),
  gestion d’erreurs (404/403). **Tous verts.**
- **Build frontend** (`npm run build`) : OK.

---

## 5. Limites connues

- Sans clé Gemini, le moteur local est lexical : les synonymes éloignés sont moins bien classés.
- Les PDF 100 % scannés (images) ne contiennent pas de texte extractible (OCR non intégré).
- La recherche vectorielle locale calcule la similarité en mémoire sur l’ensemble des passages : adaptée au volume actuel, à optimiser (index dédié type ChromaDB) si le corpus grandit fortement.
- Comptes et secret JWT de démonstration : à remplacer en production.
