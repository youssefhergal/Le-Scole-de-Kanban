<#
.SYNOPSIS
    Lance l'application Kanban (menu console) avec un affichage propre.

.DESCRIPTION
    - passe la console en UTF-8 (accents et cadres du tableau)
    - masque les logs Spring, la banniere et le SQL
    - coupe le serveur web : quitter le menu (choix 0) arrete l'application
    Voir LANCER.md pour le detail.

.PARAMETER Sql
    Affiche les requetes SQL (utile pour montrer le probleme N+1).

.PARAMETER Postgres
    Utilise le profil "postgres" (base PostgreSQL lancee avec docker compose).

.PARAMETER NouvelleBase
    Supprime la base H2 locale (data/kanban) avant de lancer : les donnees de demo sont recreees.

.EXAMPLE
    .\lancer-kanban.ps1
.EXAMPLE
    .\lancer-kanban.ps1 -Sql
.EXAMPLE
    .\lancer-kanban.ps1 -NouvelleBase
#>
param(
    [switch]$Sql,
    [switch]$Postgres,
    [switch]$NouvelleBase
)

# Console en UTF-8 : sans cela les accents et les cadres s'affichent mal
chcp 65001 > $null
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# Le script se lance depuis la racine du projet, ou qu'il soit appele
Set-Location $PSScriptRoot

# PATH relu dans la configuration Windows : une fenetre ouverte par un programme lance
# avant l'ajout de Maven au PATH (double-clic, autre terminal) trouve quand meme mvn
$env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")

function Stop-AvecMessage([string]$message) {
    Write-Host $message -ForegroundColor Red
    Read-Host "Appuyez sur Entree pour fermer"
    exit 1
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Stop-AvecMessage "Maven (mvn) est introuvable : ajoutez son dossier bin au PATH (voir LANCER.md)."
}

if ($NouvelleBase) {
    Remove-Item "data\kanban.mv.db", "data\kanban.trace.db" -ErrorAction SilentlyContinue
    Write-Host "Base locale supprimee : les donnees de demonstration vont etre recreees." -ForegroundColor Yellow
}

$arguments = @(
    "--spring.jpa.show-sql=$($Sql.IsPresent.ToString().ToLower())",
    "--logging.level.root=WARN",
    "--spring.main.banner-mode=off",
    "--spring.main.web-application-type=none"
)
if ($Postgres) {
    $arguments += "--spring.profiles.active=postgres"
}

mvn -q spring-boot:run `
    "-Dspring-boot.run.jvmArguments=-Dstdout.encoding=UTF-8" `
    "-Dspring-boot.run.arguments=$($arguments -join ' ')"

if ($LASTEXITCODE -ne 0) {
    Stop-AvecMessage "L'application s'est arretee sur une erreur (voir le message ci-dessus et LANCER.md)."
}
