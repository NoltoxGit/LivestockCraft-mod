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
> **Alpha précoce.** La première lignée bovine est jouable jusqu'à 100 %, tandis que les autres
> lignées et rendements sont encore en développement. Attendez-vous à des changements entre les
> versions et sauvegardez vos mondes.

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
- ⚔️ **Sauvage et fier** : un adulte sauvage charge celui qui le frappe. Les veaux et les bovins
  apprivoisés s'enfuient.
- 🌾 **Apprivoisé avec du blé** : un blé le rend passif et lance sa domestication à 5 %.
- 🍼 **Élevage sur plusieurs générations** : deux bovins au même taux donnent un veau d'un
  palier (5 %) au-dessus. Les aurochs sauvages se reproduisent avec des graines de blé, les
  apprivoisés avec du blé. Les veaux jouent ensemble.
- 🌙 **Vit au rythme du jour et de la nuit** : broute (l'herbe devient de la terre), soulève des
  particules en courant et dort la nuit, les yeux fermés, avec des « Z » et sa respiration.
  Le nourrir le réveille.
- 🥩 **Butin** : cuir, bœuf et, rarement, une **corne de bovin**.
- 🤠 **Rodéo** : montez un adulte domestiqué avec une corde de rodéo et appuyez sur la touche de
  déplacement affichée pour garder l'accroche. Plus son taux est bas, plus il est sauvage.
  Chaque bovin garde son meilleur temps.

**Objets :**

| Objet | Utilisation |
| ----- | ----------- |
| 📘 Passeport bovin | Clic droit sur un bovin pour le voir en 3D, avec sa race, son taux de domestication, son âge et son record de rodéo |
| 🎁 Sachet d'excellence | Aliment de reproduction qui permet de sélectionner la lignée à viande tempérée. Menu créatif uniquement |
| 📯 Corne de bovin | Butin rare des bovins adultes |
| 🪢 Corde de rodéo | Clic droit sur un bovin adulte domestiqué pour lancer un rodéo. Menu créatif seulement pour l'instant |
| ⚙️ Hachoir | Bloc 3D qui hache le bœuf coriace un par un en steak haché ; compatible entonnoirs et comparateurs. Menu créatif seulement pour l'instant |
| 🥩 Viande de bœuf coriace | Viande lente à manger et peu nourrissante (crue ou cuite) transformable au hachoir. Menu créatif seulement pour l'instant |
| 🍔 Steak haché | Viande à vitesse normale (cru ou cuit) obtenue en hachant la viande coriace |
| ✨ Bœuf d'excellence | Viande supérieure (crue ou cuite) ; cuite, elle nourrit comme un steak, se mange plus vite et donne une brève Régénération. Menu créatif seulement pour l'instant |

## 🧬 Fonctionnement de la domestication

```mermaid
flowchart LR
    W["🐂 Aurochs sauvage<br/>0 %"] -- "🌾 blé" --> T["Apprivoisé<br/>5 %"]
    T -- "🍼 reproduction" --> C1["Veau<br/>10 %"]
    C1 -- "🍼 reproduction" --> C2["Veau<br/>15 %"]
    C2 -. "... +5 % à chaque naissance" .-> B["🐄 Race finale<br/>100 %"]
```

1. **L'apprivoisement** rend un aurochs sauvage passif et lui donne son apparence apprivoisée.
2. **La reproduction** de deux bovins au **même taux** donne un veau un palier plus haut.
3. **Les stades** : quand le taux franchit un seuil, l'animal change de modèle et de texture,
   un peu plus proche de la race finale à chaque fois. Les stades des bovins commencent à 0 %, 5 %, 25 %, 50 %, 75 % et 100 %.

### Lignées bovines tempérées

Avec les réglages par défaut, deux aurochs apprivoisés à 20 % de domestication donnent un veau
Bos taurus à 25 %. La lignée du veau est fixée à la naissance lorsqu'il atteint le stade Bos taurus.
Seuls les deux aliments qui ont déclenché la reproduction comptent. Donnez un sachet d'excellence
à chacun des deux parents pour obtenir la lignée à viande. Deux portions de blé, ou un sachet et une
portion de blé, donnent la lignée laitière. Elle est aussi choisie par défaut en l'absence d'aliment
enregistré.

| Lignée | 50 % | 75 % | 100 % |
| ------ | ---- | ---- | ----- |
| À viande | Aberdeenshire Hummlies | Angus Doddie | Black Angus |
| Laitière | Pie noir | Holstein | Prim'Holstein |

Le passeport bovin affiche la lignée au stade Bos taurus, où les deux lignées ont la même
apparence. Une fois la lignée fixée, les bovins se reproduisent avec du blé et la transmettent si
les deux parents partagent la même. Les races à viande des anciens mondes sont conservées. Les
anciens Bos taurus sans lignée enregistrée rejoignent la lignée laitière.

## 🗺️ Feuille de route

- [x] Aurochs sauvage et apprivoisé, avec veaux, animations et sons
- [x] Taux de domestication hérité à chaque naissance, jusqu'à 100 %
- [x] Passeport bovin, apparition naturelle, écran de configuration en jeu
- [x] Une nouvelle apparence à chaque stade, jusqu'à la race finale (première lignée : Aurochs → Bos taurus → Aberdeenshire Hummlies → Angus Doddie → Black Angus)
- [x] Lignées tempérées à viande et laitière choisies d'après les aliments qui déclenchent la reproduction
- [ ] Aurochs des climats chauds et froids selon le biome
- [ ] Lait de qualité, à traite infinie avec un temps de recharge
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
| [NeoForge](https://neoforged.net/) | Requis | 21.1.267 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Requis | 4.9.4 |

### Fabric

| Mod | Statut | Version minimale |
| --- | ------ | ---------------- |
| [Fabric Loader](https://fabricmc.net/use/) | Requis | 0.20.1 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | Requis | 0.116.18+1.21.1 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Requis | 4.9.4 |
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
| Steps gained per birth | `1` | Nombre de paliers de 5 % gagnés par un veau par rapport à ses parents |
| Bovine spawn rate | `1.0` | Fréquence d'apparition des bovins par rapport aux vaches vanilla (`0` = jamais) |
| Fewer vanilla cows | `false` | Divise par deux l'apparition des vaches vanilla là où apparaissent les bovins |
| Rodeo mini-game | `true` | Permet de monter les bovins adultes domestiqués avec une corde de rodéo |
| Rodeo difficulty | `1.0` | Multiplicateur de vitesse du rodéo et de perte d'accroche, de `0.25` (plus facile) à `4.0` (plus dur) |
| Milking cooldown | `60` s | Pas encore utilisé : la traite arrive dans une prochaine version |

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
