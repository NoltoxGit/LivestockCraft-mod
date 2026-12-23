<div align="center">

<img src="src/main/resources/assets/icon.png" alt="Logo de LivestockCraft" width="128">

# LivestockCraft

**Apprivoisez des ancêtres sauvages, élevez-les sur des générations et voyez-les devenir les animaux de ferme que l'on connaît.**

<a href="README.md">🇬🇧 English</a> •
<b>🇫🇷 Français</b>

[![neoforge](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg)](#neoforge)
[![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)](#fabric)
[![geckolib](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/requires/geckolib_vector.svg)](https://modrinth.com/mod/geckolib)

[![Minecraft 1.21.1](docs/badges/minecraft.svg)](#-installation)
[![java21](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/built-with/java21_vector.svg)](#-compiler-depuis-les-sources)
[![OpenSSF Best Practices](docs/badges/openssf.svg)](https://www.bestpractices.dev/projects/17433)

[![changelog](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/changelog_vector.svg)](CHANGELOG.md)
[![discord](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg)](https://discord.gg/TtQK9rnwv3)

[![Release](https://img.shields.io/github/v/release/NoltoxGit/LivestockCraft-mod?include_prereleases&sort=date&style=plastic&label=release&logo=github)](https://github.com/NoltoxGit/LivestockCraft-mod/releases)
[![build](https://img.shields.io/github/actions/workflow/status/NoltoxGit/LivestockCraft-mod/build.yml?branch=main&style=plastic&label=build&logo=githubactions&logoColor=white)](https://github.com/NoltoxGit/LivestockCraft-mod/actions/workflows/build.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/NoltoxGit/LivestockCraft-mod/codeql.yml?branch=main&style=plastic&label=CodeQL&logo=github)](https://github.com/NoltoxGit/LivestockCraft-mod/actions/workflows/codeql.yml)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/NoltoxGit/LivestockCraft-mod?style=plastic&label=OpenSSF%20Scorecard)](https://scorecard.dev/viewer/?uri=github.com/NoltoxGit/LivestockCraft-mod)

</div>

> [!WARNING]
> **Bêta.** Les lignées tempérées, froides et chaudes atteignent toutes 100 %.
> Attendez-vous à des changements entre les versions et sauvegardez
> vos mondes.

## 🐂 Présentation

LivestockCraft est un mod Minecraft sur l'élevage et la domestication. Des ancêtres sauvages,
comme l'**aurochs**, parcourent le monde. Apprivoisez-les, faites-les se reproduire sur
plusieurs générations : à chaque stade de domestication, l'animal change de modèle et de
texture, jusqu'à devenir l'animal domestique que l'on connaît, la vache.

Le mod reste proche du vanilla : les animaux se comportent comme leurs cousins vanilla,
l'élevage reste simple et **compatible avec les fermes et l'automatisation**, et les valeurs
importantes sont configurables par les joueurs et les créateurs de modpacks. Les animaux sont
modélisés dans [Blockbench](https://www.blockbench.net/) et animés avec
[GeckoLib](https://github.com/bernie-g/geckolib).

## ✨ Fonctionnalités

**L'aurochs**, l'ancêtre sauvage des bovins :

- 🌍 **Apparaît à côté des vaches vanilla**, à une fréquence configurable.
- **Lignée chaude** : les aurochs bossus apparaissent dans les savanes, jungles, marais, mangroves,
  déserts et badlands. Les Sindhi rouges, Sahiwal et Zébus laitiers australiens adultes donnent du lait de zébu.
- ❄️ **Lignée froide** : dans les biomes enneigés et montagneux, les bovins apparaissent en aurochs
  laineux, marchent sur la neige poudreuse comme les chèvres et transmettent leur climat à leurs veaux.
  Les races froides à viande ont un pelage : tondez-le avec n'importe quelles cisailles pour obtenir
  1 à 3 laines marron. Il repousse quand elles broutent.
- ⚔️ **Sauvage et fier** : en Normal ou Difficile, un adulte sauvage charge celui qui le frappe. En Facile
  ou Paisible, comme les veaux et les bovins apprivoisés, il s'enfuit.
- 🌾 **Apprivoisé avec du blé** : un blé le rend passif et lance sa domestication à 5 %.
- 🍼 **Élevage sur plusieurs générations** : par défaut, deux bovins apprivoisés au même taux
  donnent un veau qui gagne cinq points de pourcentage, jusqu'à 100 %. Les aurochs sauvages se
  reproduisent avec des graines de blé, les apprivoisés avec du blé. Les veaux jouent ensemble.
- 🥛 **Traite** : utilisez un seau vide sur une Pie noir, une Holstein ou une Prim'Holstein adulte
  pour récolter du lait. Les vaches mixtes froides (Vosgienne, Ferrandaise, Montbéliarde) donnent du
  lait d'alpage. Chaque vache a son propre délai de traite.
- 🌙 **Vit au rythme du jour et de la nuit** : broute (l'herbe devient de la terre), soulève des
  particules en courant et dort la nuit, les yeux fermés, avec des « Z » et sa respiration.
  Les bovins cessent de se pousser dès que l'un d'eux dort. Nourrir un bovin endormi le réveille.
- 🥩 **Butin** : cuir et viande selon la race : bœuf pour les Aurochs et les Bos taurus, bœuf d'excellence pour les races
  à viande, bœuf coriace pour les races laitières. Les races à cornes donnent rarement une **corne de bovin**.
- 🤠 **Rodéo** : montez un adulte domestiqué avec une corde de rodéo et appuyez sur la touche
  affichée pour garder l'accroche. Les touches par défaut sont **D**, **F**, **J**, **K** et **Espace**.
  Vous pouvez les modifier dans la catégorie **LivestockCraft** des réglages de touches de Minecraft.
  Plus le taux de domestication est bas, plus le rodéo est difficile. Chaque bovin garde son meilleur temps.
- 🏆 **Progrès** : du premier aurochs apprivoisé aux six races finales, avec des défis (tenir 30 secondes en rodéo)
  et quelques progrès plus loufoques.
- 🎨 **Apparence des races** : les veaux Pie noir, Holstein et Prim'Holstein disposent de nouveaux
  modèles et textures. Les accessoires des Pie noir adultes sont remontés d'un pixel. L'œuf d'apparition
  d'aurochs sauvage et le hachoir ont de nouvelles icônes d'inventaire.

**Le coq doré**, l'ancêtre sauvage des poulets :

- 🐔 **Apparaît à côté des poulets vanilla** dans les biomes tempérés. Il fuit quand on le frappe.
- 🌾 **S'apprivoise et se reproduit avec des graines** : toute la nourriture du poulet vanilla.
  L'apprivoisement le fait partir de 5 %, et chaque naissance ajoute cinq points par défaut.
- 🧬 **Une seule lignée** : apparence du coq doré apprivoisé à 25 %, Brahma à 50 %, Dorking à 75 % et
  Sussex à 100 %.
- 🐓 **Poules et coqs** : le sexe est aléatoire à la naissance et change l'apparence. Seules les poules
  pondent. Deux poulets au même taux peuvent toujours se reproduire.
- 🥚 **Une meilleure ponte à chaque stade** : un œuf toutes les 10 à 15 minutes pour un coq doré, 7 à 12
  pour une Brahma, 5 à 10 pour une Dorking et 3 à 5 pour une Sussex. Ce sont des œufs vanilla : lancés, ils
  donnent un poulet vanilla.
- 🌅 **Les coqs chantent à l'aube**, un seul à la fois : un coq se tait si un autre a déjà chanté à moins
  de 16 blocs. Des notes de musique s'élèvent au-dessus de celui qui chante.
- 🌙 Les poulets picorent, planent, dorment la nuit et cherchent un abri quand il pleut. Ils donnent la
  même viande et les mêmes plumes que les poulets vanilla.

**Objets :**

| Objet | Utilisation |
| ----- | ----------- |
| 📘 Passeport du bétail | Clic droit sur un bovin ou un poulet pour le voir en 3D, avec sa race, son taux de domestication et son âge, plus le record de rodéo d'un bovin ou le sexe d'un poulet |
| 🎁 Sachet d'excellence | Réduit le temps de croissance restant de tout veau d'environ 25 %, contre environ 10 % pour le blé. Sert aussi à sélectionner la lignée à viande tempérée. Menu créatif uniquement |
| 📯 Corne de bovin | Butin très rare des bovins adultes à cornes. À l'usage, la corne joue un son au hasard parmi deux, avec 7 secondes de recharge comme la corne de chèvre vanilla |
| 🪢 Corde de rodéo | Clic droit sur un bovin adulte domestiqué pour lancer un rodéo. Menu créatif seulement pour l'instant |
| ⚙️ Hachoir | Bloc 3D qui transforme chaque morceau de bœuf coriace en steak haché. Compatible avec les entonnoirs, les tuyaux des autres mods et les comparateurs. Menu créatif seulement pour l'instant |
| 🥩 Viande de bœuf coriace crue | Viande lente à manger et peu nourrissante. Le hachoir transforme la viande coriace crue ou cuite en steak haché. Donnée par les races laitières |
| 🍔 Steak haché | Viande à vitesse normale (cru ou cuit) obtenue en hachant la viande coriace |
| ✨ Bœuf d'excellence | Viande supérieure (crue ou cuite). Cuite, elle nourrit comme un steak, se mange plus vite et donne une brève Régénération. Donnée par les races à viande |
| 🥛 Seau de lait de zébu | Lait des races laitières chaudes dès 50 % de domestication. Compatible avec les bidons et les distributeurs |
| 🥛 Seau de lait d'alpage | Lait des vaches mixtes froides. Se boit comme le lait vanilla et compte comme du lait pour les autres mods (tag `c:buckets/milk`) |
| 🪣 Cruche de lait | Bloc qui stocke jusqu'à 8 seaux d'un même lait. Versez avec un seau de lait, puisez avec un seau vide. Les comparateurs lisent son remplissage. Menu créatif seulement pour l'instant |
| 🐮 Couronne de fleurs, Licol en cuir, Licol à nez plat, Anneau nasal, Cloche à vache, Couverture pour bovin | Accessoires cosmétiques communs pour les bovins adultes apprivoisés. Vendus uniquement par le marchand ambulant, pour 5 émeraudes |
| 🎀 Flot de concours, Écharpe tricolore, Écharpe en V | Accessoires cosmétiques rares pour les bovins adultes apprivoisés. Vendus uniquement par le marchand ambulant, pour 20 émeraudes |

## 🧬 Fonctionnement de la domestication

```mermaid
flowchart LR
    W["Aurochs sauvage<br/>0 %"] -- "Blé" --> T["Aurochs apprivoisé<br/>5 %"]
    T -- "Élevage sur plusieurs générations" --> B["Bos taurus<br/>25 %"]
    B --> C["Première race de la lignée<br/>50 %"]
    C --> D["Deuxième race de la lignée<br/>75 %"]
    D --> E["Race finale de la lignée<br/>100 %"]
```

1. **L'apprivoisement** rend un aurochs sauvage passif et lui donne son apparence apprivoisée.
2. **La reproduction** de deux bovins apprivoisés au **même taux** donne par défaut un veau qui
   gagne cinq points de pourcentage.
3. **Les stades** : quand le taux franchit un seuil, l'animal change de modèle et de texture,
   un peu plus proche de la race finale à chaque fois. Les stades des bovins commencent à 0 %, 5 %, 25 %, 50 %, 75 % et 100 %.

### Lignées bovines tempérées

Avec les réglages par défaut, deux aurochs apprivoisés à 20 % de domestication donnent un veau
Bos taurus à 25 %. La lignée du veau est fixée à la naissance lorsqu'il atteint le stade Bos taurus.
Seuls les deux aliments qui ont déclenché la reproduction comptent. Donnez un sachet d'excellence
à chacun des deux parents pour obtenir la lignée à viande. Deux portions de blé, ou un sachet et une
portion de blé, donnent la lignée laitière. Elle est aussi choisie par défaut en l'absence d'aliment
enregistré.

Le passeport du bétail affiche la lignée au stade Bos taurus, où les deux lignées ont la même
apparence. Une fois la lignée fixée, les bovins se reproduisent avec du blé et la transmettent si
les deux parents partagent la même. Les races à viande des anciens mondes sont conservées. Les
anciens Bos taurus sans lignée enregistrée rejoignent la lignée laitière.

### Plan des lignées bovines

Bos taurus à 25 % est la base commune à toutes les lignées. Le climat et le type de production
déterminent les races prévues pour les paliers suivants.

| Climat | Lignée | 50 % | 75 % | 100 % |
| ------ | ------ | ---- | ---- | ----- |
| Tempéré | À viande | Aberdeenshire Hummlies | Angus Doddie | Black Angus |
| Tempéré | Laitière | Pie noir | Prim'Holstein | Holstein |
| Froid | À viande | Highland | Galloway | Shorthorn |
| Froid | Laitière | Vosgienne (mixte) | Ferrandaise | Montbéliarde (mixte) |
| Chaud | À viande | Watusi | Afrikaner | N’Dama |
| Chaud | Laitière | Sindhi rouge | Sahiwal | Zébu laitier australien (AMZ) |

Le schéma de progression d'origine appelle le palier à viande tempéré de 50 % « Buchan Humlie ».
Dans le jeu, ce palier s'appelle « Aberdeenshire Hummlies ». Dans la lignée laitière actuellement
jouable, Holstein est à 75 % et Prim'Holstein à 100 %.

## 🗺️ Feuille de route

- [x] Aurochs sauvage et apprivoisé, avec veaux, animations et sons
- [x] Taux de domestication hérité à chaque naissance, jusqu'à 100 %
- [x] Passeport du bétail, apparition naturelle, écran de configuration en jeu
- [x] Une nouvelle apparence à chaque stade, jusqu'à la race finale (première lignée : Aurochs → Bos taurus → Aberdeenshire Hummlies → Angus Doddie → Black Angus)
- [x] Lignées tempérées à viande et laitière choisies d'après les aliments qui déclenchent la reproduction
- [x] Traite des trois races laitières tempérées
- [x] Lignées bovines froides dans les biomes enneigés et montagneux
- [x] Lignées bovines des climats chauds et lait de zébu
- [ ] Lait de qualité, à traite infinie avec un temps de recharge
- [x] Poulets tempérés, du coq doré à la Sussex
- [ ] D'autres animaux

Idées et retours sont les bienvenus sur [Discord](https://discord.gg/TtQK9rnwv3).

## 📦 Installation

| Minecraft | Loaders | Java |
| --------- | ------- | ---- |
| 1.21.1 | NeoForge, Fabric | 21 |

Téléchargez le jar de votre loader dans les [releases](https://github.com/NoltoxGit/LivestockCraft-mod/releases)
et installez-le avec les mods ci-dessous. Le jeu refuse de démarrer avec une erreur claire si un
mod requis est absent ou trop ancien.

### NeoForge

| Mod | Statut | Version minimale |
| --- | ------ | ---------------- |
| [NeoForge](https://neoforged.net/) | Requis | 21.1.150 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Requis | 4.8 |

### Fabric

| Mod | Statut | Version minimale |
| --- | ------ | ---------------- |
| [Fabric Loader](https://fabricmc.net/use/) | Requis | 0.17.0 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | Requis | 0.116.4+1.21.1 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Requis | 4.8 |
| [Mod Menu](https://modrinth.com/mod/modmenu) | Optionnel (liste des mods et écran de configuration) | toutes |

> [!NOTE]
> GeckoLib doit être en version **4.x** : GeckoLib 5 n'est pas pris en charge. Les versions alpha
> jusqu'à `v26.48.1-alpha` n'en avaient pas encore besoin.

## ⚙️ Configuration

Les réglages sont dans `config/livestockcraft.toml`, écrit au premier lancement avec un
commentaire pour chaque option. Ils se modifient aussi en jeu, depuis la liste des mods (Mod Menu
sur Fabric). Les changements s'appliquent après un redémarrage du jeu.

| Option | Défaut | Rôle |
| ------ | ------ | ---- |
| Steps gained per birth | `1` | Nombre de paliers de 5 % gagnés par un veau ou un poussin par rapport à ses parents |
| Bovine spawn rate | `1.0` | Fréquence d'apparition des bovins par rapport aux vaches vanilla (`0` = jamais) |
| Fewer vanilla cows | `false` | Divise par deux l'apparition des vaches vanilla là où apparaissent les bovins |
| Rodeo mini-game | `true` | Permet de monter les bovins adultes domestiqués avec une corde de rodéo |
| Rodeo difficulty | `1.0` | Multiplicateur de vitesse du rodéo et de perte d'accroche, de `0.25` (plus facile) à `4.0` (plus dur) |
| Délai de traite | `60` s | Temps à attendre avant de traire à nouveau la même vache laitière |
| Fréquence des poulets | `1.0` | Fréquence d'apparition des coqs dorés par rapport aux poulets vanilla (`0` = jamais) |
| Moins de poulets vanilla | `false` | Divise par deux l'apparition des poulets vanilla là où apparaissent les coqs dorés |
| Minutes par œuf | `10-15`, `7-12`, `5-10`, `3-5` | Temps entre deux œufs, pour chaque race de poulet |

## 🛠️ Compiler depuis les sources

```bash
./gradlew build                        # compile tous les loaders
./gradlew :1.21.1-fabric:runClient     # client de développement Fabric
./gradlew :1.21.1-neoforge:runClient   # client de développement NeoForge
```

Les jars sont générés dans `versions/1.21.1-<loader>/build/libs/`.

Le projet utilise [Stonecutter](https://stonecutter.kikugie.dev/) : une seule arborescence
de sources dans `src/main/java`, le code propre à chaque loader étant isolé dans
`platform/{fabric,neoforge}`. Les métadonnées du mod (`fabric.mod.json`, `neoforge.mods.toml`)
sont générées à la compilation à partir de `stonecutter.properties.toml` et du bloc
`platform { dependencies { ... } }` de chaque `build.<loader>.gradle.kts`. N'écrivez pas ces
fichiers à la main.

Les modèles, animations et textures suivent le processus Blockbench vers GeckoLib décrit dans
[docs/geckolib-workflow.fr.md](docs/geckolib-workflow.fr.md). Pour créer des cosmétiques, voir
[docs/bovine-accessories.fr.md](docs/bovine-accessories.fr.md).

## 🔖 Versions et publications

LivestockCraft utilise le [CalVer](https://calver.org/) `YY.0W.MINOR`, basé sur la semaine ISO :
`26.48.0` est la première version de la semaine 48 de 2026, `26.48.1` la suivante dans la même
semaine. Les pré-versions se terminent par `-alpha` ou `-beta`. Les changements sont listés dans
[CHANGELOG.md](CHANGELOG.md).

<details>
<summary><b>Publier une version (mainteneurs)</b></summary>

<br>

Les versions sont créées depuis GitHub : **Actions > release > Run workflow**, puis choisir un
canal (`alpha`, `beta` ou `release`). Le workflow calcule la version, met à jour
`stonecutter.properties.toml` et `CHANGELOG.md`, compile les deux loaders, tague le commit,
crée la release GitHub avec les jars et, si c'est activé, publie sur Modrinth et CurseForge.
Cochez **dry-run** pour vérifier la version et les notes sans rien publier.

La branche `main` n'accepte que des pull requests ; le workflow pousse donc le commit et le tag
de release avec une deploy key : une deploy key avec accès en écriture, dont la clé privée est
le secret `RELEASE_DEPLOY_KEY` de l'environnement `release` (limité à `main`), avec
**Deploy keys** dans la liste de contournement du ruleset de `main`.

La publication sur Modrinth et CurseForge nécessite ces paramètres du dépôt
(**Settings > Secrets and variables > Actions**) :

| Nom | Type | Valeur |
| --- | ---- | ------ |
| `PUB_MODS_ENABLE` | Variable | `true` |
| `PUB_MODRINTH_PROJECT_ID` | Variable | ID du projet Modrinth |
| `PUB_CURSEFORGE_PROJECT_ID` | Variable | ID du projet CurseForge |
| `PUB_MODRINTH_TOKEN` | Secret | Jeton d'accès personnel Modrinth |
| `PUB_CURSEFORGE_TOKEN` | Secret | Jeton d'API CurseForge |

</details>

## 🤝 Contribuer

Questions, idées et retours sont les bienvenus sur [Discord](https://discord.gg/TtQK9rnwv3).

Les contributions sont les bienvenues : voir [CONTRIBUTING.md](CONTRIBUTING.md) (en anglais)
pour l'installation, les vérifications (`./gradlew check`) et le format des commits. Chaque
participant suit le [Code de conduite](CODE_OF_CONDUCT.md). Signalez les failles de sécurité
en privé, comme décrit dans [SECURITY.md](SECURITY.md).

## 📄 Licence

[MIT](LICENSE). La configuration de compilation est basée sur
[rotgruengelb/stonecutter-mod-template](https://github.com/rotgruengelb/stonecutter-mod-template).
