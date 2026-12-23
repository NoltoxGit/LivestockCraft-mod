<div align="center">

<img src="src/main/resources/assets/icon.png" alt="LivestockCraft logo" width="128">

# LivestockCraft

**Tame wild ancestors, breed them over generations, and watch them become the farm animals we know.**

<b>🇬🇧 English</b> •
<a href="README.fr.md">🇫🇷 Français</a>

[![neoforge](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg)](#neoforge)
[![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)](#fabric)
[![geckolib](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/requires/geckolib_vector.svg)](https://modrinth.com/mod/geckolib)

[![Minecraft 1.21.1](docs/badges/minecraft.svg)](#-installation)
[![java21](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/built-with/java21_vector.svg)](#-building-from-source)
[![OpenSSF Best Practices](docs/badges/openssf.svg)](https://www.bestpractices.dev/projects/17433)

[![changelog](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/changelog_vector.svg)](CHANGELOG.md)
[![discord](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg)](https://discord.gg/TtQK9rnwv3)

[![Release](https://img.shields.io/github/v/release/NoltoxGit/LivestockCraft-mod?include_prereleases&sort=date&style=plastic&label=release&logo=github)](https://github.com/NoltoxGit/LivestockCraft-mod/releases)
[![build](https://img.shields.io/github/actions/workflow/status/NoltoxGit/LivestockCraft-mod/build.yml?branch=main&style=plastic&label=build&logo=githubactions&logoColor=white)](https://github.com/NoltoxGit/LivestockCraft-mod/actions/workflows/build.yml)
[![CodeQL](https://img.shields.io/github/actions/workflow/status/NoltoxGit/LivestockCraft-mod/codeql.yml?branch=main&style=plastic&label=CodeQL&logo=github)](https://github.com/NoltoxGit/LivestockCraft-mod/actions/workflows/codeql.yml)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/NoltoxGit/LivestockCraft-mod?style=plastic&label=OpenSSF%20Scorecard)](https://scorecard.dev/viewer/?uri=github.com/NoltoxGit/LivestockCraft-mod)

</div>

> [!WARNING]
> **Beta.** Temperate, cold and warm lines all reach 100%.
> Expect changes between versions and keep backups of your worlds.

## 🐂 About

LivestockCraft is a Minecraft mod about breeding and domestication. Wild ancestors, such as
the **aurochs**, roam the world. Tame them, breed them over several generations, and each
domestication stage gives the animal a new model and texture, until it becomes the domestic
animal we know: the cow.

The mod stays close to vanilla: animals behave like their vanilla cousins, breeding stays
simple and **farm and automation friendly**, and the values that matter are configurable for
players and modpack makers. Animals are modelled in [Blockbench](https://www.blockbench.net/)
and animated with [GeckoLib](https://github.com/bernie-g/geckolib).

## ✨ Features

**The aurochs**, the wild ancestor of cattle:

- 🌍 **Spawns next to vanilla cows**, at a configurable rate.
- **Warm line**: humped aurochs spawn in savannas, jungles, swamps, mangrove swamps, deserts and
  badlands. Adult Red Sindhi, Sahiwal and Australian Milking Zebu cows give Zebu Milk.
- ❄️ **Cold line**: in snowy and mountain biomes, bovines spawn as woolly aurochs, walk on powder snow
  like goats and pass their climate on to their calves. Cold beef breeds grow a coat: shear it with
  any shears for 1 to 3 brown wool. It grows back when they graze.
- ⚔️ **Wild and proud**: on Normal or Hard, a wild adult charges whoever hurts it. On Easy or Peaceful,
  and for calves and tamed bovines, it flees instead.
- 🌾 **Tamed with wheat**: one wheat makes it passive and starts its domestication at 5%.
- 🍼 **Breeding across generations**: by default, two tamed bovines at the same rate have a calf
  five percentage points above them, up to 100%.
  Wild aurochs breed with wheat seeds, tamed ones with wheat. Calves play together.
- 🥛 **Milking** works on adult Pie Noir, Holstein and Prim'Holstein cows, and on the mixed cold cows
  (Vosgienne, Ferrandaise, Montbéliarde), which give Alpine Milk. Use an empty bucket to collect milk, then wait for the cow's milking cooldown to expire before milking her again.
- 🌙 **Lives a day-night cycle**: grazes (turning grass into dirt), kicks up particles when running,
  and sleeps at night with closed eyes, rising "Z"s and breathing sounds. Bovines stop pushing each
  other when either is asleep. Feeding wakes a sleeping bovine.
- 🥩 **Drops** leather and meat that depends on the breed: beef from Aurochs and Bos taurus, prime beef from beef breeds,
  tough beef from dairy breeds. Horned breeds rarely drop a **bovine horn**.
- 🤠 **Rodeo**: ride a domesticated adult with a bull rope and press the key shown to keep your grip.
  The defaults are **D**, **F**, **J**, **K** and **Space**. You can rebind them in the **LivestockCraft**
  category under **Options → Controls → Key Binds**. The lower its rate, the wilder the ride. Each
  bovine keeps its best time.
- 🏆 **Advancements** lead from the first tamed aurochs to the six final breeds, with challenges (hold on for 30 seconds
  in a rodeo) and a few sillier ones.
- 🎨 **Breed-specific visuals** include updated models and textures for Pie Noir, Holstein and
  Prim'Holstein calves. Fitted accessories sit one pixel higher on Pie Noir adults. The wild aurochs
  spawn egg and the meat grinder have updated inventory icons.

**The Red Junglefowl**, the wild ancestor of chickens:

- 🐔 **Spawns next to vanilla chickens** in temperate biomes. It flees when hurt.
- 🌾 **Tamed and bred with seeds**: any food of the vanilla chicken. Taming starts it at 5%, and each
  birth adds five percentage points by default.
- 🧬 **One line of breeds**: tamed Red Junglefowl look at 25%, Brahma at 50%, Dorking at 75% and Sussex
  at 100%.
- 🐓 **Hens and roosters**: the sex is random at birth and changes the look. Only hens lay eggs. Any two
  chickens at the same rate can breed.
- 🥚 **Better layers at each stage**: an egg every 10 to 15 minutes for a Red Junglefowl, 7 to 12 for a
  Brahma, 5 to 10 for a Dorking and 3 to 5 for a Sussex. They are vanilla eggs: a thrown one hatches a
  vanilla chicken.
- 🌅 **Roosters crow at dawn**, one at a time: a rooster stays silent if another one within 16 blocks
  already crowed. Music notes rise above the one that crows.
- 🌙 Chickens peck at the ground, glide down, sleep at night and look for shelter from the rain. They drop
  the same meat and feathers as vanilla ones.

**Items:**

| Item | Use |
| ---- | --- |
| 📘 Livestock Passport | Right-click a bovine or a chicken to see it in 3D with its breed, domestication rate and age, plus the rodeo record of a bovine or the sex of a chicken |
| 🎁 Excellence Pouch | Cuts any calf's remaining growth time by about 25%, compared with about 10% for wheat. Also used to select the temperate beef line. Creative menu only |
| 📯 Bovine Horn | Very rare drop from adult horned bovines. Use it to play one of two calls at random, with a 7-second cooldown like the vanilla goat horn |
| 🪢 Bull Rope | Right-click a domesticated adult bovine to start a rodeo. Creative menu only for now |
| ⚙️ Meat Grinder | 3D block that grinds tough beef one by one into beef patties. Compatible with hoppers, item pipes from other mods and comparators. Creative menu only for now |
| ⚡ Electric Meat Grinder | Redstone-powered meat grinder that works like a hopper: throw tough beef on top (or feed it with a hopper), and it grinds twice as fast, then pushes the patties out of its front face into a container or onto the ground. The blade turns while it is powered and hurts anything standing on it (1 heart per second). Craft it from a meat grinder, a piston, redstone and iron |
| 🥩 Raw Tough Beef | Slow-eating, low-hunger beef. Raw or cooked tough beef can be ground into patties. Dropped by dairy breeds |
| 🍔 Beef Patty | Standard-speed beef (raw or cooked) made by grinding tough beef |
| ✨ Prime Beef | High-grade beef (raw or cooked). Cooked prime beef matches steak nutrition, eats faster, and grants brief Regeneration. Dropped by beef breeds |
| 🥛 Zebu Milk Bucket | Milk of warm dairy cows from 50% domestication. Compatible with milk cans and dispensers |
| 🥛 Alpine Milk Bucket | Milk of the mixed cold cows. Drinks like vanilla milk and counts as milk for other mods (`c:buckets/milk` tag) |
| 🪣 Milk Can | Block that stores up to 8 buckets of one kind of milk. Pour with a milk bucket, draw with an empty bucket. Comparators read how full it is. Creative menu only for now |
| 🐮 Flower Crown, Leather Cattle Halter, Flat Nose Cattle Halter, Bull Ring, Cowbell, Cattle Blanket | Common cosmetic accessories for tamed adult bovines. Only sold by the wandering trader, for 5 emeralds |
| 🎀 Award Rosette, Tricolor Sash, Neck Sash | Rare cosmetic accessories for tamed adult bovines. Only sold by the wandering trader, for 20 emeralds |

## 🧬 How domestication works

```mermaid
flowchart LR
    W["Wild aurochs<br/>0%"] -- "Wheat" --> T["Tamed aurochs<br/>5%"]
    T -- "Breed across generations" --> B["Bos taurus<br/>25%"]
    B --> C["First breed in the line<br/>50%"]
    C --> D["Second breed in the line<br/>75%"]
    D --> E["Final breed in the line<br/>100%"]
```

1. **Taming** makes a wild aurochs passive and gives it its tamed look.
2. **Breeding** two tamed bovines at the **same rate** gives a calf one step higher by default.
3. **Stages**: when the rate crosses a stage threshold, the animal gets a new model and texture,
   closer to the final breed each time. Bovine stages start at 0%, 5%, 25%, 50%, 75%, and 100%.

### Temperate cattle lines

With the default settings, two tamed aurochs at 20% domestication produce a Bos taurus calf at 25%.
The calf's line is set at birth when it first reaches the Bos taurus stage. Only the food that put each
parent into love mode counts. Give one Excellence Pouch to each parent for the beef line. Two wheat
or a pouch and wheat give the dairy line. Dairy is also the default when there is no recorded feed.

The Livestock Passport shows the line while both paths still look like Bos taurus. After selection,
bovines breed with wheat and pass on their line when both parents are from the same line. Older
saves keep their existing beef breeds. Older Bos taurus with no saved line join the dairy line.

### Cattle lineage plan

Bos taurus at 25% is the common base of every line. The planned breeds at each later threshold
depend on climate and the type of production.

| Climate | Line | 50% | 75% | 100% |
| ------- | ---- | --- | --- | ---- |
| Temperate | Beef | Aberdeenshire Hummlies | Angus Doddie | Black Angus |
| Temperate | Dairy | Pie Noir | Prim'Holstein | Holstein |
| Cold | Beef | Highland | Galloway | Shorthorn |
| Cold | Dairy | Vosgienne (dual-purpose) | Ferrandaise | Montbéliarde (dual-purpose) |
| Warm | Beef | Watusi | Afrikaner | N'Dama |
| Warm | Dairy | Red Sindhi | Sahiwal | Australian Milking Zebu (AMZ) |

The original progression diagram labels the 50% temperate beef stage Buchan Humlie. The game
calls this stage Aberdeenshire Hummlies. In the current playable dairy line, Holstein is at 75%
and Prim'Holstein is at 100%.

## 🗺️ Roadmap

- [x] Wild and tamed aurochs, with calves, animations and sounds
- [x] Domestication rate inherited at each birth, up to 100%
- [x] Livestock Passport, natural spawns, in-game config screen
- [x] A new look at every stage, up to the final breed (first path: Aurochs → Bos taurus → Aberdeenshire Hummlies → Angus Doddie → Black Angus)
- [x] Temperate beef and dairy lines selected by the parents' breeding feed
- [x] Milking for the three temperate dairy breeds
- [x] Cold cattle lines in snowy and mountain biomes
- [x] Warm cattle lines and Zebu Milk
- [ ] Quality Milk, an infinite milk with a cooldown
- [x] Temperate chickens, from the Red Junglefowl to the Sussex
- [ ] More animals

Ideas and feedback are welcome on [Discord](https://discord.gg/TtQK9rnwv3).

## 📦 Installation

| Minecraft | Loaders | Java |
| --------- | ------- | ---- |
| 1.21.1 | NeoForge, Fabric | 21 |

Download the jar for your loader from the [releases](https://github.com/NoltoxGit/LivestockCraft-mod/releases),
and install it with the mods below. The game refuses to start with a clear error if a required
mod is missing or too old.

### NeoForge

| Mod | Status | Minimum version |
| --- | ------ | --------------- |
| [NeoForge](https://neoforged.net/) | Required | 21.1.150 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Required | 4.8 |

### Fabric

| Mod | Status | Minimum version |
| --- | ------ | --------------- |
| [Fabric Loader](https://fabricmc.net/use/) | Required | 0.17.0 |
| [Fabric API](https://modrinth.com/mod/fabric-api) | Required | 0.116.4+1.21.1 |
| [GeckoLib](https://modrinth.com/mod/geckolib) 4.x | Required | 4.8 |
| [Mod Menu](https://modrinth.com/mod/modmenu) | Optional (mod list and config screen) | any |

> [!NOTE]
> GeckoLib must be a **4.x** version: GeckoLib 5 is not supported. Alpha builds up to
> `v26.48.1-alpha` did not need it yet.

## ⚙️ Configuration

Settings live in `config/livestockcraft.toml`, written with a comment for each option on the
first launch. They can also be changed in game, from the mod list (Mod Menu on Fabric).
Changes apply after restarting the game.

| Option | Default | What it does |
| ------ | ------- | ------------ |
| Steps gained per birth | `1` | How many 5% steps a calf or a chick gains over its parents |
| Bovine spawn rate | `1.0` | How often bovines spawn compared to vanilla cows (`0` = never) |
| Fewer vanilla cows | `false` | Halves vanilla cow spawns where bovines spawn |
| Rodeo mini-game | `true` | Lets players ride domesticated adult bovines with a bull rope |
| Rodeo difficulty | `1.0` | Multiplier on rodeo speed and grip loss, from `0.25` (easier) to `4.0` (harder) |
| Milking cooldown | `60` s | Time before the same dairy cow can be milked again |
| Chicken spawn rate | `1.0` | How often Red Junglefowl spawn compared to vanilla chickens (`0` = never) |
| Fewer vanilla chickens | `false` | Halves vanilla chicken spawns where Red Junglefowl spawn |
| Minutes per egg | `10-15`, `7-12`, `5-10`, `3-5` | Time between two eggs, for each chicken breed |

## 🛠️ Building from source

```bash
./gradlew build                        # build every loader
./gradlew :1.21.1-fabric:runClient     # Fabric dev client
./gradlew :1.21.1-neoforge:runClient   # NeoForge dev client
```

Jars end up in `versions/1.21.1-<loader>/build/libs/`.

The project uses [Stonecutter](https://stonecutter.kikugie.dev/): a single source tree
in `src/main/java`, with loader-specific code isolated in `platform/{fabric,neoforge}`.
Mod metadata (`fabric.mod.json`, `neoforge.mods.toml`) is generated at build time from
`stonecutter.properties.toml` and the `platform { dependencies { ... } }` block of each
`build.<loader>.gradle.kts`. Don't write these files by hand.

Models, animations and textures follow the Blockbench to GeckoLib workflow described in
[docs/geckolib-workflow.md](docs/geckolib-workflow.md). To make cosmetics, see
[docs/bovine-accessories.md](docs/bovine-accessories.md).

## 🔖 Versioning and releases

LivestockCraft uses [CalVer](https://calver.org/) `YY.0W.MINOR`, based on the ISO week:
`26.48.0` is the first release of week 48 of 2026, `26.48.1` the next one in the same
week. Pre-releases end with `-alpha` or `-beta`. Changes are listed in [CHANGELOG.md](CHANGELOG.md).

<details>
<summary><b>Making a release (maintainers)</b></summary>

<br>

Releases are created from GitHub: **Actions > release > Run workflow**, pick a channel
(`alpha`, `beta` or `release`). The workflow computes the version, updates
`stonecutter.properties.toml` and `CHANGELOG.md`, builds both loaders, tags the commit,
creates the GitHub release with the jars and, when enabled, publishes to Modrinth and
CurseForge. Tick **dry-run** to check the version and notes without publishing anything.

The `main` branch only accepts pull requests, so the workflow pushes the release commit and
tag with a deploy key: a write-access deploy key whose private key is the `RELEASE_DEPLOY_KEY`
secret of the `release` environment (limited to `main`), with **Deploy keys** in the bypass list
of the `main` ruleset.

Publishing to Modrinth and CurseForge needs these repository settings
(**Settings > Secrets and variables > Actions**):

| Name | Type | Value |
| ---- | ---- | ----- |
| `PUB_MODS_ENABLE` | Variable | `true` |
| `PUB_MODRINTH_PROJECT_ID` | Variable | Modrinth project ID |
| `PUB_CURSEFORGE_PROJECT_ID` | Variable | CurseForge project ID |
| `PUB_MODRINTH_TOKEN` | Secret | Modrinth personal access token |
| `PUB_CURSEFORGE_TOKEN` | Secret | CurseForge API token |

</details>

## 🤝 Contributing

Questions, ideas and feedback are welcome on [Discord](https://discord.gg/TtQK9rnwv3).

Contributions are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md) for the setup, the checks
(`./gradlew check`) and the commit format. Everyone taking part follows the
[Code of Conduct](CODE_OF_CONDUCT.md). Report security issues privately, as described in
[SECURITY.md](SECURITY.md).

## 📄 License

[MIT](LICENSE). The build setup is based on
[rotgruengelb/stonecutter-mod-template](https://github.com/rotgruengelb/stonecutter-mod-template).
