# Tapis Rond : commande en ligne et gestion d’un restaurant de sushis

Deux applications web Java (servlets et JSP) qui partagent les mêmes données : le site où les clients commandent, et l’espace où le restaurant prépare, sert et suit ses stocks.

![Le site client](docs/menu.png)

Projet réalisé à l’Université de Bordeaux, puis repris : règles de gestion, sécurité, interface et tests. Le restaurant est fictif.

## Voir le site

**[sushi-demo-7x40.onrender.com](https://sushi-demo-7x40.onrender.com)**

Le bandeau en haut du site mène au [côté restaurant](https://sushi-demo-7x40.onrender.com/SushiAdmin/), ouvert en un clic. Les données sont fictives. Après une période sans visite, le premier chargement prend environ une minute.

## Côté client

- Carte par catégorie, recherche, filtre végétarien, fiche de chaque plat avec ses allergènes
- Panier avec total en direct : sur place, à emporter ou livré, dès que possible ou à une heure choisie
- Suivi de la commande mis à jour tout seul, et facture imprimable, accessibles avec un code secret
- Réservation d’une table, dans la limite de 30 couverts par créneau

## Côté restaurant

![La cuisine](docs/cuisine.png)

- **Cuisine** : les commandes arrivent sans recharger la page, avec le temps d’attente et les précisions du client
- **Tableau de bord** : ventes du jour et de la semaine, plats les plus commandés, tables du jour, stocks bas
- Menu, allergènes, stocks, recettes, tarifs de livraison et réservations
- Historique avec recherche, export CSV pour Excel, et API JSON en lecture : `/SushiAdmin/api?ressource=sushis`
- Thème clair ou sombre, et pages adaptées au téléphone

## Lancer le projet

Avec Docker, en mode démonstration :

```sh
docker build -t sushi .
docker run -p 8080:8080 -e SUSHI_DEMO=true sushi
```

- Site client : http://localhost:8080
- Restaurant : http://localhost:8080/SushiAdmin

Sans Docker, il faut un JDK 8 ou plus récent et Tomcat 9 :

```sh
SERVLET_API=/chemin/tomcat/lib/servlet-api.jar ./construire.sh
```

Le script lance les tests puis crée `build/ROOT.war` et `build/SushiAdmin.war`, à copier dans le dossier `webapps` de Tomcat. Les deux dossiers `SushiApp` et `SushiAdmin` s’ouvrent aussi comme projets Eclipse.

| Variable | Rôle |
|---|---|
| `SUSHI_ADMIN_USER`, `SUSHI_ADMIN_PASSWORD` | Identifiants du restaurant. Sans eux, l’accès est fermé. |
| `SUSHI_DATA` | Dossier des données. Par défaut `webapps/sushi_data`. |
| `SUSHI_DEMO` | `true` : accès libre au restaurant, données fictives remises à zéro toutes les six heures. À ne jamais activer avec de vraies données. |

## Architecture

```mermaid
flowchart LR
    Client --> App[SushiApp]
    Restaurant --> Admin[SushiAdmin]
    App --> Metier[metier.Restaurant<br/>règles de gestion]
    Admin --> Metier
    Metier --> Fichiers[(fichiers texte UTF-8)]
```

- `metier` : règles et fichiers. Le paquet est copié à l’identique dans les deux applications ; `construire.sh` refuse de continuer si les copies diffèrent.
- `web` : servlets. `WEB-INF/jsp` et `WEB-INF/tags` : pages et composants.

Les données sont dans des fichiers texte, sans base de données. Quelques choix en découlent :

- **Un seul verrou pour les deux applications.** Chacune a sa copie des classes, un `synchronized` ordinaire ne suffirait pas. Le verrou est une chaîne internée, unique dans la machine virtuelle. Un test lance 40 commandes simultanées sur 10 portions.
- **Écriture dans un fichier temporaire, puis remplacement** : une panne ne laisse pas de fichier à moitié écrit.
- **Prix et nom du plat gardés dans la commande** : une facture ne change pas si le menu change.

## Règles et sécurité

- Une commande est refusée en entier si un seul plat manque.
- Annuler rend les plats au stock, une seule fois. Une commande servie ou annulée est close.
- Un client ne voit que ses commandes : celles de son navigateur, ou celle dont il a le code.
- Toute modification passe par un formulaire protégé par un jeton (CSRF).
- Prix TTC, TVA à 10 %.

## Limites

La cuisine et le suivi interrogent le serveur toutes les dix secondes : c’est simple et suffisant pour un restaurant, mais pas instantané.

Le verrou ne protège qu’un seul serveur Tomcat : pour en utiliser plusieurs, il faudrait une base de données. Le paiement en ligne n’est pas géré.

Icônes [Lucide](https://lucide.dev) (licence ISC), police Schibsted Grotesk (licence OFL). Photos [Unsplash](https://unsplash.com/license), chargées depuis leur serveur.
