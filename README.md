# KanbanBoard — TP 1 : le socle du Kanban

## Équipe

- _Nom 1_
- _Nom 2_
- _Nom 3_

## Réponses aux questions

### Q1. Pourquoi un record pour `Utilisateur` mais pas pour `Tache` ?

Un utilisateur ne change pas après sa création : c'est une simple donnée immuable. Un record convient parfaitement, car il génère automatiquement le constructeur, les accesseurs, `equals`, `hashCode` et `toString`, et ses champs sont `final`.

Une tâche, au contraire, est **mutable** : son statut, sa priorité et son assignation évoluent au cours de sa vie. Or les champs d'un record ne peuvent pas être modifiés. De plus, `equals` et `hashCode` d'un record utilisent **tous** les champs, alors que pour une tâche on veut une égalité basée uniquement sur l'identifiant.

### Q2. Que se passerait-il dans un `HashSet<Tache>` si `equals` utilisait aussi le statut, et qu'on changeait le statut d'une tâche après l'avoir ajoutée ?

`hashCode` doit être cohérent avec `equals` : il utiliserait donc lui aussi le statut. Lors de l'ajout, la tâche est rangée dans le « seau » correspondant à son ancien hash. Après le changement de statut, son hash change, mais elle reste dans l'ancien seau.

Résultat : le `HashSet` ne la retrouve plus. `contains(tache)` renvoie `false`, `remove(tache)` ne la supprime pas, et on peut même ajouter la même tâche une seconde fois, ce qui crée un doublon. L'ensemble devient incohérent. C'est pourquoi `equals` et `hashCode` doivent reposer sur un attribut qui ne change pas : l'identifiant `final`.

### Q3. Pourquoi `getTaches()` ne renvoie-t-il pas directement la liste interne ?

Renvoyer la liste interne permettrait à n'importe quel code extérieur de la modifier (`getTaches().add(...)`, `clear()`...) sans passer par `ajouterTache` ou `retirerTache`. Il pourrait ainsi contourner les règles du projet, par exemple ajouter deux fois la même tâche. C'est une rupture de l'**encapsulation**.

En renvoyant une vue non modifiable (`Collections.unmodifiableList`), toute tentative de modification lève une `UnsupportedOperationException`. Le projet reste seul maître de son état interne.
