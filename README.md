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

Au premier lancement, des données de démonstration sont créées (3 utilisateurs, 12 tâches).
Elles sont enregistrées dans `data/kanban.mv.db` et retrouvées aux lancements suivants.
Pour repartir d'une base vide : arrêter l'application et supprimer le dossier `data/`.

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

- Une tâche est assignée à **0 ou 1** utilisateur (`@ManyToOne`).
- Les étiquettes d'une tâche sont stockées dans une table à part (`@ElementCollection`).

## Organisation du code

| Package | Rôle |
|---|---|
| `model` | Entités JPA et règles métier (`Tache`, `Utilisateur`, `Statut`, `Priorite`) |
| `repository` | Interfaces Spring Data (`TacheRepository`, `UtilisateurRepository`) |
| `service` | Logique applicative ; seuls les services utilisent les repositories |
| `exception` | Exceptions métier (`KanbanException` et ses sous-classes) |
| `config` | Scénario de démonstration (`DemoKanban`) |

## User stories terminées

| US | Description | Statut |
|---|---|---|
| US-1 | Données conservées à l'arrêt du programme | ✅ |
| US-2 | Gérer les tâches | ⬜ |
| US-3 | Gérer les utilisateurs | ⬜ |
| US-4 | Rechercher des tâches | ✅ |
| US-5 | Organiser les tâches en projets | ⬜ |

## Choix de conception

- **`Utilisateur` n'est plus un record** : JPA a besoin d'un constructeur sans argument et de champs non `final` pour recréer les objets lus en base.
- **Les enums sont stockés en texte** (`@Enumerated(EnumType.STRING)`) : avec la valeur par défaut (la position), ajouter un statut au milieu de l'enum corromprait les données existantes.
- **`equals` sur l'id, `hashCode` constant** : l'id vaut `null` avant le premier `save`, puis reçoit une valeur. Un hashCode basé sur l'id changerait et rendrait les `HashSet` incohérents.
- **Données de démonstration créées au premier lancement seulement** : `DemoKanban` vérifie d'abord si la base contient des utilisateurs.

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

## Ce qui n'a pas été fait

*(à compléter en fin de projet)*

---

Les réponses aux questions du TP 1 sont dans [docs/TP1-reponses.md](docs/TP1-reponses.md).