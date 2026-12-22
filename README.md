# Sudo Sandwich

*Sudo, fais-moi un sandwich.*

Une app Android pour consulter et gérer les recettes de ton
[application Cookbook pour Nextcloud](https://github.com/nextcloud/cookbook).

<p>
  <img src="maquettes/phase3-accueil.svg" width="200" alt="Accueil">
  <img src="maquettes/phase3-fiche-recette-haut.svg" width="200" alt="Fiche recette">
  <img src="maquettes/phase3-liste-recettes.svg" width="200" alt="Liste des recettes">
</p>

*Aperçu à partir des maquettes de l'app.*

## Ce que fait l'app

- Accueil avec recherche, recette du jour et tes catégories.
- Fiche recette : photo, temps, portions recalculées, ingrédients à cocher, étapes à cocher.
- Créer et modifier des recettes, avec photo depuis la galerie ou l'appareil photo.
- Importer une recette depuis l'adresse d'une page web.
- Apparence : thème Système, Clair ou Sombre ; couleur d'accent Système (couleurs du téléphone,
  Material You) ou au choix parmi sarcelle, bleu, prune, cuivre, ocre et vert. Ce sont les choix
  du kit graphisme commun à mes apps ([kit-graphisme-app](https://github.com/auborddulit/kit-graphisme-app)).
- En français et en anglais, avec un choix de langue dans les réglages (Android 13 et plus).

Il faut un serveur Nextcloud sur lequel l'application Cookbook est installée.

## Télécharger et installer

1. Sur ton téléphone Android (version 7.1 ou plus récente), ouvre ce lien :
   **[télécharger SudoSandwich.apk](https://github.com/auborddulit/sudo-sandwich/releases/latest/download/SudoSandwich.apk)**
   (toujours la dernière version).
2. Ouvre le fichier téléchargé. Si le téléphone le demande, autorise ton navigateur
   à installer des applications.
3. Lance Sudo Sandwich, entre l'adresse de ton Nextcloud et connecte-toi.

Pour mettre à jour, télécharge et installe simplement la nouvelle version par-dessus :
tes réglages sont gardés. Toutes les versions sont dans les
[Releases](https://github.com/auborddulit/sudo-sandwich/releases).

## D'où vient cette app ?

Sudo Sandwich est une version personnelle (un « fork ») de l'app
[Nextcloud Cookbook pour Android](https://github.com/lneugebauer/nextcloud-cookbook)
créée par **Lukas Neugebauer**. Un grand merci à lui pour son travail.
Si tu veux soutenir le projet d'origine, tu peux
[le sponsoriser sur GitHub](https://github.com/sponsors/lneugebauer).

Cette version n'est ni affiliée à Nextcloud GmbH, ni à l'auteur de l'app originale.

## Confidentialité

L'app n'envoie tes données qu'à ton propre serveur Nextcloud.
Voir la [politique de confidentialité](PRIVACY.md).

## Licence

Ce projet est distribué sous [licence MIT](LICENSE).
Copyright (c) 2021 Lukas Neugebauer pour l'app originale.
