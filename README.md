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

### Q4. Pourquoi la borne `T extends Identifiable<ID>` est-elle nécessaire dans `InMemoryRepository` ?

Le repository range chaque entité dans une `Map<ID, T>` avec `entite.getId()` comme clé, et `save` vérifie que cet identifiant n'est pas null. Sans la borne, `T` pourrait être n'importe quel type (`String`, `Object`...) : le compilateur ne saurait pas que `T` possède une méthode `getId()`, et l'appel ne compilerait pas.

La borne garantit à la compilation que toute entité stockée fournit un identifiant du bon type `ID`. Elle empêche aussi de créer un repository pour un type qui n'a pas d'identifiant.

### Q5. Pourquoi `Predicate<? super T>` plutôt que `Predicate<T>` ?

Un prédicat capable de tester un **sur-type** de `T` sait aussi tester un `T`. Avec `? super T`, la méthode accepte un `Predicate<Tache>`, mais aussi un `Predicate<Identifiable<Long>>` ou un `Predicate<Object>`. Cela permet d'écrire un filtre générique une seule fois et de le réutiliser pour plusieurs repositories (principe PECS : *Consumer Super*, le prédicat consomme des `T`).

Exemple qui ne compilerait pas avec `Predicate<T>` :

```java
Predicate<Identifiable<Long>> idPair = e -> e.getId() % 2 == 0;

Repository<Tache, Long> taches = new InMemoryRepository<>();
Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<>();

taches.findAll(idPair);        // erreur avec Predicate<Tache> : Predicate<Identifiable<Long>> n'est pas un Predicate<Tache>
utilisateurs.findAll(idPair);  // même filtre réutilisé pour les utilisateurs
```

Les génériques Java sont invariants : `Predicate<Identifiable<Long>>` n'est pas un sous-type de `Predicate<Tache>`, même si `Tache` implémente `Identifiable<Long>`. Le joker `? super T` lève cette restriction.

## Notes pour mardi : les transitions de statut

Les règles de `Tache.changerStatut` sont codées avec des `if`. Ce qui nous gêne :

- Les règles sont centralisées dans une seule méthode : chaque nouvelle règle ajoute un `if`, et la méthode grossit vite.
- Seules deux transitions sont interdites. Tout le reste est permis, y compris des retours en arrière discutables (par exemple `TERMINEE -> EN_COURS`, ou `EN_REVUE -> A_FAIRE`).
- Les transitions autorisées ne sont écrites nulle part de façon explicite : il faut lire tous les `if` pour les déduire.
- Le comportement propre à chaque statut (par exemple ce qu'on peut modifier sur une tâche terminée) n'a pas d'endroit naturel où vivre.

Le pattern **State** devrait donner à chaque statut sa propre classe, qui saura vers quels statuts elle peut aller.
