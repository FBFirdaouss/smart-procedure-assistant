# Plan de présentation — OneSource : de l’application classique à l’assistant IA (RAG)

**Module :** Domaines Applicatifs de l’Ingénierie Logicielle — Principes, Techniques et Outils
**Thème du projet :** Intelligence Artificielle et Solutions Métier en Entreprise
**Durée totale : 20 min 00 — 5 membres — 4 min chacun**
**Slides principales : 15** (1 titre + les 14 points du plan) + annexes hors temps pour les questions.

## Répartition des 14 points entre les 5 membres

| Membre | Temps | Points du plan | Slides | Rôle |
|---|---|---|---|---|
| **M1** | 0:00 – 4:00 | Titre + **1.** Contexte et problématique · **2.** Objectifs et besoins fonctionnels | 1 à 4 | L’entreprise, le problème métier et les objectifs |
| **M2** | 4:00 – 8:00 | **3.** Présentation de l’application et démonstration (classique) · **4.** Architecture technique et technologies | 5 à 6 | Montrer l’existant |
| **M3** | 8:00 – 12:00 | **5.** Limites de l’approche classique · **6.** Pourquoi rendre l’application intelligente ? · **7.** Approches possibles et justification du RAG | 7 à 9 | Justifier le choix de l’IA |
| **M4** | 12:00 – 16:00 | **8.** Principe et fonctionnement du RAG · **9.** Architecture globale enrichie · **10.** Intégration du RAG dans l’application existante | 10 à 12 | Expliquer la technique et le code |
| **M5** | 16:00 – 20:00 | **11.** Démonstration d’un scénario RAG · **12.** Limites et perspectives d’amélioration · **13.** Bilan et valeur ajoutée · **14.** Perspectives d’évolution | 13 à 15 | Prouver, évaluer, conclure |

**Fil conducteur :** M1 pose le problème → M2 montre l’application actuelle → M3 justifie l’IA et le choix du RAG → M4 explique le fonctionnement et l’intégration dans le code → M5 démontre, évalue les limites et conclut. Chaque membre termine par la question à laquelle le suivant répond.

**Règles communes**

- Une seule idée par slide, maximum 5 puces courtes à l’écran ; le détail se dit à l’oral.
- Chaque slide porte discrètement son étiquette : **Principe / Technique / Outil / Application**.
- Objectif de répétition : **18 min 30** (laisser une marge, la démo réelle prend plus de temps).
- Avant la soutenance : backend + frontend lancés, agent connecté, vidéo de secours prête. M5 seul manipule pendant la démonstration.

---

## PARTIE 1 — Présentation de l’application (M1 + M2)

### M1 — Contexte, problématique, objectifs (0:00 – 4:00)

#### Slide 1 — Titre (0:00 – 0:30) · [Cadre du module]
**À afficher :**
- Module : **Domaines Applicatifs de l’Ingénierie Logicielle — Principes, Techniques et Outils**
- Projet : **Intelligence Artificielle et Solutions Métier en Entreprise** — ajouter une couche IA (RAG) à OneSource
- Noms des 5 membres + date/formation

**À dire :** « Bonjour. Dans le cadre de ce module, nous présentons un projet d’ingénierie logicielle appliquée à un domaine métier : le service client. Nous avons pris une application existante de recherche documentaire, OneSource, et nous l’avons fait évoluer en y ajoutant une couche d’intelligence artificielle. »

#### Slide 2 — L’entreprise et son système d’information : une solution métier (0:30 – 1:45) · [Domaine applicatif]
**À afficher :**
- **L’entreprise :** une organisation de services à forte relation client — l’assistance aux clients est un moment de vérité de la marque
- **La Direction Relation Client :** le service client est le premier point de contact (téléphone, chat, agences) ; ses agents répondent sous contrainte de temps **et de qualité**
- **Le système d’information existant :** **OneSource**, la base documentaire interne (procédures, offres, FAQ, consignes) reliée aux outils métier de l’agent — des centaines, voire des milliers de documents qui évoluent avec les offres et les règles
- **Les parties prenantes :** les agents (utilisateurs quotidiens), les superviseurs (qualité et délais), l’équipe documentation (à jour des procédures), la DSI et la sécurité (droits d’accès)
- **Le positionnement du projet :** une **solution métier adossée au SI existant** — pas un outil parallèle : on ajoute un assistant dans l’environnement de travail de l’agent, avec ses documents et ses droits

**Visuel :** organigramme simplifié — Entreprise → Direction Relation Client → Service client → OneSource (base documentaire), avec l’agent au centre.

**À dire :** « Avant la technique, situons le projet dans son entreprise. Il s’agit d’une organisation de services dont la relation client est centrale : le service client est le premier point de contact, et ses agents répondent sous double contrainte de temps et de qualité. Ils travaillent dans un système d’information existant, OneSource, qui centralise les procédures, les offres et les consignes — des centaines, voire des milliers de documents qui évoluent en permanence. Notre projet n’est donc pas un gadget technologique : c’est une solution métier, conçue pour s’intégrer à cet environnement, avec ses utilisateurs — les agents —, ses règles de gestion documentaire et ses contraintes de sécurité. »

> **Note équipe :** remplacez les formulations génériques par les éléments réels de votre entreprise d’accueil (secteur, nom si autorisé, nombre d’agents, volumes d’appels/documents, canaux) — le professeur attend du concret sur l’organisation, pas un exemple fictif.

#### Slide 3 — Point 1 : Contexte général et problématique métier (1:45 – 3:00)
**À afficher :**
- Le service client est le premier point de contact avec le client ; l’agent répond **vite et correctement, pendant que le client attend**
- Pour cela, il suit des procédures précises (réclamations, facturation, modification de contrat, incidents…) réunies dans **OneSource** : des centaines, voire des milliers de documents, qui évoluent avec les offres et les règles
- Un agent ne peut pas tout apprendre par cœur : chercher = d’abord savoir **où** chercher, puis parcourir le document
- Conséquences : client en attente (risque de réponse fausse ou incomplète) ; agent stressé, formation difficile

**Visuel :** Agent → Client (appel) et Agent → OneSource (mine de documents).

**À dire :** « Le service client est souvent le premier contact avec le client. L’agent doit répondre juste et vite, pendant que le client attend, en suivant des procédures précises réunies dans OneSource : des centaines, voire des milliers de documents qui évoluent avec les offres et les règles. Le problème n’est pas l’absence d’information, c’est l’accès à l’information : l’agent perd du temps à savoir où chercher, ce qui pénalise le client — attente, risque de réponse fausse — et l’agent — stress, perte de temps, formation difficile pour les nouveaux. »

#### Slide 4 — Point 2 : Objectifs et besoins fonctionnels (3:00 – 4:00)
**À afficher :**
- **Objectif général :** permettre à un agent de trouver la bonne procédure en quelques secondes, **sans reconstruire le système existant**
- Besoins fonctionnels : retrouver une procédure par une description en langage naturel ; **citer le document source** ; respecter les **droits d’accès** par département ; demander une précision plutôt qu’inventer ; conserver la recherche documentaire classique en secours
- Contraintes : réponse en quelques secondes, intégration sans perturber OneSource, données internes protégées

**À dire :** « Notre objectif général est de permettre à un agent de trouver la bonne procédure en quelques secondes, sans reconstruire le système existant. Les besoins fonctionnels en découlent : interroger en langage naturel, obtenir la procédure avec sa source, respecter les droits d’accès par département, et ne jamais inventer une réponse quand l’information n’est pas disponible. »
**Transition vers M2 :** « Pour comprendre l’apport de l’IA, commençons par voir l’application telle qu’elle était. »

### M2 — L’application classique et son architecture (4:00 – 8:00)

#### Slide 5 — Point 3 : Présentation de l’application et démonstration classique (4:00 – 6:00) · [Application]
**À afficher :** captures d’écran annotées : page de connexion, page Documents (liste + recherche par mots-clés), ouverture d’un document.

**Mini-démo classique (60 s, à l’écran) :**
1. Se connecter (agent Service Client).
2. Aller dans **Documents**, taper « résiliation » dans le champ de recherche.
3. Ouvrir le guide et montrer qu’il faut **lire et repérer soi-même** le passage utile.

**À dire :** « Voici l’application classique. L’agent se connecte, il dispose d’un catalogue de documents, avec une recherche par mots-clés et des filtres par département. Pour trouver la procédure de résiliation, il doit taper le bon mot, ouvrir le document, et identifier lui-même le passage qui correspond à la situation du client. L’application fonctionne — mais tout le travail d’interprétation reste sur l’agent. »

#### Slide 6 — Point 4 : Architecture technique et technologies utilisées (6:00 – 8:00) · [Outils]
**À afficher :** schéma 3 tiers (React → API Spring Boot → base de données) + tableau de stack :

| Élément | Technologie |
|---|---|
| Interface | React (JavaScript) |
| Backend | Java 21 + Spring Boot, en couches controller → service → repository |
| Base de données locale | H2 en fichier (JDBC) — documents, métadonnées, comptes, historique |
| Documentation API / erreurs | DTOs validés, gestion d’erreurs centralisée |
| Sécurité | JWT signé HMAC — droits par département issus du compte connecté |
| Extraction de documents | Apache Tika (PDF, Word, TXT → texte) |

**À dire :** « L’architecture est classique et saine : une interface React, un backend Spring Boot organisé en couches — contrôleurs, services, repositories — et une base de données locale. Apache Tika prépare déjà l’extraction du texte des documents, ce qui servira pour l’indexation. En résumé : l’application classique sait stocker, filtrer et afficher des documents ; elle ne sait pas comprendre une situation. »
**Transition vers M3 :** « Et c’est précisément là que ses limites apparaissent. »

---

## PARTIE 2 — Intégration d’une couche intelligente (M3 + M4 + début M5)

### M3 — Pourquoi l’IA, et pourquoi le RAG ? (8:00 – 12:00)

#### Slide 7 — Point 5 : Limites de l’approche classique (8:00 – 8:45) · [Enjeux]
**À afficher :**
- La recherche par mots-clés échoue dès que l’agent ne tape pas les bons termes
- L’agent doit ouvrir **plusieurs** documents et interpréter chaque fois
- Aucune aide pour relier la situation du client au bon passage
- Temps de recherche incompatible avec un client qui attend au téléphone

**À dire :** « Ces limites sont structurelles : la recherche classique exige de connaître les mots du document. Si l’agent décrit la situation avec ses propres mots, il ne trouve rien, ou il doit ouvrir document après document. Pendant ce temps, le client attend. »

#### Slide 8 — Point 6 : Pourquoi rendre l’application intelligente ? (8:45 – 10:00) · [Principe]
**À afficher :**
- Le besoin métier : passer de **« chercher un document »** à **« décrire une situation et recevoir la procédure »**
- Un LLM (grand modèle de langage) comprend le langage naturel et reformule, même avec des synonymes ou des fautes
- Mais un LLM seul **ne connaît pas** les procédures internes… et peut **inventer** une réponse plausible mais fausse
- Il faut donc un mécanisme qui **ancre** ses réponses dans les documents officiels

**À dire :** « Pourquoi rendre l’application intelligente ? Parce que le vrai besoin de l’agent n’est pas de chercher un document, c’est de décrire une situation et de recevoir la procédure. Un modèle de langage comprend ce langage naturel, même reformulé. Mais attention : seul, il ne connaît pas nos procédures internes et il peut inventer. Il nous faut donc un moyen de l’ancrer dans nos documents — c’est exactement le rôle du RAG. »

#### Slide 9 — Point 7 : Approches possibles et justification du choix du RAG (10:00 – 12:00) · [Techniques comparées]
**À afficher (tableau comparatif) :**

| Approche | Connaît vos procédures ? | Risque d’invention | Mise à jour | Coût |
|---|---|---|---|---|
| LLM seul | Non | Élevé | Impossible | Faible |
| Moteur de recherche classique | Oui (par mots) | Nul, mais rigide | Immédiate | Faible |
| Fine-tuning (réentraîner le modèle) | Oui, appris | Moyen | Réentraînement lourd | Élevé |
| **RAG (notre choix)** | **Oui, via les documents** | **Faible (réponse sourcée)** | **Ré-indexation immédiate** | **Faible à moyen** |

**À dire :** « Nous avons comparé quatre approches. Le LLM seul est rapide mais ne connaît pas l’entreprise et peut inventer. La recherche classique est fiable mais rigide : elle exige les bons mots-clés. Le fine-tuning apprend les procédures au modèle, mais c’est coûteux, lent à mettre à jour, et toujours fragile. Le RAG combine les avantages : le modèle lit les passages des documents officiels au moment de la question, la réponse est sourcée et vérifiable, et mettre à jour une procédure prend quelques secondes. C’est pour ces quatre raisons — connaissance interne, fiabilité, coût, fraîcheur — que nous avons choisi le RAG. »
**Transition vers M4 :** « Voyons maintenant, concrètement, comment fonctionne ce RAG. »

### M4 — Le RAG : principe, architecture enrichie, intégration au code (12:00 – 16:00)

#### Slide 10 — Point 8 : Principe et fonctionnement du RAG (12:00 – 13:30) · [Technique]
**À afficher (pipeline en 4 étapes) :**
1. **Découper** les documents en passages courts (~800 caractères) + métadonnées (département, catégorie, type de client)
2. **Indexer** : chaque passage → **embedding** (le sens du texte en vecteur)
3. **Rechercher** : la question → embedding → passages les plus proches par **similarité cosinus**, parmi ceux autorisés pour l’agent ; score trop faible → demande de précision
4. **Générer** : le LLM rédige la réponse **à partir des passages**, avec les sources

**Visuel :** Document → [chunks] → vecteurs → recherche → réponse sourcée.

**À dire :** « Le RAG fonctionne en deux temps. D’abord, hors ligne : chaque document est découpé en passages courts — un passage se retrouve mieux qu’un document entier — et chaque passage est transformé en embedding, une liste de nombres qui représente son sens. Ensuite, à chaque question : on transforme la question en vecteur, on retrouve les passages les plus proches, uniquement dans les documents autorisés, et le modèle rédige la réponse à partir de ces passages, avec les sources. Si le meilleur passage n’est pas assez pertinent, on demande une précision plutôt que d’inventer. »

#### Slide 11 — Point 9 : Architecture globale de la solution enrichie (13:30 – 14:15) · [Architecture]
**À afficher :** schéma avant/après en 2 couleurs :
- Avant (gris) : Agent → OneSource → Documents
- Après (gris + bleu) : Agent → interface → **API** → **service RAG** → base vectorielle locale + LLM Gemini, avec retour de la procédure et des sources

**À dire :** « Voici l’architecture globale enrichie. L’application classique reste en place — interface, documents, droits d’accès. En bleu, l’ajout : un service RAG accessible par l’API, qui interroge l’index vectoriel et le modèle de langage, puis renvoie la procédure et ses sources à l’interface. Un seul point d’entrée nouveau, et tout le reste est réutilisé. »

#### Slide 12 — Point 10 : Intégration du RAG dans l’application existante (14:15 – 16:00) · [Outils / Code]
**À afficher (extraits de code dans l’IDE, zoom 150 %) :**
```java
// service/RagService.java — recherche + génération ancrée
List<Double> queryEmbedding = embedding.embed(situation);
double minScore = queryEmbedding.size() > 384 ? MIN_SCORE_SEMANTIC : MIN_SCORE_LEXICAL;
List<ScoredPassage> hits = vectorStore.search(
        queryEmbedding, department, category, clientType, allowedDepartments, TOP_K);
if (hits.isEmpty() || hits.get(0).score() < minScore) {
    // → demande de précision, on n'invente pas
}
```
```java
// service/RagService.java — prompt de génération
String system = """
    Tu es un assistant de recherche de procédures internes.
    Réponds UNIQUEMENT à partir des passages fournis. N'invente aucune étape.
    Cite la source de chaque étape.""";
```
- Sélection du moteur dans `config/AiConfig` : **Spring AI + Gemini** si clé API présente, sinon moteur local de secours — **aucune réécriture** des contrôleurs, services ni de l’interface React existants.

**À dire :** « L’intégration s’est faite sans réécrire l’application : un nouveau service RAG, une configuration qui choisit le moteur IA — Spring AI avec Gemini quand la clé est disponible, un moteur local sinon — et les mêmes endpoints. Deux points de robustesse dans le code : le seuil de pertinence, calibré par mesure — 0,70 avec Gemini, les passages pertinents scorent environ 0,82 à 0,86 contre 0,54 hors-sujet — et un prompt strict qui impose de répondre uniquement à partir des passages, avec les sources. »
**Transition vers M5 :** « Voyons ce que cela donne en situation réelle. »

### M5 — Démonstration, limites, bilan et perspectives (16:00 – 20:00)

#### Slide 13 — Point 11 : Démonstration d’un scénario avec le RAG (16:00 – 17:45) · [Application]
**Avant de commencer :** backend et frontend déjà lancés, agent connecté (`agent.sc@company.local`), onglet plein écran, vidéo de secours prête.

**Scénario exact (3 questions) :**
1. **Question directe** (35 s) — « Un client souhaite résilier son abonnement avant la fin de son engagement » → titre, étapes, puis clic sur **« Voir le document »**.
   *À dire : « Je décris la situation ; l’assistant retrouve la procédure et me donne la source. »*
2. **Question reformulée** (35 s) — « un client ve resilier son abonement avant la fin de son engageman » → même procédure retrouvée.
   *À dire : « Je reformule, avec des fautes : la recherche se fait par le sens, pas par les mots exacts — c’est la différence avec la recherche classique de la slide 5. »*
3. **Question hors documents** (35 s) — « Quelle est la météo demain ? » → demande de précision.
   *À dire : « Hors de son périmètre, l’assistant refuse d’inventer. »*

**Plan B obligatoire :** si la démo échoue (réseau, latence), lancer immédiatement la vidéo/captures — ne jamais debugging en public.

#### Slide 14 — Point 12 : Limites de la solution et perspectives d’amélioration (17:45 – 18:30) · [Esprit critique]
**À afficher :**
- Le LLM peut encore se tromper → **l’agent vérifie toujours la source** et reste responsable
- Une procédure **obsolète ou contradictoire** produit une mauvaise réponse → gouvernance documentaire indispensable
- **Confidentialité** : droits appliqués dès la recherche, données personnelles protégées (loi 09-08 au Maroc)
- **Disponibilité et coût** : quotas et latence de l’API externe — compensés par le moteur local de secours ; si l’IA tombe, OneSource reste utilisable
- PDF 100 % scannés non extractibles sans OCR

**À dire :** « Notre solution a des limites, et nos tests les ont montrées : le modèle peut se tromper, d’où la vérification des sources ; un document obsolète fausse la réponse, d’où l’importance de la gouvernance documentaire ; et la confidentialité impose de filtrer dès la recherche. La limite technique la plus claire est l’absence d’OCR pour les PDF scannés. »

#### Slide 15 — Point 13 + 14 : Bilan, valeur ajoutée et perspectives d’évolution (18:30 – 20:00) · [Synthèse]
**À afficher :**
- **Bilan :** temps de recherche divisé par rapport à la recherche manuelle (de plusieurs minutes à quelques secondes) ; réponses fondées sur les documents officiels, traçables ; intégration sans reconstruire OneSource ; formation des agents facilitée
- **Perspectives :** préparer des actions dans le système (ouvrir un ticket, après validation humaine) ; analyser conversations et feedbacks pour améliorer le corpus ; recherche hybride et OCR ; base vectorielle dédiée (ChromaDB) quand le corpus grandira
- **Ouverture finale :** le RAG ne remplace ni l’outil ni l’agent — il rend l’information déjà disponible accessible en quelques secondes.

**À dire :** « Pour conclure : par rapport à l’approche classique, l’agent gagne un temps considérable — de plusieurs minutes de recherche à quelques secondes — avec des réponses sourcées et vérifiables, sans avoir reconstruit OneSource. Les perspectives sont claires : faire préparer des actions par l’IA après validation humaine, analyser les conversations pour améliorer les documents, et industrialiser la recherche. Le RAG ne remplace ni l’outil ni l’agent : il facilite l’accès à l’information déjà disponible. Merci de votre attention. »

---

## Découpage du travail de création des slides

| Membre | Slides à créer | Travail préparatoire |
|---|---|---|
| M1 | 1, 2, 3, 4 | Schéma Agent → Client / OneSource (slide 3) |
| M2 | 5, 6 | Captures de l’application classique (connexion, Documents), schéma d’architecture 3 tiers + tableau de stack |
| M3 | 7, 8, 9 | Tableau comparatif LLM seul / recherche classique / fine-tuning / RAG (slide 9) |
| M4 | 10, 11, 12 | Schéma pipeline RAG (slide 10), schéma avant/après (slide 11), captures de code IDE (slide 12) |
| M5 | 13, 14, 15 | Préparer la démo + vidéo de secours, liste des limites issues des tests réels |

**Règles de design :** une idée par slide, maximum 5 puces, gros titres, étiquette discrète de la logique du module (Principe / Technique / Outil / Application), couleurs sobres (gris = existant, bleu = ajout IA), police lisible de loin.

## Checklist de répétition (à faire 2 fois, chronomètre en main)

- [ ] Répétition complète ≤ 18 min 30
- [ ] Backend + frontend lancés, agent connecté, démo classique (slide 5) et démo RAG (slide 13) testées de bout en bout
- [ ] Vidéo/captures de secours prêtes
- [ ] Slide 12 : captures de code lisibles depuis le fond de la salle
- [ ] Chaque transition entre membres prononcée sans blanc
- [ ] Une seule personne touche la souris pendant les démos (M2 pour la classique, M5 pour le RAG)
- [ ] Wi-Fi testé à l’avance ; prévoir un partage de connexion de secours

## Annexes (hors temps — pour les questions du jury)

### Annexe A — Code d’indexation (`service/DocumentIndexingService.java`)
Extraction du texte (Apache Tika) → découpage en chunks d’environ 800 caractères avec recouvrement → embedding de chaque chunk → stockage avec métadonnées (département, catégorie, type de client). Quand une procédure change, on ré-indexe ce document uniquement — pas de réentraînement.

### Annexe B — Questions probables du jury (réponses en 2–3 phrases)
- **« Pourquoi pas entraîner votre propre modèle ? »** Coût, délais et maintenance disproportionnés pour notre périmètre : un modèle existant + RAG donne des réponses à jour dès qu’un document change (voir le comparatif, slide 9).
- **« Le LLM peut-il inventer une étape ? »** Il est contraint par le prompt à répondre uniquement à partir des passages, chaque étape est sourcée et vérifiable par l’agent, et le seuil de pertinence (0,70 mesuré) force une demande de précision plutôt qu’une invention.
- **« Et la confidentialité ? »** La recherche est filtrée dès la récupération par le département de l’agent connecté (jeton JWT) : un agent ne peut pas faire remonter un document d’un autre département. Les données personnelles restent dans le système existant ; en cas de panne IA, OneSource fonctionne toujours.
- **« Comment évaluez-vous ? »** Jeu de questions couvrant chaque département (`evaluation/questions.csv`) : document attendu en tête des sources, fidélité de la réponse aux passages, temps de réponse.
- **« Pourquoi pas pgvector/ChromaDB ? »** Choix de simplicité sans Docker : les vecteurs sont stockés en base locale et la similarité est calculée en Java ; les adaptateurs ChromaDB/MongoDB existent en profil futur dès que le volume l’exigera.
- **« Votre projet couvre-t-il la prédiction et l’analyse de données du thème ? »** Notre périmètre est volontairement l’assistant conversationnel/NLP ; la prédiction et l’analyse sont des perspectives naturelles à partir des conversations et feedbacks collectés (questions fréquentes sans réponse, volumétrie par département).
- **« Limites connues ? »** PDF 100 % scannés non extractibles sans OCR ; moteur local de secours moins précis que Gemini (synonymes éloignés) ; qualité et fraîcheur des documents source déterminantes.

### Annexe C — Captures de secours
Capturer : écran de connexion, page Documents (recherche classique), page Recherche IA avec une question posée, carte de procédure avec sources, fenêtre « Voir le document », demande de précision sur une question hors sujets. Ranger le tout dans un dossier dédié, dans l’ordre de la démonstration.
