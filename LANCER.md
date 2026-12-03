# Lancer l'application Kanban

L'application ouvre directement un **menu console** : toutes les user stories y sont accessibles,
ainsi que la démonstration complète (choix `20`). Choisir `0` arrête l'application.

## Prérequis

- **Java 21** : `java -version` doit afficher 21 ou plus.
- **Maven** : `mvn -v` doit répondre. Si Windows dit que `mvn` n'est pas reconnu, Maven n'est pas
  dans le `PATH` : ajouter son dossier `bin` au `PATH` du compte, puis **rouvrir le terminal** (et VS Code).
  ```powershell
  $mvnBin = "C:\chemin\vers\apache-maven-3.9.x\bin"
  [Environment]::SetEnvironmentVariable("Path", [Environment]::GetEnvironmentVariable("Path", "User") + ";$mvnBin", "User")
  ```
- Un **vrai terminal** pour profiter des couleurs : Windows Terminal ou le terminal intégré de VS Code.

## Le plus simple : double-clic

Double-cliquer sur **`lancer-kanban.cmd`** à la racine du projet, depuis l'Explorateur de fichiers.
Il ouvre une fenêtre **Windows Terminal** nommée « Kanban » (ou PowerShell si Windows Terminal n'est pas
installé) et y lance le script ci-dessous. Choisir `0` dans le menu arrête l'application ; fermer ensuite la fenêtre.

Les options du script marchent aussi, depuis un terminal : `lancer-kanban.cmd -NouvelleBase`.

## Depuis un terminal : le script

Ouvrir un terminal dans le dossier du projet (dans l'Explorateur : clic droit dans le dossier,
**Ouvrir dans le Terminal**), puis :

```powershell
.\lancer-kanban.ps1
```

Le script passe la console en UTF-8 (accents, cadres des tableaux), masque les logs Spring, la bannière
et le SQL, et coupe le serveur web pour que l'application s'arrête en quittant le menu.

| Commande | Effet |
|---|---|
| `.\lancer-kanban.ps1` | Ouvre le menu, affichage propre |
| `.\lancer-kanban.ps1 -Sql` | Affiche aussi les requêtes SQL (démonstration du N+1) |
| `.\lancer-kanban.ps1 -NouvelleBase` | Supprime la base locale `data/kanban` avant de lancer : les données de démo sont recréées |
| `.\lancer-kanban.ps1 -Postgres` | Utilise PostgreSQL (voir plus bas) |

Les options se combinent : `.\lancer-kanban.ps1 -NouvelleBase -Sql`.

Si PowerShell refuse d'exécuter le script (« l'exécution de scripts est désactivée sur ce système ») :

```powershell
powershell -ExecutionPolicy Bypass -File .\lancer-kanban.ps1
```

## Sans le script

```powershell
chcp 65001
mvn -q spring-boot:run "-Dspring-boot.run.jvmArguments=-Dstdout.encoding=UTF-8" "-Dspring-boot.run.arguments=--spring.jpa.show-sql=false --logging.level.root=WARN --spring.main.banner-mode=off --spring.main.web-application-type=none"
```

| Option | Rôle |
|---|---|
| `chcp 65001` | Console en UTF-8 |
| `-Dstdout.encoding=UTF-8` | Java écrit en UTF-8, comme la console |
| `-q` | Masque les messages de Maven |
| `--spring.jpa.show-sql=false` | Masque le SQL (`true` pour l'afficher) |
| `--logging.level.root=WARN` | Ne garde que les avertissements et les erreurs de Spring |
| `--spring.main.banner-mode=off` | Masque le logo Spring |
| `--spring.main.web-application-type=none` | Pas de serveur web : quitter le menu arrête l'application |

Sans ces options, `mvn spring-boot:run` fonctionne aussi, mais avec les logs, et l'application reste
ouverte après le menu (le serveur web de la console H2 tourne) : l'arrêter avec `Ctrl+C`.

## Depuis VS Code (F5)

Ouvrir `KanbanApplication.java` et cliquer sur **Run**, ou créer `.vscode/launch.json` :

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Kanban",
            "request": "launch",
            "mainClass": "fr.codingfactory.kanban.KanbanApplication",
            "console": "integratedTerminal",
            "vmArgs": "-Dstdout.encoding=UTF-8",
            "args": "--spring.jpa.show-sql=false --logging.level.root=WARN --spring.main.banner-mode=off --spring.main.web-application-type=none"
        }
    ]
}
```

`"console": "integratedTerminal"` est nécessaire pour pouvoir taper dans le menu.

## Avec PostgreSQL (Docker)

```powershell
docker compose up -d
.\lancer-kanban.ps1 -Postgres
```

Docker Desktop doit être démarré. `docker compose down` arrête la base.

## Couleurs

Les couleurs s'activent seules dans un vrai terminal. Si des codes comme `←[36m` s'affichent à la place
(ancienne console Windows), les couper :

```powershell
mvn -q spring-boot:run "-Dspring-boot.run.jvmArguments=-Dstdout.encoding=UTF-8 -Dkanban.couleurs=false"
```

La variable d'environnement `NO_COLOR` les coupe aussi.

## Problèmes fréquents

| Message | Cause | Solution |
|---|---|---|
| `mvn : Le terme «mvn» n'est pas reconnu` | Maven n'est pas dans le `PATH` | Voir Prérequis |
| `Database may be already in use` | L'application tourne déjà (autre terminal) et H2 n'accepte qu'un programme à la fois | Quitter l'autre instance (`0` ou `Ctrl+C`) |
| `NULL non permis pour la colonne ...` / `Colonne ... non trouvée` | La base `data/kanban` a été créée par une autre version du code (autre branche) | `.\lancer-kanban.ps1 -NouvelleBase` |
| `There is insufficient memory for the Java Runtime Environment` | Plus assez de mémoire libre sur le PC | Fermer des programmes, puis relancer |
| Accents ou cadres illisibles (`Ã©`, `?`) | La console n'est pas en UTF-8 | Utiliser le script, ou `chcp 65001` avant de lancer |
