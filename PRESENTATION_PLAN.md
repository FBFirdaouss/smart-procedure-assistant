# Plan de présentation — OneSource : ajouter une couche IA avec le RAG

**Durée totale : 15 min 00 — 5 membres — 3 min chacun**
**Slides principales : 15** (+ 3 slides d’annexe pour les questions, hors temps)
**Rythme :** ~1 minute par slide en moyenne. Objectif de répétition : **13 min 30** (la démo réelle prend toujours plus de temps que prévu).

## Répartition par membre

| Membre | Temps | Slides | Rôle |
|---|---|---|---|
| **M1** | 0:00 – 3:00 | 1 à 3 | Le problème (contexte métier et humain) |
| **M2** | 3:00 – 6:00 | 4 à 6 | La solution : principe RAG, architecture d’intégration, stack |
| **M3** | 6:00 – 9:00 | 7 à 9 | La théorie : pourquoi le RAG, découper, indexer, rechercher |
| **M4** | 9:00 – 12:00 | 10 à 12 | La réalisation : le code de la couche intelligente (recherche, génération, indexation + garde-fous) |
| **M5** | 12:00 – 15:00 | 13 à 15 | La validation : évaluation, démonstration, limites et conclusion |

**Fil conducteur (chaîne des transitions) :** M1 pose le problème → M2 répond « où placer l’IA ? » → M3 explique le principe → M4 montre le code → M5 prouve que ça marche (évaluation + démo) et conclut. Chaque membre termine par la question à laquelle le suivant répond.

**Règles communes**

- Une seule idée par slide, maximum 5 puces courtes à l’écran. Le détail se dit à l’oral.
- La personne qui parle avance la slide; M5 seul manipule la démonstration.
- Transitions obligatoires entre membres (texte fourni ci-dessous).
- Avant la soutenance : serveur backend + frontend déjà lancés, agent déjà connecté, navigateur en plein écran, vidéo de secours prête.

---

## DÉTAIL DES SLIDES

### M1 — Contexte et problématique (0:00 – 3:00)

#### Slide 1 — Titre (0:00 – 0:30)
**À afficher :**
- OneSource : ajouter une couche IA avec le RAG
- *Assistant intelligent de recherche de procédures pour les agents du service client*
- Noms des 5 membres + date/formation

**À dire (30 s) :** « Bonjour. Nous allons vous présenter notre projet : comment nous avons ajouté une couche d’intelligence artificielle à OneSource, l’outil documentaire du service client, sans le reconstruire. »

#### Slide 2 — Le contexte (0:30 – 1:30)
**À afficher :**
- Le service client = premier point de contact avec le client
- L’agent répond **vite et correctement, pendant que le client attend**
- Pour cela, il suit des procédures précises : réclamations, facturation, modification de contrat, incidents…
- Ces procédures vivent dans **OneSource** : des centaines, voire des milliers de documents, qui évoluent avec les offres et les règles

**Visuel :** schéma simple Agent → Client (appel) et Agent → OneSource (documents).

**À dire :** « Dans une entreprise, le service client est souvent le premier contact. L’agent doit répondre juste, et vite, car le client attend au téléphone. Pour l’aider, il existe des procédures précises, réunies dans l’outil interne OneSource : des centaines, voire des milliers de documents, qui évoluent avec les offres et les règles de l’entreprise. »

#### Slide 3 — Le problème (1:30 – 3:00)
**À afficher :**
- Un agent ne peut pas tout apprendre par cœur
- Chercher = d’abord savoir **où** chercher, puis parcourir le document
- Pour le **client** : attente plus longue, risque de réponse fausse ou incomplète, satisfaction en baisse
- Pour l’**agent** : stress, perte de temps, formation difficile (surtout les nouveaux)

**Visuel :** entonnoir documentaire — des milliers de documents → 1 passage utile.

**À dire :** « Le problème n’est pas l’absence d’information, c’est l’accès à l’information. L’agent doit d’abord savoir dans quel document chercher, puis le parcourir. Résultat : le client attend et peut recevoir une réponse incomplète ; l’agent perd du temps et se forme difficilement. Notre question centrale est donc : comment permettre à un agent de trouver la bonne procédure en quelques secondes, sans reconstruire le système existant ? »
**Transition vers M2 :** « Notre réponse commence par une idée simple : garder OneSource, y ajouter une couche IA — mais où exactement ? »

---

### M2 — Solution, intégration et stack (3:00 – 6:00)

#### Slide 4 — La solution : le principe du RAG (3:00 – 3:45)
**À afficher (gros, centré) :**
- **Garder OneSource et ses documents, ajouter une couche IA basée sur le RAG**
- L’agent pose sa question en langage naturel
- Le système retrouve les passages pertinents, puis le modèle rédige la réponse **avec la source**
- L’agent vérifie et reste responsable

**À dire :** « Notre solution : conserver OneSource et ses documents, et y ajouter une couche d’intelligence artificielle fondée sur le RAG — génération augmentée par récupération. L’agent pose sa question en langage naturel ; le système recherche les passages pertinents ; puis un modèle de langage rédige la réponse à partir de ces passages, avec un lien vers la source. L’agent vérifie et reste responsable de la réponse donnée au client. »

#### Slide 5 — Architecture avant / après (3:45 – 5:00)
**À afficher :** un seul schéma, en deux couleurs :
- **Avant (gris) :** Agent → OneSource → Documents
- **Après (gris + bleu) :** Agent → OneSource (interface) → API → **service RAG** → base vectorielle + LLM

**À dire :** « Avant : l’agent interroge OneSource, qui affiche des documents, et l’agent cherche à la main. Après : on ajoute une zone “Assistant” dans l’interface et un service séparé, le service RAG, accessible par API. Les documents et les droits d’accès existants sont réutilisés tels quels : on ne remplace rien, on ajoute. »
**Transition :** « Que contient cette couche, techquement ? »

#### Slide 6 — Stack technique (5:00 – 6:00)
**À afficher (tableau) :**

| Élément | Technologie |
|---|---|
| Interface | React (JavaScript) |
| Backend | Java 21 + Spring Boot, en couches controller → service → repository |
| IA — génération | **Gemini via LangChain4j** (modèle `gemini-3.5-flash-lite`) |
| IA — embeddings | **Gemini Embedding via LangChain4j** (`gemini-embedding-001`) |
| Lecture des documents | **Apache Tika** (PDF, Word, TXT → texte) |
| Recherche vectorielle | Vecteurs stockés en base locale + similarité cosinus (ChromaDB en option future) |
| Persistance locale | H2 en fichier (JDBC) — documents, vecteurs, historique |
| Sécurité | JWT signé HMAC — les droits viennent du compte connecté |
| Secours hors API | Moteur local (embeddings par hachage + extraction de passages) |

**À dire :** « Notre stack est volontairement classique côté application — React et Spring Boot. Pour l’intelligence, nous utilisons Gemini via la librairie LangChain4j : un modèle pour comprendre et générer, un modèle d’embedding pour représenter le sens des textes. Apache Tika lit les documents. Et tout tourne en local, sans Docker, avec un moteur de secours si la clé API n’est pas disponible. »
**Transition vers M3 :** « Maintenant, le principe théorique : pourquoi le RAG ? »

---

### M3 — Partie théorique RAG (6:00 – 9:00)

#### Slide 7 — Pourquoi le RAG ? (6:00 – 7:00)
**À afficher :**
- Un LLM seul **ne connaît pas** les procédures internes de l’entreprise
- Et il peut **inventer** une réponse plausible mais fausse
- **RAG = Retrieval-Augmented Generation** : on récupère d’abord les passages pertinents dans les documents, puis le LLM rédige **à partir de ces passages**, avec le lien vers la source
- On réutilise un modèle existant : **aucun entraînement** à réaliser

**À dire :** « Un modèle de langage classique ne connaît pas nos procédures internes, et pire, il peut inventer une réponse qui semble vraie. Le RAG corrige cela : avant de répondre, on va chercher les passages pertinents dans les documents officiels, et le modèle rédige uniquement à partir d’eux, en citant la source. Et comme on réutilise un modèle existant, il n’y a aucun entraînement coûteux à prévoir. »

#### Slide 8 — Découper et indexer (7:00 – 8:30)
**À afficher :**
- **Découper** : un passage court se retrouve plus précisément qu’un document entier → extraction, nettoyage, **chunks** (~800 caractères) + **métadonnées** (département, catégorie, type de client)
- **Indexer** : un **embedding** représente le sens d’un texte par un vecteur (une liste de nombres)
- Deux textes qui parlent de la même chose ont des vecteurs **proches**

**Visuel :** Document → [chunk 1][chunk 2][chunk 3] → vecteurs.

**À dire :** « Première étape : découper. Un document entier est trop gros pour être comparé précisément ; on le découpe en passages courts, avec leurs métadonnées : département, catégorie, type de client. Deuxième étape : indexer. Chaque passage est transformé en embedding, une liste de nombres qui représente son sens. Deux passages qui parlent de la même chose auront des vecteurs proches. Quand une procédure change, on met à jour son index — pas de réentraînement. »

#### Slide 9 — Rechercher (8:30 – 9:00)
**À afficher :**
- La **similarité** rapproche la question des passages du même sens
- Recherche **limitée aux documents autorisés** pour l’agent connecté
- Si rien n’est assez pertinent → on demande une précision, on n’invente pas

**À dire :** « À chaque question, on calcule le vecteur de la question et on récupère les passages les plus proches — uniquement dans les documents que l’agent a le droit de voir. Et si le meilleur résultat n’est pas assez pertinent, le système demande une précision plutôt que de répondre au hasard. »
**Transition vers M4 :** « Voyons ce que cela donne concrètement dans le code. »

---

### M4 — La couche intelligente dans le code (9:00 – 12:00)

#### Slide 10 — Code ① : la recherche (`RagService`) (9:00 – 10:00)
**À afficher (capture ou extrait du code, police lisible) :**
```java
List<Double> queryEmbedding = embedding.embed(situation);
double minScore = queryEmbedding.size() > 384 ? MIN_SCORE_SEMANTIC : MIN_SCORE_LEXICAL;
List<ScoredPassage> hits = vectorStore.search(
        queryEmbedding, department, category, clientType, allowedDepartments, TOP_K);

if (hits.isEmpty() || hits.get(0).score() < minScore) {
    // → demande de précision, on n'invente pas
}
```
Fichier : `service/RagService.java` — à ouvrir dans l’IDE, zoom 150 %, curseur sur ces lignes.

**À dire :** « Voici le cœur. La question est transformée en vecteur. Le seuil dépend du moteur : 0,70 avec Gemini — nous l’avons calibré par mesure : les passages pertinents scorent environ 0,82 à 0,86, le hors-sujet environ 0,54. La recherche est filtrée par département, catégorie, type de client, et par les droits de l’agent — ces droits viennent de son compte connecté, jamais de ce qu’il tape. »

#### Slide 11 — Code ② : la génération (`RagService` + `GeminiService`) (10:00 – 10:45)
**À afficher :**
```java
String system = """
    Tu es un assistant de recherche de procédures internes.
    Réponds UNIQUEMENT à partir des passages fournis. N'invente aucune étape.
    Structure la réponse : titre de la procédure, puis étapes numérotées,
    puis conditions ou exceptions mentionnées dans les passages.
    Cite la source de chaque étape.""";
String answer = llm.generate(system, "Situation de l'agent :\n" + situation
        + "\n\nPassages documentaires :\n" + context);
```
Fichiers : `service/RagService.java` (prompt) et `service/GeminiService.java` (appel LangChain4j/Gemini).

**À dire :** « On injecte les passages retrouvés dans le prompt, avec une consigne stricte : répondre uniquement à partir d’eux et citer la source de chaque étape. L’appel au modèle passe par LangChain4j. Le résultat est composé des étapes et des sources que l’agent peut ouvrir et vérifier. »

#### Slide 12 — Code ③ : l’indexation et les garde-fous (`DocumentIndexingService`) (10:45 – 12:00)
**À afficher :**
```java
// DocumentIndexingService : Tika → chunks (~800 car.) → embeddings → stockage
passages.add(new Passage(doc.getId() + "#" + i, doc.getId(), title, department,
        category, clientType, i, chunkText, embedding.embed(chunkText)));
vectorStore.index(passages);
```
- **Garde-fous intégrés au code :** droits de l’agent appliqués dès la recherche (département du compte connecté, jamais celui tapé par l’utilisateur) ; seuil de pertinence calibré (0,70) ; sources obligatoires sur chaque réponse ; moteur local de secours si la clé API est absente (l’application ne dépend jamais d’un seul fournisseur)

**À dire :** « Troisième extrait : l’indexation. Chaque document est découpé, chaque passage reçoit son embedding et ses métadonnées, puis tout est stocké. Et les garde-fous sont dans le code lui-même : les droits de l’agent filtrent la recherche dès le départ — un agent ne peut pas faire remonter un document d’un autre département —, le seuil empêche les réponses inventées, et un moteur local prend le relais si l’API est indisponible. »
**Transition vers M5 :** « Le code est en place. Mais comment sait-on que cela fonctionne vraiment ? »

---

### M5 — Évaluation, démonstration, limites et conclusion (12:00 – 15:00)

#### Slide 13 — Évaluation : comment nous avons vérifié (12:00 – 12:45)
**À afficher (tableau rempli par VOS tests réels — ne pas inventer les chiffres) :**

| Question test | Document attendu | Retrouvé en tête ? | Temps |
|---|---|---|---|
| Résiliation… | Guide de résiliation | ☐ Oui ☐ Non | … s |
| Congé parental… | Procédure congé parental | ☐ Oui ☐ Non | … s |
| Mot de passe oublié… | Mot de passe oublié | ☐ Oui ☐ Non | … s |
| Sauvegarde serveur… | Restauration de sauvegarde | ☐ Oui ☐ Non | … s |

**À dire :** « Avant de vous montrer l’application, voici comment nous l’avons vérifiée. Nous avons construit un jeu de questions couvrant chaque département — le fichier `evaluation/questions.csv` — et mesuré trois choses : le bon document arrive-t-il en tête des sources ? La réponse est-elle fidèle aux passages ? Et en combien de secondes ? Contre une recherche manuelle de plusieurs minutes, nous obtenons une réponse en quelques secondes. »
**Transition interne :** « Les chiffres, c’est bien — voici la preuve en direct. »

#### Slide 14 — Démonstration live (12:45 – 14:15)
**Avant de commencer :** backend et frontend déjà lancés, agent connecté (`agent.sc@company.local`), onglet en plein écran, vidéo de secours prête.

**Enchaînement exact (3 questions, ~30 s chacune) :**
1. **Question directe** — taper : « Un client souhaite résilier son abonnement avant la fin de son engagement » → montrer le titre, les étapes, puis cliquer **« Voir le document »** dans les sources.
   *À dire : « Je décris la situation avec les mots de l’agent ; l’assistant retrouve la procédure et me donne la source. »*
2. **Question reformulée** — taper sans accents, avec d’autres mots : « un client ve resilier son abonement avant la fin de son engageman » → même procédure retrouvée.
   *À dire : « Je reformule, avec des fautes : la recherche se fait par le sens, pas par les mots exacts. »*
3. **Question hors documents** — taper : « Quelle est la météo demain ? » → demande de précision, aucune procédure inventée.
   *À dire : « Hors de son périmètre, l’assistant refuse d’inventer et demande une précision. »*

**Plan B obligatoire :** si la démo échoue (réseau, latence), lancer immédiatement la vidéo/captures préparées — ne jamais debugging en public.

#### Slide 15 — Limites, conclusion et ouverture (14:15 – 15:00)
**À afficher :**
- **Les limites que nos tests ont montrées :** le LLM peut se tromper (d’où la vérification de la source) ; une procédure obsolète produit une mauvaise réponse ; confidentialité à protéger (droits d’accès dès la recherche, loi 09-08 au Maroc) ; si l’IA tombe, OneSource reste utilisable
- Le RAG ne remplace **ni OneSource, ni l’agent** : il facilite l’accès à l’information déjà disponible
- **Ouverture :** un agent IA qui prépare certaines actions dans le système (par ex. ouvrir un ticket), **toujours après validation de l’agent humain**

**À dire :** « Ces tests nous ont aussi montré les limites : le modèle peut se tromper — c’est pour cela que chaque réponse est sourcée et validée par l’agent —, un document obsolète donne une mauvaise réponse, et la confidentialité impose de filtrer dès la recherche. Malgré cela, le bilan est clair : le RAG ne remplace ni OneSource ni l’agent, il rend l’information disponible en quelques secondes. L’étape suivante serait de préparer des actions dans le système, comme ouvrir un ticket, toujours avec la validation d’un humain. Merci de votre attention. »

---

## Découpage du travail de création des slides

| Membre | Slides à créer | Travail préparatoire |
|---|---|---|
| M1 | 1, 2, 3 | Schéma « entonnoir » slide 3 |
| M2 | 4, 5, 6 | Schéma avant/après en 2 couleurs (slide clé) |
| M3 | 7, 8, 9 | Schéma document → chunks → vecteurs (slide 8) |
| M4 | 10, 11, 12 | Captures de code dans l’IDE (zoom 150 % : recherche, génération, indexation) |
| M5 | 13, 14, 15 | Remplir le tableau d’évaluation avec les vrais résultats + préparer la démo et la vidéo de secours |

**Règles de design :** une idée par slide, maximum 5 puces, gros titres, 1 schéma vaut mieux qu’un paragraphe. Couleurs sobres (bleu foncé + accent), police lisible de loin.

## Checklist de répétition (à faire 2 fois, chronomètre en main)

- [ ] Répétition complète ≤ 13 min 30
- [ ] Backend + frontend lancés, agent connecté, démo testée une fois de bout en bout
- [ ] Vidéo/captures de la démo prêtes (plan B)
- [ ] Slides 10–12 : captures de code lisibles depuis le fond de la salle
- [ ] Chaque transition entre membres prononcée sans blanc
- [ ] Une seule personne touche la souris pendant la démo (M5)
- [ ] Numéro de téléphone / Wi-Fi testés à l’avance ; prévoir un partage de connexion de secours

## Annexes (hors temps — pour les questions du jury)

### Annexe A — Code d’indexation (`service/DocumentIndexingService.java`)
Extraction du texte (Apache Tika) → découpage en chunks d’environ 800 caractères avec recouvrement → embedding de chaque chunk → stockage avec métadonnées (département, catégorie, type de client). Quand une procédure change, on ré-indexe ce document uniquement — pas de réentraînement.

### Annexe B — Questions probables du jury (réponses en 2–3 phrases)
- **« Le LLM peut-il inventer une étape ? »** Il est contraint par le prompt à répondre uniquement à partir des passages, et chaque étape est citée avec sa source vérifiable par l’agent. Le seuil de pertinence (0,70 mesuré) force une demande de précision plutôt qu’une invention.
- **« Et la confidentialité ? »** La recherche est filtrée dès la récupération par le département de l’agent connecté (jeton JWT) : un agent ne peut pas faire remonter un document d’un autre département. Les données personnelles restent dans le système existant ; en cas de panne IA, OneSource fonctionne toujours.
- **« Pourquoi pas entraîner votre propre modèle ? »** Coût, délais et maintenance disproportionnés : un modèle existant + RAG donne des réponses à jour dès qu’un document change.
- **« Comment évaluez-vous ? »** Jeu de questions couvrant chaque département (`evaluation/questions.csv`) : document attendu en tête des sources, fidélité de la réponse aux passages, temps de réponse.
- **« Pourquoi pas pgvector/ChromaDB ? »** Choix de simplicité sans Docker : les vecteurs sont stockés en base locale et la similarité est calculée en Java ; les adaptateurs ChromaDB/MongoDB existent en profil futur dès que le volume l’exigera.
- **« Limites connues ? »** PDF 100 % scannés non extractibles sans OCR ; moteur local de secours moins précis que Gemini (synonymes éloignés) ; qualité des documents source déterminante.
- **« Et si le document est obsolète ? »** Le RAG reflète le corpus : d’où l’importance du cycle de vie documentaire (brouillon → publié → archivé) côté OneSource ; seuls les documents publiés sont indexés.

### Annexe C — Captures de secours
Capturer : écran de connexion, page Recherche IA avec une question posée, carte de procédure avec sources, fenêtre « Voir le document », demande de précision sur une question hors sujets. Ranger le tout dans un dossier dédié, dans l’ordre de la démo.
