# KanbanBoard — la persistance

Application de gestion de tâches en Spring Boot, dont les données sont enregistrées avec JPA dans une base H2.

## Équipe et rôles

| Membre | Mardi | Mercredi | Jeudi | Vendredi |
|---|---|---|---|---|
| Nom 1 | PO | | | |
| Nom 2 | SM | | | |
| Nom 3 | | | | |

PO = Product Owner, SM = Scrum Master. Les deux rôles changent chaque jour.

Tableau d'équipe : *(lien GitHub Projects ou capture)*

## Lancer l'application

Prérequis : Java 21, Maven.

```bash
mvn spring-boot:run
```
ou lancer `KanbanApplication` depuis l'IDE.

Pour un affichage propre (UTF-8, sans logs ni SQL) : `.\lancer-kanban.ps1`. Toutes les façons de lancer
l'application, les options et les problèmes fréquents sont décrits dans [LANCER.md](LANCER.md).

Au premier lancement, des données de démonstration sont créées (3 utilisateurs, 12 tâches).
Elles sont enregistrées dans `data/kanban.mv.db` et retrouvées aux lancements suivants.
Pour repartir d'une base vide : arrêter l'application et supprimer le dossier `data/`.

### Utiliser PostgreSQL avec Docker (profil postgres)

Une configuration alternative permet d'utiliser PostgreSQL démarré via Docker.

1. Démarrer la base Postgres avec Docker Compose (à la racine du projet) :

   ```bash
   docker compose up -d
   ```

   La base est disponible sur `localhost:5432` avec:
   - Base: `kanban`
   - Utilisateur: `kanban`
   - Mot de passe: `kanban`

2. Lancer l'application avec le profil Spring `postgres`:

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

   ou depuis l'IDE en ajoutant le profil actif `postgres` (Run/Debug configuration > Active profiles).

Notes:
- Le profil par défaut reste H2 (fichier `application.properties`).
- Le profil Postgres est défini dans `src/main/resources/application-postgres.properties`.
- La console H2 est désactivée sur le profil Postgres.
## Menu console (US-7)

Au démarrage, le menu s'affiche directement (les données de démonstration sont créées avant,
au premier lancement, par `DonneesDemo`). Toutes les user stories y sont accessibles :

| Choix | Action | US |
|---|---|---|
| 1 | Afficher le tableau, colonne par colonne | US-1 |
| 2 | Détail d'une tâche : informations, commentaires, historique des statuts | US-6, US-8 |
| 3 | Créer une tâche (priorité MOYENNE si non précisée) | US-2 |
| 4 | Modifier une tâche (un champ laissé vide garde sa valeur) | US-2 |
| 5 | Faire avancer une tâche dans la colonne suivante | US-2, US-10 |
| 6 | Changer le statut d'une tâche | US-2, US-10 |
| 7 | Assigner une tâche | US-2, US-10 |
| 8 | Ajouter une étiquette | US-2 |
| 9 | Commenter une tâche | US-6 |
| 10 | Supprimer une tâche (avec confirmation) | US-2 |
| 11 | Rechercher (critères facultatifs et combinables) | US-4 |
| 12 | Lister page par page, tri au choix (échéance, titre, statut, plus récentes) | US-11 |
| 13 | Utilisateurs, avec leurs tâches en cours par rapport à la limite | US-3, US-10 |
| 14 | Créer un utilisateur | US-3 |
| 15 | Projets et leurs tâches | US-5 |
| 16 | Créer un projet | US-5 |
| 17 | Ranger une tâche dans un projet | US-5 |
| 18 | Supprimer un projet et ses tâches (avec confirmation) | US-5 |
| 19 | Statistiques : en mémoire, calculées par la base, limite par personne | US-9, US-10 |
| 20 | Démonstration complète de toutes les user stories (`DemoKanban`) | toutes |
| 0 | Quitter, ce qui arrête l'application | |

- `MenuConsole` (package `config`) ne contient aucune règle métier : il appelle les services.
- Les refus métier (`KanbanException`) et les saisies invalides sont affichés, puis le menu reprend.
- Les requêtes SQL sont masquées pour garder le menu lisible. Pour les afficher
  (démonstration du N+1) :
  ```bash
  mvn spring-boot:run -Dspring-boot.run.arguments=--spring.jpa.show-sql=true
  ```
- L'affichage (tableaux encadrés, sections, couleurs) est centralisé dans `Affichage` (package `config`),
  utilisé par la démo et par le menu. Les couleurs ne s'activent que dans un vrai terminal ;
  `-Dkanban.couleurs=false` (ou la variable d'environnement `NO_COLOR`) les coupe, `-Dkanban.couleurs=true` les force.

## Console H2

Pendant que l'application tourne : http://localhost:8080/h2-console

- JDBC URL : `jdbc:h2:file:./data/kanban`
- User Name : `sa`
- Password : (vide)

## Schéma des tables

```
UTILISATEUR                    TACHE                                    TACHE_ETIQUETTES
-----------                    -----                                    ----------------
id (PK)        <──────┐        id (PK)                    <──────────   tache_id (FK)
nom                   │        titre                                    etiquette
email (UNIQUE)        └──────  assigne_id (FK, nullable)
                               description
                               statut     (texte : A_FAIRE, EN_COURS…)
                               priorite   (texte : BASSE, MOYENNE…)
                               echeance
```

- `PROJET` (US-5) : `id`, `nom`. La table `TACHE` porte la clé étrangère `projet_id` (FK → `PROJET`, nullable).
- Une tâche appartient à **0 ou 1** projet ; un projet contient plusieurs tâches.
- Une tâche est assignée à **0 ou 1** utilisateur (`@ManyToOne`).
- Les étiquettes d'une tâche sont stockées dans une table à part (`@ElementCollection`).
- `COMMENTAIRE` (US-6) : `id`, `texte`, `date`, `auteur_id` (FK → `UTILISATEUR`), `tache_id` (FK → `TACHE`).
- `CHANGEMENT_STATUT` (US-8) : `id`, `ancien_statut`, `nouveau_statut`, `date_changement`, `tache_id` (FK → `TACHE`).

## Organisation du code

| Package | Rôle |
|---|---|
| `model` | Entités JPA et règles métier (`Tache`, `Projet`, `Utilisateur`, `Commentaire`, `ChangementStatut`, `Statut`, `Priorite`) ; records de projection pour les statistiques (`ChargeUtilisateur`, `TacheEnRetard`) |
| `repository` | Interfaces Spring Data (`TacheRepository`, `ProjetRepository`, `UtilisateurRepository`, `ChangementStatutRepository`, `StatistiquesRepository`) |
| `service` | Logique applicative ; seuls les services utilisent les repositories (`TacheService`, `ProjetService`, `UtilisateurService`, `RechercheTachesService`, `LimiteEnCoursService`, `HistoriqueService`, `StatistiquesService`). `Statistiques` calcule en mémoire avec des streams |
| `exception` | Exceptions métier (`KanbanException` et ses sous-classes) |
| `config` | Données de démo (`DonneesDemo`), démonstration (`DemoKanban`), menu console (`MenuConsole`), mise en forme (`Affichage`) |

## Documentation du code (Javadoc)

```bash
mvn clean javadoc:javadoc
```

La documentation est générée dans `target/reports/apidocs` : ouvrir `index.html` dans un navigateur.
Elle décrit chaque package (couches de l'application), chaque classe et les méthodes publiques :
paramètres, valeur retournée et exceptions métier levées. Les classes internes au package `config`
(comme `Affichage`) sont incluses. `clean` est nécessaire : sans lui, une documentation déjà générée
n'est pas mise à jour.

## User stories terminées

| US | Description | Statut |
|---|---|---|
| US-1 | Données conservées à l'arrêt du programme | ✅ |
| US-2 | Gérer les tâches | ✅ |
| US-3 | Gérer les utilisateurs | ✅ |
| US-4 | Rechercher des tâches | ✅ |
| US-5 | Organiser les tâches en projets | ✅ |
| US-6 | Commenter une tâche | ✅ |
| US-7 | Menu console | ✅ |
| US-8 | Historique des changements de statut | ✅ |
| US-9 | Statistiques calculées par la base | ✅ |
| US-10 | Limiter les tâches en cours par personne | ✅ |
| US-11 | Trier et paginer les listes | ✅ |
| Bonus | Problème N+1 avant / après `@EntityGraph` | ✅ |

## Choix de conception

- **`Utilisateur` n'est plus un record** : JPA a besoin d'un constructeur sans argument et de champs non `final` pour recréer les objets lus en base.
- **Les enums sont stockés en texte** (`@Enumerated(EnumType.STRING)`) : avec la valeur par défaut (la position), ajouter un statut au milieu de l'enum corromprait les données existantes.
- **`equals` sur l'id, `hashCode` constant** : l'id vaut `null` avant le premier `save`, puis reçoit une valeur. Un hashCode basé sur l'id changerait et rendrait les `HashSet` incohérents.
- **Données de démonstration créées au premier lancement seulement** : `DonneesDemo` vérifie d'abord si la base contient des utilisateurs.
- **Records pour les résultats de statistiques** : `ChargeUtilisateur` et `TacheEnRetard` ne sont pas des entités (pas de table). Ce sont des résultats de calcul en lecture seule, remplis directement par les requêtes JPQL.
- **`@EntityGraph` en mode `LOAD`** : on ajoute le chargement de la personne et des étiquettes sans changer celui des autres champs (les commentaires restent chargés), pour ne rien casser chez les autres US.

## US-5 : organiser les tâches en projets

- **Relation** : `Tache.projet` (`@ManyToOne`) porte la clé étrangère `projet_id` : c'est le côté
  propriétaire. `Projet.taches` (`@OneToMany(mappedBy = "projet")`) en est le côté inverse.
- **Les deux côtés restent cohérents** : seule la méthode `Projet.ajouterTache` modifie la relation.
  Une tâche déjà rangée ailleurs change de projet.
- **Suppression** : `cascade = CascadeType.ALL` supprime les tâches avec leur projet, ainsi que leurs
  étiquettes, commentaires et historique. Pas d'`orphanRemoval` : une tâche peut changer de projet.
- **Service** : `ProjetService` (`creer`, `lister`, `trouver`, `ajouterTache`, `listerTaches`, `supprimer`).
  Un projet inconnu lève une `ProjetIntrouvableException`.
- **Liste des tâches d'un projet** : requête dérivée `findByProjetIdOrderById`.

Démonstration : `DemoKanban.demoUs5()`. Sur une base créée avant US-5, les projets de démonstration
n'existent pas : supprimer le dossier `data/` pour les créer.

## US-4 : la recherche de tâches

Service : `RechercheTachesService` (package `service`), qui utilise `TacheRepository`.

**Requêtes dérivées** (un critère à la fois, Spring déduit la requête du nom de la méthode) :

| Méthode | Recherche |
|---|---|
| `findByStatut` | par statut |
| `findByPriorite` | par priorité |
| `findByAssigneId` | par personne assignée (on traverse la relation `assigne`) |
| `findByTitreContainingIgnoreCase` | par mot du titre, sans tenir compte de la casse |

**Requête JPQL `@Query` `rechercher`** : tous les critères à la fois, facultatifs et combinables.
- Chaque critère s'écrit `(:critere is null or ...)` : un paramètre `null` désactive son filtre.
- `left join t.etiquettes e` permet de chercher par étiquette ; `distinct` retire les doublons
  créés par cette jointure (une tâche avec deux étiquettes apparaîtrait deux fois).
- `lower(...)` des deux côtés rend la recherche insensible à la casse.
- Le service transforme un texte vide ou fait d'espaces en `null`, pour que le critère soit ignoré.

Exemple : `rechercher(Statut.EN_COURS, null, null, null, "back")` renvoie les tâches en cours étiquetées « back ».

## US-10 : limite de tâches en cours par personne

La limite est réglée dans `application.properties`, sans toucher au code Java :
```properties
kanban.limite-en-cours=3
```

- `LimiteEnCoursService.verifier(Utilisateur)` compte les tâches EN_COURS de la personne
  avec la requête dérivée `countByAssigneIdAndStatut`, et lance une `LimiteEnCoursException`
  si la limite est déjà atteinte.
- La limite est lue avec `@Value("${kanban.limite-en-cours}")`.
- Le comptage est fait **par la base** (`select count(*)`), et pas en chargeant toutes les tâches en Java.
- Une tâche sans assigné n'est soumise à aucune limite.
- La vérification est appelée par `TacheService` (US-2) quand une tâche passe EN_COURS,
  ou quand on assigne une tâche déjà EN_COURS.

Démonstration : `DemoKanban.demoUs10()` vérifie chaque personne. Avec `kanban.limite-en-cours=2`,
Chloé (2 tâches en cours) est refusée.

## US-11 : trier et paginer les listes

Deux listes peuvent être triées et découpées en pages, **par la base** (`order by`, `offset`, `fetch first`) :

| Liste | Tri | Pagination |
|---|---|---|
| toutes les tâches | `TacheService.lister(Sort)` | `TacheService.listerParPage(Pageable)` |
| résultats de recherche | (via le `Pageable`) | `RechercheTachesService.rechercherParPage(..., Pageable)` |

- `findAll(Sort)` et `findAll(Pageable)` sont fournis par `JpaRepository`. `findAll(Sort)` est redéclaré
  dans `TacheRepository` uniquement pour lui ajouter l'`@EntityGraph` du bonus N+1.
- La recherche paginée est une nouvelle `@Query` avec une **`countQuery`** : `select count(distinct t)`.
  Le `distinct` évite de compter deux fois une tâche qui a plusieurs étiquettes.
- On demande une page avec `PageRequest.of(numero, taille, Sort.by("attribut"))` ; les pages sont
  numérotées à partir de 0. Une `Page` donne aussi le nombre total de tâches et de pages.

Points d'attention :
- **Priorité** : elle est stockée en texte (`EnumType.STRING`), donc un tri par la base sur `priorite`
  serait alphabétique (BASSE, CRITIQUE, HAUTE, MOYENNE). Pour trier par importance, on garde le
  `compareTo` de `Tache` (tri en Java).
- **Échéances vides** : en tri croissant par la base, H2 place les tâches sans échéance **en premier**,
  alors que le `compareTo` de `Tache` les place en dernier.
- **N + 1** : corrigé par le bonus (voir « Bonus : le problème N+1 » plus bas) : `@EntityGraph` sur
  `findAll(Sort)`, et chargement par lots pour la pagination.

Démonstration : `DemoKanban.demoUs11()`. La recherche « étiquette back », par pages de 2,
donne 5 tâches sur 3 pages.

## US-9 : statistiques calculées par la base

Les requêtes sont dans `StatistiquesRepository` (JPQL avec `@Query`), utilisées par `StatistiquesService`
et affichées par `DemoKanban.demoUs9()`.

- **Charge par personne** : `JOIN` vers l'utilisateur assigné, `GROUP BY` sur l'utilisateur et `COUNT`
  des tâches non terminées, de la personne la plus chargée à la moins chargée.
- **Tâches en retard** : échéance avant `CURRENT_DATE` et statut différent de `TERMINEE`.
  Le `LEFT JOIN` garde les tâches non assignées.

Les résultats sont des **projections dans des records** (`ChargeUtilisateur`, `TacheEnRetard`) :
la requête construit directement ces objets avec `SELECT new ...`, sans charger d'entités `Tache`.

**Différence avec `Statistiques` (calcul en Java)** : pour obtenir la charge par personne, `Statistiques`
a besoin de **toutes les tâches complètes** (2 requêtes depuis le bonus N+1, 28 avant), puis compte en Java.
`StatistiquesService` envoie une seule requête, et la base ne renvoie que le résultat (une ligne par personne).

`StatistiquesRepository` hérite de `Repository` (et pas de `JpaRepository`) : il n'expose que ses
requêtes de lecture, sans `save` ni `delete`.

Choix : seules les personnes qui ont au moins une tâche en cours apparaissent dans la charge (la requête
part des tâches avec un `JOIN`). Pour afficher aussi les personnes libres, il faudrait partir des
utilisateurs avec un `LEFT JOIN`.

## US-6 : commenter une tâche

Permet d'ajouter des commentaires aux tâches et de les lister. La suppression d'une tâche supprime
également ses commentaires.

- Entité `Commentaire` (package `model`) avec :
    - `auteur` (`Utilisateur`, obligatoire)
    - `tache` (`Tache`, obligatoire)
    - `date` (`LocalDateTime`, automatique si non fournie)
    - `texte` (obligatoire, max 2000 caractères)
- Relation dans `Tache` : `@OneToMany(mappedBy="tache", cascade=ALL, orphanRemoval=true, fetch=EAGER)` avec `@OrderBy("date ASC")` pour un listage chronologique.
- Méthode métier `Tache.commenter(Utilisateur auteur, String texte)` qui crée et associe un commentaire à la tâche.
- Service `TacheService` :
    - `commenter(Long idTache, Long idAuteur, String texte)` ajoute un commentaire (vérifie l'existence de la tâche et de l'utilisateur).
    - `listerCommentaires(Long idTache)` renvoie la liste des commentaires (ordre chronologique).
- Suppression en cascade : `TacheService.supprimer(id)` supprime également les commentaires liés via `cascade + orphanRemoval`.

Exemples d'utilisation (depuis un service ou la démo) :

```java
Commentaire c = tacheService.commenter(idTache, idAuteur, "Mon commentaire");
List<Commentaire> commentaires = tacheService.listerCommentaires(idTache);
```

## Bonus : le problème N+1 avant / après

### Le problème
Pour afficher le tableau (12 tâches), Hibernate faisait **28 requêtes** :
1 pour les tâches, puis 3 pour les personnes assignées, 12 pour les étiquettes et 12 pour les commentaires,
soit une requête **par tâche** pour chaque collection (`@ManyToOne` et `EAGER` chargés un par un).

### La solution
1. **`@EntityGraph`** dans `TacheRepository`, sur `findAll()`, `findAll(Sort)` et les recherches simples d'US-4 :
   la personne, le projet et les étiquettes sont chargés **dans la même requête** que les tâches (`left join`).
   ```java
   @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"}, type = EntityGraphType.LOAD)
   List<Tache> findAll();
   ```
   `LOAD` : les autres champs gardent leur chargement habituel (les commentaires restent chargés).

2. **Chargement par lots** pour les commentaires, dans `application.properties` :
   ```properties
   spring.jpa.properties.hibernate.default_batch_fetch_size=20
   ```
   Les commentaires de toutes les tâches sont chargés en **une** requête (`where tache_id in (...)`).
   On ne les met pas dans l'`@EntityGraph` : joindre deux collections (étiquettes et commentaires)
   dans la même requête multiplierait les lignes et dupliquerait les commentaires.

### Résultat

| Pour afficher le tableau | Avant | Après |
|---|---|---|
| Requêtes SQL | 28 | **2** |
| Lignes de la console (démo complète) | 4 577 | 2 330 |

Non modifiés volontairement : les `@Query` de recherche multicritère et de pagination (US-4, US-11),
qui ont déjà leurs propres jointures. Elles profitent quand même du chargement par lots.

## Ce qui n'a pas été fait

*(à compléter en fin de projet)*