# Plan de présentation — Module « Domaines Applicatifs de l’Ingénierie Logicielle : Principes, Techniques et Outils »

**Projet :** Intelligence Artificielle et Solutions Métier en Entreprise — un assistant conversationnel (RAG / NLP) ajouté à l’outil documentaire **OneSource**.
**Durée totale : 15 min 00 — 5 membres — 3 min chacun**
**Slides principales : 15** (+ 3 annexes hors temps, pour les questions)

## Cadrage par rapport au module (à dire dès la slide 1)

Ce module étudie **comment l’ingénierie logicielle s’applique à des domaines métier concrets**. Notre présentation suit donc, pour chaque partie, la logique du module :

> **Domaine applicatif → Principes → Techniques → Outils → Application réelle → Limites et perspectives**

Notre projet se situe dans le thème *« IA et Solutions Métier en Entreprise »*, branche **assistants conversationnels / NLP par recherche documentaire (RAG)**. Les autres branches (prédiction, analyse de données) sont citées comme contexte et comme perspectives — ce qui montre au jury que nous avons choisi notre périmètre en connaissance de cause.

**Positionnement dans le thème (slide 2) :**

| Sous-domaine IA en entreprise | Exemple | Notre projet |
|---|---|---|
| Chatbots / assistants conversationnels | Assistant qui répond aux agents ou clients | ✅ **C’est notre cas** |
| NLP / recherche intelligente de documents | Retrouver le bon passage par le sens | ✅ **C’est notre cas (RAG)** |
| Systèmes de prédiction | Prévoir un comportement, une charge, un risque | Perspective future |
| Outils d’analyse de données | Tableaux de bord, tendances d’usage | Perspective future (analyse des conversations et des feedbacks) |

## Répartition par membre

| Membre | Temps | Slides | Partie (logique du module) |
|---|---|---|---|
| **M1** | 0:00 – 3:00 | 1 à 3 | **Le domaine et le problème métier** |
| **M2** | 3:00 – 6:00 | 4 à 6 | **Les principes et l’architecture d’intégration** |
| **M3** | 6:00 – 9:00 | 7 à 9 | **Les techniques fondamentales (NLP / RAG)** |
| **M4** | 9:00 – 12:00 | 10 à 12 | **Les outils et l’implémentation (le code)** |
| **M5** | 12:00 – 15:00 | 13 à 15 | **L’application réelle : validation, démonstration, limites et perspectives** |

**Fil conducteur :** chaque membre termine par la question à laquelle le suivant répond.
M1 pose le problème → M2 place la solution dans l’architecture → M3 explique le principe technique → M4 montre comment c’est implémenté → M5 prouve que ça marche.

**Règles communes**

- Une seule idée par slide, maximum 5 puces courtes. Le détail se dit à l’oral.
- Chaque slide porte discrètement son étiquette de la logique du module : **Principe / Technique / Outil / Application**.
- La personne qui parle avance la slide ; M5 seul manipule la démonstration.
- Avant la soutenance : backend + frontend lancés, agent connecté, navigateur plein écran, vidéo de secours prête.

---

## DÉTAIL DES SLIDES

### M1 — Le domaine applicatif et le problème métier (0:00 – 3:00)

#### Slide 1 — Titre (0:00 – 0:30) · [Cadre du module]
**À afficher :**
- Module : **Domaines Applicatifs de l’Ingénierie Logicielle — Principes, Techniques et Outils**
- Projet : **Intelligence Artificielle et Solutions Métier en Entreprise** — ajouter une couche IA (RAG) à OneSource
- Noms des 5 membres + date/formation

**À dire (30 s) :** « Bonjour. Dans le cadre du module Domaines Applicatifs de l’Ingénierie Logicielle, nous présentons un projet d’intelligence artificielle appliquée à un métier réel : un assistant qui aide les agents du service client à trouver la bonne procédure dans OneSource, l’outil documentaire de l’entreprise. »

#### Slide 2 — Le domaine : l’IA au service des métiers (0:30 – 1:45) · [Domaine applicatif]
**À afficher :**
- Quatre grandes familles de solutions IA en entreprise : **assistants conversationnels**, **NLP / recherche intelligente**, **prédiction**, **analyse de données** → notre projet couvre les deux premières
- Terrain d’application : le **service client**, premier point de contact avec le client
- L’agent répond vite et correctement, **pendant que le client attend**, en suivant des procédures précises réunies dans **OneSource** : centaines, voire milliers de documents qui évoluent

**Visuel :** tableau des 4 familles (ci-dessus) avec notre branche surlignée ; schéma Agent → Client / Agent → OneSource.

**À dire :** « Le thème de notre projet est l’intelligence artificielle et les solutions métier en entreprise. On y trouve plusieurs familles : les assistants conversationnels, la recherche intelligente de documents, la prédiction, et l’analyse de données. Notre projet se situe dans les deux premières : un assistant qui répond aux agents à partir des documents internes. Le terrain, c’est le service client : l’agent doit répondre vite et correctement pendant que le client attend, en suivant des procédures réunies dans OneSource — des centaines, voire des milliers de documents qui évoluent avec les offres et les règles. »

#### Slide 3 — La problématique (1:45 – 3:00) · [Enjeux métier]
**À afficher :**
- Un agent ne peut pas tout apprendre par cœur
- Chercher = d’abord savoir **où** chercher, puis parcourir le document → temps perdu à chaque appel
- Pour le **client** : attente, risque de réponse fausse ou incomplète, satisfaction en baisse
- Pour l’**agent** : stress, perte de temps, formation difficile (surtout les nouveaux)
- **Question centrale : comment trouver la bonne procédure en quelques secondes, sans reconstruire le système existant ?**

**Visuel :** entonnoir documentaire — des milliers de documents → 1 passage utile.

**À dire :** « Le problème n’est pas l’absence d’information, c’est l’accès à l’information. L’agent perd du temps à chercher avant même de pouvoir répondre : le client attend, l’agent se stresse, et les nouveaux agents peinent à se former. Notre question centrale est donc : comment permettre à un agent de trouver la bonne procédure en quelques secondes, sans reconstruire le système existant ? »
**Transition vers M2 :** « Notre réponse tient en un principe : augmenter l’outil existant, pas le remplacer. »

---

### M2 — Principes directeurs, architecture et outils (3:00 – 6:00)

#### Slide 4 — Les principes de notre solution (3:00 – 3:45) · [Principes]
**À afficher :**
- **Augmenter, ne pas remplacer** : OneSource et ses documents sont conservés
- **Répondre à partir des documents officiels**, avec la source — jamais de mémoire du modèle
- **Respecter les droits d’accès** existants dès la recherche
- **L’humain reste responsable** : l’agent vérifie la source avant de répondre au client

**À dire :** « Notre solution repose sur quatre principes. Un : augmenter OneSource, pas le reconstruire. Deux : répondre uniquement à partir des documents officiels, en citant la source. Trois : respecter les droits d’accès dès la recherche. Quatre : garder l’humain dans la boucle — l’agent vérifie et reste responsable de la réponse au client. »

#### Slide 5 — Architecture avant / après (3:45 – 5:00) · [Technique d’intégration]
**À afficher :** un seul schéma, en deux couleurs :
- **Avant (gris) :** Agent → OneSource → Documents
- **Après (gris + bleu) :** Agent → OneSource (interface) → API → **service RAG** → documents indexés + LLM

**À dire :** « Concrètement, avant : l’agent interroge OneSource, qui affiche des documents, et l’agent cherche à la main. Après : on ajoute une zone “Assistant” dans l’interface et un service séparé, accessible par API. Les documents et les droits existants sont réutilisés tels quels — c’est le principe d’intégration d’une solution IA dans un système métier : une couche ajoutée, pas une réécriture. »
**Transition :** « Que contient cette couche, en outils concrets ? »

#### Slide 6 — Stack technique et outils (5:00 – 6:00) · [Outils]
**À afficher (tableau) :**

| Élément | Technologie |
|---|---|
| Interface | React (JavaScript) |
| Backend | Java 21 + Spring Boot, en couches controller → service → repository |
| IA — génération | **Gemini via LangChain4j** (`gemini-3.5-flash-lite`) |
| IA — embeddings | **Gemini Embedding via LangChain4j** (`gemini-embedding-001`) |
| Lecture des documents | **Apache Tika** (PDF, Word, TXT → texte) |
| Recherche vectorielle | Vecteurs stockés en base locale + similarité cosinus (ChromaDB en option future) |
| Persistance locale | H2 en fichier (JDBC) — documents, vecteurs, historique |
| Sécurité | JWT signé HMAC — les droits viennent du compte connecté |
| Secours hors API | Moteur local (embeddings par hachage + extraction de passages) |

**À dire :** « Côté application, du classique : React et Spring Boot. Pour l’intelligence, nous utilisons Gemini via la librairie LangChain4j — un modèle pour générer, un modèle pour représenter le sens des textes. Apache Tika lit les documents. Et tout tourne en local, sans Docker, avec un moteur de secours si la clé API n’est pas disponible : en entreprise, une solution IA doit rester utilisable même quand un service externe tombe. »
**Transition vers M3 :** « Maintenant, le principe technique qui rend tout cela possible : pourquoi le RAG ? »

---

### M3 — Les techniques fondamentales du NLP / RAG (6:00 – 9:00)

#### Slide 7 — Pourquoi le RAG plutôt qu’un LLM seul ? (6:00 – 7:00) · [Principe / Technique]
**À afficher :**
- Un LLM seul **ne connaît pas** les procédures internes… et peut **inventer** une réponse plausible mais fausse (hallucination)
- **RAG** (*Retrieval-Augmented Generation*) : on récupère d’abord les passages pertinents, puis le LLM rédige **à partir d’eux**, avec la source
- On réutilise un modèle existant : **aucun entraînement**, et un document mis à jour se ré-indexe en quelques secondes

**À dire :** « Un modèle de langage classique ne connaît pas nos procédures internes, et pire, il peut inventer une réponse qui semble vraie : c’est le phénomène d’hallucination. Le RAG corrige cela en deux temps : d’abord récupérer les passages pertinents dans les documents officiels, ensuite faire rédiger la réponse à partir de ces passages, avec la source. Et comme on réutilise un modèle existant, il n’y a aucun entraînement coûteux à prévoir — quand une procédure change, on met à jour l’index. »

#### Slide 8 — Embeddings : donner un sens aux textes (7:00 – 7:45) · [Technique NLP]
**À afficher :**
- Un **embedding** représente le sens d’un texte par un vecteur (liste de nombres)
- Deux textes qui parlent de la même chose ont des vecteurs **proches** → on peut les comparer par la **similarité cosinus**
- Conséquence : « résilier avant la fin de l’engagement » retrouve le passage même sans les mêmes mots

**Visuel :** deux phrases différentes → deux vecteurs proches l’un de l’autre.

**À dire :** « La technique clé du NLP moderne, ce sont les embeddings : chaque texte — question comme passage de document — est transformé en vecteur qui représente son sens. On compare ensuite ces vecteurs par similarité cosinus. Résultat : une question reformulée, même avec d’autres mots ou des fautes, retrouve le passage pertinent. C’est la différence entre une recherche par mots-clés et une recherche par le sens. »

#### Slide 9 — La chaîne complète : découper, indexer, rechercher (7:45 – 9:00) · [Technique]
**À afficher (pipeline en 3 étapes) :**
- **Découper** : extraction du texte, nettoyage, **chunks** d’environ 800 caractères + **métadonnées** (département, catégorie, type de client) — un passage court se retrouve plus précisément qu’un document entier
- **Indexer** : embedding de chaque chunk, stocké avec ses métadonnées
- **Rechercher** : les 5 passages les plus proches de la question, **uniquement parmi les documents autorisés** ; si le meilleur score est trop faible → demande de précision

**Visuel :** Document → [chunk 1][chunk 2][chunk 3] → vecteurs → recherche.

**À dire :** « La chaîne complète tient en trois étapes. Découper : on extrait le texte avec Apache Tika, on le découpe en passages courts avec leurs métadonnées — département, catégorie, type de client. Indexer : chaque passage reçoit son embedding. Rechercher : à chaque question, on récupère les passages les plus proches, uniquement dans les documents que l’agent a le droit de voir — et si rien n’est assez pertinent, on demande une précision plutôt que d’inventer. »
**Transition vers M4 :** « Voyons ce que donnent ces techniques dans notre code. »

---

### M4 — Les outils en action : le code de la couche intelligente (9:00 – 12:00)

#### Slide 10 — Code ① : la recherche (`RagService`) (9:00 – 10:00) · [Outil]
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

**À dire :** « Voici le cœur de notre couche intelligente. La question est transformée en vecteur par le modèle d’embedding. Notez le seuil : 0,70 avec Gemini — nous l’avons calibré par mesure : les passages pertinents scorent environ 0,82 à 0,86, le hors-sujet environ 0,54. La recherche est ensuite filtrée — département, catégorie, type de client, et surtout les droits de l’agent, qui viennent de son compte connecté, jamais de ce qu’il tape. »

#### Slide 11 — Code ② : la génération (`RagService` + `GeminiService`) (10:00 – 10:45) · [Outil]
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

**À dire :** « On injecte les passages retrouvés dans le prompt, avec une consigne stricte : répondre uniquement à partir d’eux et citer la source de chaque étape. L’appel au modèle passe par LangChain4j, ce qui nous permet de changer de modèle sans toucher au reste de l’application. Le résultat — étapes et sources — est ce que l’agent peut ouvrir et vérifier. »

#### Slide 12 — Code ③ : l’indexation et les choix techniques (10:45 – 12:00) · [Outils / Arbitrages]
**À afficher :**
```java
// DocumentIndexingService : Tika → chunks (~800 car.) → embeddings → stockage
passages.add(new Passage(doc.getId() + "#" + i, doc.getId(), title, department,
        category, clientType, i, chunkText, embedding.embed(chunkText)));
vectorStore.index(passages);
```
- **Garde-fous dans le code :** seuil de pertinence, sources obligatoires, droits appliqués dès la recherche, moteur local de secours si l’API est indisponible
- **Arbitrages assumés :** RAG plutôt que réentraînement (coût, mise à jour immédiate) ; stockage vectoriel local plutôt que serveur dédié (simplicité, sans Docker) — ChromaDB/MongoDB prévus en profil futur quand le corpus grandira

**À dire :** « Troisième extrait : l’indexation, là où la théorie de M3 devient du code. Chaque document est découpé, chaque passage reçoit son embedding et ses métadonnées. Nous avons aussi fait des choix d’outils assumés : le RAG plutôt qu’un réentraînement, pour le coût et la mise à jour immédiate ; un stockage vectoriel local plutôt qu’un serveur dédié, parce que notre corpus est encore modeste — les adaptateurs pour ChromaDB et MongoDB existent déjà dans le code pour la suite. »
**Transition vers M5 :** « Le code est en place. Mais comment sait-on que cela fonctionne vraiment ? »

---

### M5 — Application réelle : validation, démonstration, limites (12:00 – 15:00)

#### Slide 13 — Évaluation : comment nous avons vérifié (12:00 – 12:45) · [Application / Mesure]
**À afficher (tableau rempli par VOS tests réels — ne pas inventer les chiffres) :**

| Question test | Document attendu | Retrouvé en tête ? | Temps |
|---|---|---|---|
| Résiliation… | Guide de résiliation | ☐ Oui ☐ Non | … s |
| Congé parental… | Procédure congé parental | ☐ Oui ☐ Non | … s |
| Mot de passe oublié… | Mot de passe oublié | ☐ Oui ☐ Non | … s |
| Sauvegarde serveur… | Restauration de sauvegarde | ☐ Oui ☐ Non | … s |

**À dire :** « Avant de vous montrer l’application, voici comment nous l’avons vérifiée. Nous avons construit un jeu de questions couvrant chaque département — le fichier `evaluation/questions.csv` — et mesuré trois critères : le bon document arrive-t-il en tête des sources ? La réponse est-elle fidèle aux passages ? Et en combien de secondes ? C’est ce qui distingue une démo d’un système validé. »
**Transition interne :** « Les chiffres, c’est bien — voici la preuve en direct. »

#### Slide 14 — Démonstration live (12:45 – 14:15) · [Application]
**Avant de commencer :** backend et frontend déjà lancés, agent connecté (`agent.sc@company.local`), onglet en plein écran, vidéo de secours prête.

**Enchaînement exact (3 questions, ~30 s chacune) :**
1. **Question directe** — taper : « Un client souhaite résilier son abonnement avant la fin de son engagement » → montrer le titre, les étapes, puis cliquer **« Voir le document »** dans les sources.
   *À dire : « Je décris la situation avec les mots de l’agent ; l’assistant retrouve la procédure et me donne la source. »*
2. **Question reformulée** — taper sans accents, avec d’autres mots : « un client ve resilier son abonement avant la fin de son engageman » → même procédure retrouvée.
   *À dire : « Je reformule, avec des fautes : la recherche se fait par le sens, pas par les mots exacts. »*
3. **Question hors documents** — taper : « Quelle est la météo demain ? » → demande de précision, aucune procédure inventée.
   *À dire : « Hors de son périmètre, l’assistant refuse d’inventer et demande une précision. »*

**Plan B obligatoire :** si la démo échoue (réseau, latence), lancer immédiatement la vidéo/captures préparées — ne jamais debugging en public.

#### Slide 15 — Limites, conclusion et perspectives (14:15 – 15:00) · [Synthèse du module]
**À afficher :**
- **Les limites que nos tests ont montrées :** le LLM peut se tromper (l’agent vérifie la source) ; une procédure obsolète fausse la réponse ; confidentialité à protéger (droits dès la recherche, loi 09-08 au Maroc) ; si l’IA tombe, OneSource reste utilisable
- **Ce que nous avons appliqué du module :** un principe (augmenter l’existant, sourcer, garder l’humain responsable), des techniques (NLP, embeddings, RAG), des outils (Gemini/LangChain4j, Spring Boot, React, Apache Tika) — sur un domaine métier réel
- **Perspectives :** préparer des actions dans le système (ouvrir un ticket, après validation humaine), analyse des conversations et des feedbacks pour améliorer le corpus, recherche hybride et OCR pour les PDF scannés

**À dire :** « Nos tests ont aussi montré les limites : le modèle peut se tromper — d’où la vérification des sources —, un document obsolète fausse la réponse, et la confidentialité impose de filtrer dès la recherche, conformément à la loi 09-08. En résumé, nous avons appliqué la démarche du module : un principe — augmenter l’existant en gardant l’humain responsable —, des techniques — le NLP et le RAG —, et des outils concrets, sur un domaine métier réel. La suite logique serait de préparer des actions dans le système, comme ouvrir un ticket, toujours après validation humaine. Merci de votre attention. »

---

## Découpage du travail de création des slides

| Membre | Slides à créer | Travail préparatoire |
|---|---|---|
| M1 | 1, 2, 3 | Tableau des 4 familles IA métier (slide 2), schéma « entonnoir » (slide 3) |
| M2 | 4, 5, 6 | Schéma avant/après en 2 couleurs (slide clé), tableau de stack |
| M3 | 7, 8, 9 | Schéma document → chunks → vecteurs (slide 9), visuel similarité (slide 8) |
| M4 | 10, 11, 12 | Captures de code dans l’IDE (zoom 150 % : recherche, génération, indexation) |
| M5 | 13, 14, 15 | Remplir le tableau d’évaluation avec les vrais résultats, préparer la démo et la vidéo de secours |

**Règles de design :** une idée par slide, maximum 5 puces, gros titres, étiquette discrète de la logique du module sur chaque slide (Principe / Technique / Outil / Application), couleurs sobres (bleu foncé + accent), police lisible de loin.

## Checklist de répétition (à faire 2 fois, chronomètre en main)

- [ ] Répétition complète ≤ 13 min 30
- [ ] Backend + frontend lancés, agent connecté, démo testée une fois de bout en bout
- [ ] Vidéo/captures de la démo prêtes (plan B)
- [ ] Slides 10–12 : captures de code lisibles depuis le fond de la salle
- [ ] Chaque transition entre membres prononcée sans blanc
- [ ] Une seule personne touche la souris pendant la démo (M5)
- [ ] Numéro de téléphone / Wi-Fi testés à l’avance ; prévoir un partage de connexion de secours

## Annexes (hors temps — pour les questions du jury)

### Annexe A — Comparatif des approches (LLM seul / RAG / fine-tuning)

| Critère | LLM seul | **RAG (notre choix)** | Fine-tuning |
|---|---|---|---|
| Connaît les procédures internes | Non | **Oui, via les documents** | Oui, appris |
| Risque d’invention | Élevé | **Faible (réponse sourcée)** | Moyen |
| Mise à jour d’une procédure | Impossible | **Ré-indexation immédiate** | Réentraînement |
| Coût / délai | Faible | **Faible à moyen** | Élevé |
| Traçabilité | Aucune | **Source citée par étape** | Faible |

### Annexe B — Questions probables du jury (réponses en 2–3 phrases)
- **« Le LLM peut-il inventer une étape ? »** Il est contraint par le prompt à répondre uniquement à partir des passages, et chaque étape est citée avec sa source vérifiable par l’agent. Le seuil de pertinence (0,70 mesuré) force une demande de précision plutôt qu’une invention.
- **« Et la confidentialité ? »** La recherche est filtrée dès la récupération par le département de l’agent connecté (jeton JWT) : un agent ne peut pas faire remonter un document d’un autre département. Les données personnelles restent dans le système existant ; en cas de panne IA, OneSource fonctionne toujours.
- **« Pourquoi pas entraîner votre propre modèle ? »** Coût, délais et maintenance disproportionnés pour notre périmètre : un modèle existant + RAG donne des réponses à jour dès qu’un document change (voir Annexe A).
- **« Comment évaluez-vous ? »** Jeu de questions couvrant chaque département (`evaluation/questions.csv`) : document attendu en tête des sources, fidélité de la réponse aux passages, temps de réponse.
- **« Pourquoi pas pgvector/ChromaDB ? »** Choix de simplicité sans Docker : les vecteurs sont stockés en base locale et la similarité est calculée en Java ; les adaptateurs ChromaDB/MongoDB existent en profil futur dès que le volume l’exigera.
- **« Votre projet couvre-t-il la prédiction et l’analyse de données du thème ? »** Notre périmètre est volontairement l’assistant conversationnel/NLP ; la prédiction et l’analyse sont des perspectives naturelles à partir des conversations et feedbacks collectés (détection des questions fréquentes sans réponse, volumétrie par département).
- **« Limites connues ? »** PDF 100 % scannés non extractibles sans OCR ; moteur local de secours moins précis que Gemini (synonymes éloignés) ; qualité et fraîcheur des documents source déterminantes.

### Annexe C — Captures de secours
Capturer : écran de connexion, page Recherche IA avec une question posée, carte de procédure avec sources, fenêtre « Voir le document », demande de précision sur une question hors sujets. Ranger le tout dans un dossier dédié, dans l’ordre de la démo.
