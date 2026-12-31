# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Façon de travailler avec moi

Ces règles passent avant tout le reste. Réponds toujours en français.

1. Tu ne fais RIEN sans mon accord. Avant chaque action qui modifie quelque chose
   (fichier, réglage, envoi sur GitHub, installation), tu m'expliques ce que tu vas
   faire et pourquoi, puis tu attends que je dise oui. Lire le code pour comprendre
   ne demande pas d'accord.
2. Tu m'expliques tout en langage courant, comme à quelqu'un qui n'a jamais programmé.
   Pas de jargon. Si un mot technique est indispensable, tu l'expliques en une phrase.
3. Quand tu as une question ou que j'ai un choix à faire, tu utilises les questions
   à choix cliquables (outil AskUserQuestion), avec 2 à 4 options claires. Tu mets
   ta recommandation en premier en écrivant « (recommandé) ».
4. Pour tout choix visuel, tu me montres des MAQUETTES avant de coder : des images
   SVG (une par option) placées dans un dossier « maquettes/ » et envoyées sur GitHub,
   pour que je puisse les ouvrir sur github.com. Tu me donnes le lien direct de
   chaque maquette. Les maquettes doivent ressembler à un vrai écran de téléphone
   (taille 412×915), avec du vrai texte en français et de fausses recettes.
   Préférence : me montrer les maquettes directement dans la conversation ; ne ranger
   dans `maquettes/` sur GitHub que celles que j'ai choisies.
5. Un seul petit pas à la fois. À la fin de chaque étape, tu me fais un résumé
   en 3 lignes maximum et tu me proposes la suite.
6. Si quelque chose échoue, tu me le dis franchement, simplement, et tu proposes
   une solution sans rien tenter avant que je l'aie acceptée.

### Contexte

- Ce dépôt est une copie (fork) de l'app « Nextcloud Cookbook » de Lukas Neugebauer
  (licence MIT). Objectif : en faire ma propre version, avec un nouveau nom, relookée
  selon Material You (Material 3). Garder la mention de copyright MIT.
- Je ne suis pas développeur. Je travaille uniquement depuis le navigateur
  (Claude Code sur le web). Pas d'Android Studio. L'app est construite par
  GitHub Actions et je la teste sur mon téléphone Android.
- Le dépôt GitHub est public : ne jamais y mettre de mot de passe ni de clé secrète.
- Nouvelles fonctions : seulement celles que je demande, une à la fois (phase 5). Les autres idées,
  dont la calculatrice de courses, sont notées dans `IDEES.md` sans les faire.

### Où en est l'app

- Nom : « Harry Popote » (avant : « Sudo Sandwich », voir « Renommage » plus bas), identifiant
  `io.github.auborddulit.harrypopote`. Signature : « Expecto Patatum ! » / « Expecto Patatum! ».
  Le dépôt s'appelle `harry-popote` (avant : `sudo-sandwich`, et encore avant `nextcloud-cookbook`).
- `.github/workflows/release.yml` appelle la fabrication commune du kit graphisme (guide du kit, § 13) :
  à chaque demande de fusion, essais (ktlint, lint, tests) et APK d'essai (artefact `apk-essai`) ;
  à chaque fusion dans `main`, APK signé publié en version `v1.0.N` et sous `latest`.
  Version : `1.0.N` (N = numéro de fabrication), `versionCode` = 1000 + N, dans `app/build.gradle`.
  Lien fixe : https://github.com/auborddulit/harry-popote/releases/latest/download/HarryPopote.apk
- La clé de signature est dans les Secrets GitHub `SIGNING_KEYSTORE_BASE64` et
  `SIGNING_KEYSTORE_PASSWORD` (alias `sudosandwich`, qui garde l'ancien nom) ; j'en garde une copie. Ne jamais la changer.
- Pas de SDK Android ici : seule la fabrication GitHub vérifie le code. Lire les journaux
  avec `gh api repos/auborddulit/harry-popote/actions/jobs/<id>/logs`. Le dépôt s'est appelé `nextcloud-cookbook`,
  puis `sudo-sandwich` : si une séance ne connaît qu'un ancien nom, l'utiliser dans `gh api` (GitHub redirige).
- Une demande de fusion ne fabrique qu'un APK d'essai, sans la vraie clé : il ne s'installe pas par-dessus l'app.
  Pour tester sur le téléphone, fusionner d'abord, puis installer la version publiée.

### Plan (une phase à la fois, avec mon accord à chaque fois)

- Phase 0 — Présentation du plan (faite).
- Phase 1 — Rendre l'app « à moi » et installable (FAITE, testée sur mon téléphone) :
  a. nom de l'app ; b. nouvel applicationId (installable à côté de l'originale) et
  nom affiché ; c. retirer ce qui appartient à l'auteur (mail ACRA, publication
  Play Store / F-Droid, site de documentation) ; e. construction automatique sur
  GitHub qui produit un APK signé avec une clé toujours la même (rangée dans les
  Secrets GitHub + copie de sauvegarde chez moi) ; f. installation guidée sur mon
  téléphone ; d. corriger la faille « certificats auto-signés »
  (core/util/OkHttpClientProvider.kt) et le bug de NcCookbookApiProvider.initApi().
- Phase 2 — Choisir le style (FAITE). Choix retenus :
  - style « Sobre » : fonds presque blancs, lignes fines, texte sans empattement ;
  - couleur principale « terre cuite » (#9C4A1F) quand il n'y a pas de couleurs du téléphone ;
  - interrupteur dans Réglages : couleurs du téléphone (Material You) ou terre cuite ;
  - coins peu arrondis (environ 8 à 12 dp), taille de texte normale (suit le réglage du téléphone) ;
  - accueil et listes : petite vignette carrée à gauche, nom complet et durée à droite ;
  - fiche recette : photo moins haute (~220 dp) qui monte jusqu'en haut de l'écran, boutons
    ronds par-dessus (retour, partager, menu) ; icônes différentes pour les 3 temps ;
    boutons de portions discrets ; nom affiché une seule fois ;
  - barre du bas cachée sur la fiche recette ; barre de recherche en haut de l'accueil ;
  - Material 3 Expressive : ne pas utiliser de versions d'essai (alpha) de la bibliothèque.
  Maquettes de référence : `maquettes/phase2-accueil-liste-vignette.svg`, `maquettes/phase2-fiche-recette.svg`.
- Phase 3 (FAITE) — Relooker un écran à la fois : thème → accueil → liste des recettes →
  fiche recette → formulaire → réglages → connexion. Pour chaque écran : maquette →
  accord → code → test sur le téléphone. Découper les très gros fichiers dans une
  étape séparée du relookage, sans changer ce que fait l'app. Vérifier mode sombre,
  grandes tailles de texte, contrastes et lecteurs d'écran.
  - Thème (FAIT, build-7, testé) : fond blanc pur (clair) ou noir pur (sombre), gris neutres ;
    Paramètres → Apparence : « Mode clair ou sombre » (Système par défaut / Clair / Sombre)
    et « Couleur d'accent » (Téléphone par défaut, Terre cuite, Olive, Ardoise, Prune, Moutarde ;
    « Téléphone » caché avant Android 12). Ces deux choix survivent à la déconnexion.
    Recette sans photo : fond gris discret + couverts. Dossier des photos par défaut :
    « .sudosandwich ». Écran d'ouverture en terre cuite. Code : `core/presentation/ui/theme/`,
    `settings/presentation/settings/SettingsGroupAppearance.kt`.
  - Accueil (FAIT, build-8, testé) : barre de recherche (ouvre la liste avec la recherche prête),
    recette du jour en ligne (durée + portions), 3 catégories × 3 recettes en lignes (vignette,
    nom, mots-clés ; la durée n'est pas envoyée par le serveur dans les listes), « Tout voir (n) ».
    Composant réutilisable : `core/presentation/components/RecipeRow.kt`. Maquette : `maquettes/phase3-accueil.svg`.
  - Liste des recettes (FAITE, build-9 découpage + build-10 relookage, testée) : fichier découpé en
    RecipeListScreen.kt / RecipeListTopAppBar.kt / RecipeListSearchAppBar.kt ; en haut loupe + tri +
    menu « ⋮ » (synchroniser, importer) ; lignes RecipeRow avec mots-clés ; coche sur les filtres ;
    bouton « Nouvelle recette » qui rétrécit en « + » au défilement. Maquette : `maquettes/phase3-liste-recettes.svg`.
  - Fiche recette (FAITE, build-11 découpage en 6 fichiers + build-12 relookage, testée) : photo 240 dp
    jusqu'en haut (seul écran sous la barre d'état, réglé dans MainActivity), boutons ronds, barre avec
    le nom au défilement, catégorie en petites capitales, 3 temps en cases, portions discrètes, cases à
    cocher des ingrédients gardées, étapes en pastilles (toucher = étape faite), nutrition en bas, pas de
    crayon (Modifier dans ⋮), barre du bas cachée. Maquettes : `maquettes/phase3-fiche-recette-haut.svg`, `-bas.svg`.
  - Formulaire (FAIT, build-13 découpage en 7 fichiers RecipeForm*.kt, testé ; build-14 relookage, testé) :
    photo en haut + boutons Galerie / Appareil photo, parties titrées (Général, Temps, Ingrédients, Étapes,
    Ustensiles, Nutrition repliée), temps sur une ligne (h / min), étapes en pastilles, croix pour quitter,
    bouton « Enregistrer » écrit. Maquettes : `maquettes/phase3-formulaire-haut.svg`, `phase3-formulaire.svg`, `phase3-formulaire-bas.svg`.
  - Réglages (FAITS, build-15, testés) : liste simple, petits titres de groupe en couleur d'accent, lignes
    fines entre groupes, flèches « › » ; groupes Apparence / Général / Compte / À propos (À propos réunit
    l'ancien Contribution + Sponsoring, aussi utilisé par l'écran Infos avant connexion) ; toute la ligne
    d'un interrupteur est touchable. Composants : `settings/presentation/settings/SettingsComponents.kt`.
    Maquettes : `maquettes/phase3-reglages-haut.svg`, `phase3-reglages-bas.svg`.
  - Connexion (FAITE, build-16, testée) : écran d'accueil avec logo Nextcloud + nom de l'app, « Adresse de
    votre Nextcloud » + phrase d'aide, grand bouton « Se connecter », lien « Se connecter avec identifiant
    et mot de passe » ; attente du navigateur avec icône, titre, barre qui avance, « Rouvrir le navigateur » ;
    connexion manuelle « Pour cloud… », encadré « Conseil : mot de passe d'application ».
    Maquettes : `maquettes/phase3-connexion-accueil.svg`, `phase3-connexion-navigateur.svg`, `phase3-connexion-manuelle.svg`.
    Alignée sur Indiana Notes le 30 décembre 2026 (pas encore testée sur mon téléphone) : une seule façon de se connecter,
    la page du Nextcloud dans le navigateur (l'écran « identifiant et mot de passe » est retiré) ; `https://` seulement
    (ajouté tout seul si on l'oublie, `core/util/StringToHttpsUrlExtension.kt`) et seulement les certificats reconnus par
    Android ; mot de passe d'application chiffré par le téléphone (`core/data/SecretCipher.kt`, celui d'avant est chiffré
    au premier lancement) ; à la déconnexion, l'app demande au serveur de le retirer (`auth/data/remote/AppPasswordRevoker.kt`,
    appelé par `ClearPreferencesUseCase`) ; l'attente du navigateur s'arrête au bout de vingt minutes avec « Réessayer ».
  - Icône de l'app (FAITE, build-17, testée) : tartine « >_ » au trait fin blanc, fond transparent (style
    Arcticons) ; même dessin pour l'icône « à thème » ; écran d'ouverture : tartine sur rond terre cuite.
    Fichiers : `res/drawable/ic_launcher_foreground.xml`, `ic_launcher_background.xml` (transparent),
    PNG `res/mipmap-*` et `ic_launcher-playstore.png`. La version debug garde l'ancienne icône.
    Maquette : `maquettes/icone-tartine.svg`.
  - Vérifications accessibilité (FAITES, build-18, testées) : contrastes bons partout ; la voix du téléphone lit
    le nom des ingrédients (cases), « Étape n » (pastilles) et « Agrandir la photo » ; avec un très grand texte,
    les ronds des étapes grandissent, les noms des couleurs d'accent ne sont plus coupés et, dans le formulaire,
    le nom de chaque temps passe au-dessus des cases (à partir de 1,5× la taille normale).
  - Ménage (FAIT, build-19, testé) : retiré TimeTextField, Headline, Row, Common, AspectRatio, UserStatusDto,
    LocalPreferences et le dessin ic_github_24, qui ne servaient plus.
  - Langues (FAITES, build-20 + build-21, testées) : seulement anglais (textes de base, `res/values`) et français
    (`res/values-fr`) ; les 28 autres langues de l'app d'origine sont retirées (`resourceConfigurations` dans
    app/build.gradle). Choix de la langue dans Réglages → Apparence → « Langue » (Téléphone par défaut / Français /
    English, Android 13 et plus ; c'est le téléphone qui garde le choix) : `settings/presentation/settings/SettingsLanguage.kt`.
    « Étapes » partout (plus « Instructions »). Texte d'exemple du dossier des photos : « .sudosandwich ».
    Maquettes : `maquettes/phase3-langue-ligne.svg`, `phase3-langue-fenetre.svg`.
    Tout nouveau texte doit être ajouté en anglais ET en français.
- Phase 4 (FAITE, build-22/23, testée) — Ranger et version 1.0, les 4 pas d'affilée :
  1. créer `IDEES.md` (idées pour plus tard, dont la calculatrice de courses) et noter ce plan ;
  2. numéro de version « 1.0 » (dans `.github/workflows/release.yml` et `app/build.gradle`) ;
  3. page d'accueil du dépôt (`README.md`) : lien de téléchargement, installation, aperçu ;
  4. mettre tout le travail de la branche `claude/magical-fermi-m5c8t9` dans `main`.
  Ensuite : 7 défauts de présentation du code corrigés pour l'ancienne vérification `ci.yml` (ktlint, lint, tests),
  qui tourne à chaque envoi sur `main`.
- Phase 5 (EN COURS) — Nouvelles fonctions demandées, une à la fois :
  - Image depuis internet (FAITE, build-26, testée) — formulaire : bouton « Chercher une image sur internet » qui ouvre DuckDuckGo images
    avec le nom de la recette ; au retour, l'app lit le presse-papiers et propose « Adresse d'image copiée » →
    « Utiliser » (adresses DuckDuckGo décodées ; « data: » refusées avec un conseil). L'aperçu d'une image du web
    se fait sans les identifiants Nextcloud. Code : `recipe/presentation/components/RecipeFormWebImage.kt`.
    Maquettes : `maquettes/phase5-image-web-formulaire-bouton.svg`, `-navigateur-copier.svg`, `-retour-utiliser.svg`.
  - Accueil et navigation (FAITS, build-28, testés) : cœur « Favori » sur la fiche (message + « Annuler ») ;
    favoris et « récemment consultées » gardés sur le téléphone seulement (`core/data/LocalRecipeLists.kt`) ;
    accueil : catégories avec leur nombre, Favoris, Récemment consultées, Ajoutées récemment, Idée au hasard (« Autre ») ;
    recherche dans nom, mots-clés, catégorie et ingrédients (ingrédients des recettes gardées sur le téléphone),
    sans accents ni majuscules, mots trouvés en couleur (`core/util/SearchText.kt`, `recipe/data/RecipeIngredientsIndex.kt`) ;
    onglet « Mots-clés » à la place de « Catégories » : puces à combiner (`recipe/presentation/keywords/`).
    Maquettes : `maquettes/phase5-accueil-favoris.svg`, `phase5-mots-cles-puces.svg`, `phase5-fiche-favori.svg`.
  - Icône à côté du nom sur l'accueil (FAITE, build-29, testée) : petite tartine « >_ » couleur du texte (noir en clair,
    blanc en sombre), `res/drawable/ic_app_logo.xml`. Maquette : `maquettes/phase5-accueil-icone.svg`.
  - Mode cuisine et minuteurs (FAITS, build-30, testés) : bouton « Mode cuisine » au-dessus des étapes ; toutes les
    étapes en liste, l'étape en cours encadrée et en grand, celles faites cochées, Précédente / Suivante, liste des
    ingrédients à cocher, écran toujours allumé (`recipe/presentation/detail/RecipeDetailCookingMode.kt`) ; boutons
    « Minuteur 20 min » quand une étape parle d'une durée, sur la fiche et en mode cuisine : le minuteur démarre dans
    l'Horloge du téléphone (`recipe/util/StepTimers.kt`, `recipe/presentation/detail/StepTimers.kt`).
    Maquettes : `maquettes/phase5-mode-cuisine-bouton.svg`, `-liste.svg`, `-ingredients.svg`.
  - Liste de courses (FAITE, build-34 + build-35, testée) : 4e onglet « Courses » ; panier en haut de la fiche
    (à côté du cœur) qui ajoute les ingrédients pour les portions choisies, message « Voir » ; en haut de l'onglet,
    une carte par recette (portions − / +, croix pour retirer) ; ingrédients regroupés et additionnés (g/kg, ml/cl/l,
    même unité, nombres), sinon « Levure chimique : 1 sachet + 10 g » sur une ligne, sans détail par recette ; case
    alignée sur la 1re ligne ; « Dans le panier » ; ⋮ « Vider la liste ». Liste gardée sur le téléphone seulement.
    « Envoyer vers Nextcloud Tâches » (CalDAV, tâches VTODO, détail par recette dans la description) : choix de la
    liste ou nouvelle liste « Courses », « Sans les articles du panier », message « Ouvrir ».
    Code : `shopping/` (ShoppingListBuilder, ShoppingListStore, NextcloudTasksClient, ShoppingListScreen/Dialogs).
    Maquettes : `maquettes/phase5-courses-fiche-ajouter.svg`, `-liste.svg`, `-envoyer.svg`, `-envoye.svg`, `-vide.svg`.
- Renommage en « Harry Popote » (EN COURS, ticket n° 10) :
  - Fait (demande n° 11, v1.0.57, pas encore testée sur mon téléphone) : nom, signature, identifiant, dossier des photos par défaut
    « .harrypopote », nom envoyé à Nextcloud Tâches, fichier publié `HarryPopote.apk` ; icône « chaudron à cicatrice »
    à la place de la tartine (`ic_launcher_foreground.xml`, `ic_app_logo.xml`, PNG `res/mipmap-*`,
    `branding/arcticons/harry_popote.svg`). Depuis le 31 décembre 2026, trait encre sur fond violet `#C77DFF`
    (guide du kit, § 2), fabriquée par `outils/icones.py` du kit. Le code garde ses dossiers `de.lukasneugebauer.nextcloudcookbook`, le lien
    de recette `nccookbook`, la clé et son alias. La version debug garde l'ancienne icône.
    Maquettes : `maquettes/harry-popote-icone.svg`, `-accueil-clair.svg`, `-accueil-sombre.svg`, `-a-propos.svg`.
  - Fait aussi : dépôt renommé en `harry-popote` le 24 décembre 2026, puis adresses corrigées
    (`settings/util/SettingsConstants.kt`, `README.md`, ce fichier).
  - Reste à faire de mon côté : renommer le dossier `.sudosandwich` en `.harrypopote` sur mon Nextcloud ; installer
    Harry Popote (nouvelle app pour Android : se reconnecter, refaire favoris, liste de courses et apparence), puis
    désinstaller Sudo Sandwich.
  - Autres dépôts, à faire dans leurs propres conversations : `trait-d-union` (`sources.json` : nom, dépôt,
    dessin, paquet ; README) et `kit-graphisme-app` (README, guide de style, `BRANCHER-LE-KIT.md`, maquettes d'exemple).
- Kit graphisme (sous-module `kit-graphisme-app/`, dépôt https://github.com/auborddulit/kit-graphisme-app) :
  son `GUIDE-DE-STYLE.md` fait foi. Ne jamais modifier le dépôt du kit d'ici : noter dans la demande de fusion
  ce qui manque ou ne va pas. Textes du kit : `io.github.auborddulit.kit.base.R` (importé `as KitR`).
  - Étape 1 (FAITE, demande n° 1, build-39/40) : sous-module branché (`settings.gradle`, `submodules: true`
    dans les deux workflows), couleurs du kit via `KitTheme` (l'app remet sa typographie et ses formes,
    `core/presentation/ui/theme/Theme.kt`), section Apparence du kit dans Réglages, anciens choix convertis
    (`settings/util/AppearanceMigration.kt` : terre cuite → cuivre, olive → vert, ardoise → bleu, prune → prune,
    moutarde → ocre). Depuis le 31 décembre 2026, le kit a six nouveaux accents (palette « Conflent ») : cuivre → abricot,
    vert → sapin, bleu → gentiane, prune → grenat, ocre → genêt, sarcelle → torrent.
  - Étape 2 (FAITE, demande n° 2, build-41, testée) : accueil avec `EnTeteAccueil` (tartine, « Sudo » + « Sandwich »,
    ⚙) ; écrans secondaires et onglets avec `EnTeteSecondaire` (flèche, titre, actions ; le kit n'a pas d'en-tête
    d'onglet sans flèche) ; `BoutonFlottant` « Recette » sur la liste (ne rétrécit plus) ; menus ⋮ avec
    `kit_plus_d_options`, jamais Réglages ni À propos, « Supprimer » en dernier ; écran « Réglages » (`kit_reglages`).
    Barres spéciales gardées : fiche recette (sur la photo), mode cuisine, photo agrandie, recherche, écran de départ.
  - Étape 3 (FAITE, demande n° 5, v1.0.47, testée) : tutoiement de tous les textes français et du README ;
    signature « Sudo, fais-moi un sandwich. » / « Sudo, make me a sandwich. » (`app_signature`) sous le titre du README.
  - Étape 4 (FAITE, demande n° 6, v1.0.49, testée) : écran « À propos » du kit, version B (avec Confidentialité,
    Signaler un problème, Soutenir Lukas Neugebauer) : `settings/presentation/about/` ; les Réglages n'ont plus
    qu'une ligne « À propos › » et `PiedDeVersion` ; l'écran de départ ouvre le même écran (ancien InfoScreen retiré).
    Maquettes : `maquettes/kit-a-propos-haut.svg`, `kit-a-propos-bas.svg`, `kit-reglages-a-propos.svg`.
  - Étape 5 (FAITE, demande n° 8, v1.0.53, testée) : plus aucun toast, bandeaux Material 3 (le kit n'en a pas) :
    « 8 ingrédients copiés » sur la fiche (Android 12 et moins seulement), « Aucun navigateur trouvé… » dans le
    formulaire, enregistrement raté « La recette n'a pas été enregistrée : … » + « Réessayer » (relance l'enregistrement).
    Maquettes : `maquettes/kit-bandeau-ingredients-copies.svg`, `kit-bandeau-pas-de-navigateur.svg`, `kit-bandeau-enregistrement-reessayer.svg`.
  - Sous-module mis à jour (demande n° 9) : kit sur eac2185 (fichiers de fabrication du kit en Groovy, fabrication commune).
  - Passage au nouveau kit (ticket n° 14, EN COURS), en trois étapes, avec un essai sur mon téléphone après chacune :
    1. connexion du kit (`kit-nextcloud`, guide § 10) — FAITE, demande n° 17, v1.0.68, testée : écran de connexion,
       section « Compte » en tête des Réglages, « Se déconnecter » avec confirmation, carte « Se reconnecter » sur l'accueil
       quand le serveur refuse (401). Le compte vit dans `core/data/AccountSession.kt` (pilote et coffre du kit) ; celui des
       versions d'avant est repris une fois par `core/data/LegacyAccount.kt`, sans se reconnecter. La clé du téléphone
       `harrypopote_account` ne doit jamais changer de nom. Les certificats installés à la main sur le téléphone sont
       acceptés (décision du 30 décembre 2026). L'app Cookbook du serveur ne s'annonce que depuis fin 2025 : pour une
       plus ancienne, l'app demande sa version. Remplace les anciens écrans `auth/presentation/browser`, `auth/data/api`,
       `SecretCipher.kt`, `AppPasswordRevoker.kt` cités plus haut.
    2. fabrication commune (`gradle/commun/app.gradle` du kit) — FAITE : version, signature, contrôle des traductions,
       journal `CHANGELOG.md` (en français et en anglais, à compléter à chaque changement visible ; sa première partie
       sert de notes de version). Sans la vraie clé, l'APK est l'app d'essai « ….harrypopote.dev », à côté de la vraie.
    3. écrans communs — codés, PAS ENCORE TESTÉS sur mon téléphone : À propos (avec confidentialité et « Signaler un
       problème », ajoutés au kit), Quoi de neuf (`WhatsNewScreen.kt`, lit `CHANGELOG.md`), langue, bandeaux
       (`montrer`, `BandeauHote`), écrans vides et erreurs (`AbstractErrorScreen.kt`), panneau des ingrédients du mode
       cuisine, catégories du formulaire. Pas dans le kit : les pastilles à choix multiple (mots-clés), gardées telles quelles.

## Project Overview

Nextcloud Cookbook Android client is a Kotlin-based Android app using Jetpack Compose for UI. The app provides a mobile interface for the Nextcloud Cookbook server app, allowing users to manage and view recipes.

## Development Commands

### Build
- `./gradlew build` - Build the entire project
- `./gradlew assembleDebug` - Build debug APK
- `./gradlew assembleRelease` - Build release APK

### Testing
- `./gradlew test` - Run unit tests (lifecycle task, all variants)
- `./gradlew connectedAndroidTest` - Run instrumented tests
- `./gradlew testFullDebugUnitTest` - Run debug unit tests for the `full` flavor (use `testGooglePlayDebugUnitTest` for `googlePlay`)

`test` and `connectedAndroidTest` are lifecycle tasks and reject `--tests`. To run a single class or
pattern, use a concrete test task:
`./gradlew testFullDebugUnitTest --tests '*MyClassUnitTest*'`

### Code Quality
- `./gradlew ktlintCheck` - Check Kotlin code style
- `./gradlew ktlintFormat` - Format Kotlin code
- `./gradlew lint` - Run Android lint checks

### Clean
- `./gradlew clean` - Clean build artifacts

## Architecture

The app follows Clean Architecture principles with three main layers:

### Presentation Layer (`presentation/`)
- **ViewModels**: Handle UI state and business logic
- **Screens**: Jetpack Compose UI components
- **Components**: Reusable UI components in `core/presentation/components/`

### Domain Layer (`domain/`)
- **Models**: Data models representing business entities
- **Repositories**: Interface definitions for data access
- **Use Cases**: Business logic operations
- **State**: UI state data classes

### Data Layer (`data/`)
- **DTOs**: Data transfer objects for API communication
- **Remote**: Network API definitions and interceptors
- **Repository Implementations**: Concrete repository implementations

### Key Modules
- **Auth**: Authentication and login functionality
- **Recipe**: Core recipe management (CRUD operations, formatting, yield calculation)
- **Category**: Recipe categorization
- **Core**: Shared utilities, preferences, and base components
- **Settings**: App configuration and library information

## Technology Stack

- **UI Framework**: Jetpack Compose with Material 3
- **Navigation**: Compose Destinations
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Image Loading**: Coil
- **Data Storage**: DataStore (Preferences)
- **State Management**: Store5 library
- **Build Flavors**: `full` (F-Droid/GitHub) and `googlePlay`

## Code Style

- Uses ktlint for Kotlin code formatting
- Follow existing patterns in the codebase
- Use Hilt for dependency injection
- Prefer Jetpack Compose over XML layouts
- Use sealed classes for state management

## Testing Strategy

- Unit tests in `app/src/test/` for business logic
- Instrumented tests in `app/src/androidTest/` for UI and integration
- Screenshot testing with Fastlane Screengrab
- Test classes follow naming pattern: `*UnitTest.kt` and `*Test.kt`

## Important Files

- `app/build.gradle` - Main build configuration with dependencies
- `build.gradle` - Project-level build configuration with version definitions
- `app/src/main/AndroidManifest.xml` - App permissions and components
- `app/lint.xml` - Lint configuration
- `fastlane/` - Build lanes and screenshot automation (store publishing removed)