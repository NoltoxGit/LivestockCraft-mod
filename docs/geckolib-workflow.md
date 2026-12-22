# GeckoLib asset workflow

<b>🇬🇧 English</b> •
<a href="geckolib-workflow.fr.md">🇫🇷 Français</a>

LivestockCraft animals are modelled in [Blockbench](https://www.blockbench.net/) and
rendered with [GeckoLib](https://github.com/bernie-g/geckolib) 4.x (Minecraft 1.21.1).

## Folders

All paths are under `src/main/resources/assets/livestockcraft/`:

| Folder | Content | File name |
| ------ | ------- | --------- |
| `geo/entity/bovine/` | Models | `<name>.geo.json`, `<name>_baby.geo.json` for a calf |
| `animations/entity/bovine/` | Shared animations | `bovine_adult.animation.json` (adults), `bovine_baby.animation.json` (calves) |
| `textures/entity/bovine/` | Textures | `<name>.png`, and the eyelids of each one in `eyelids.json` |

Use the same lowercase `snake_case` name for the model and its texture, e.g. `aurochs.geo.json` and
`aurochs.png`. No closed-eye PNG is needed: `eyelids.json` lists the pixels to repaint and their color.

The two animation files are the single source of truth for bovine animations: every adult model
uses `bovine_adult.animation.json`, every calf model `bovine_baby.animation.json`. Edit them only to add
or change an animation, never per breed.

Every model must follow the same skeleton, checked by unit tests:

- identifier `geometry.livestockcraft.<name>`
- one root bone named `bovine`, the parent of `body`, `head` and the four legs
- every bone the shared animation file animates: `body`, `tail`, `head`, `left_ear`, `right_ear`,
  `leg_front_left`, `leg_front_right`, `leg_left` and `leg_right`

Set the identifier and the root bone name in the Blockbench project itself, or the next export
brings the old names back.

## From Blockbench to the mod

1. In Blockbench, install the **GeckoLib Animation Utils** plugin
   (*File > Plugins*, search "GeckoLib").
2. Create the model with *File > New > GeckoLib Animated Model*, object type **Entity**.
   Keep the texture size used by the model (e.g. 64x64).
3. Name bones clearly (`head`, `body`, `leg_front_left`...): renderers and animations
   reference bones by name.
4. Export with the GeckoLib plugin's export actions:
   - the model (`.geo.json`) into `geo/entity/bovine/`
   - the texture (`.png`, from the texture's context menu) into `textures/entity/bovine/`
   - the animations (`.animation.json`, from the *Animate* tab) into `animations/entity/bovine/`, only
     when you change the shared `bovine_adult` or `bovine_baby` file
5. Run the dev client (`./gradlew :1.21.1-fabric:runClient` or
   `:1.21.1-neoforge:runClient`) and check the entity in game.

## Domestication stages

Each domestication stage of a tamed bovine can have its own adult and calf looks. `BovineModel` picks them from
the synced stage and breed path. `BovineDomestication` defines the thresholds at 0%, 5%, 25%, 50%, 75%, and 100%.

| Look | Model and texture |
| ---- | ----------------- |
| Aurochs calf (wild, or tamed at stage 0 or 1) | `aurochs_baby` |
| Wild adult | `aurochs` |
| Tamed adult, stage 0 or 1 | `aurochs_tame` |
| Bos taurus adult, stage 2 | `bos_taurus` |
| Bos taurus calf, stage 2 | `bos_taurus_baby` |
| Aberdeenshire Hummlies adult, stage 3 | `aberdeenshire_hummlies` |
| Aberdeenshire Hummlies calf, stage 3 | `aberdeenshire_hummlies_baby` |
| Angus Doddie adult, stage 4 | `angus_doddie` |
| Angus Doddie calf, stage 4 | `angus_doddie_baby` |
| Black Angus adult, stage 5 | `black_angus` |
| Black Angus calf, stage 5 | `black_angus_baby` |
| Pie Noir adult and calf, stage 3 | `black_pie`, `black_pie_baby` |
| Holstein adult and calf, stage 4 | `holstein`, `holstein_baby` |
| Prim'Holstein adult and calf, stage 5 | `prim_holstein`, `prim_holstein_baby` |

With the default inheritance, two tamed parents at 20% have a Bos taurus calf at 25%. Its breed path
is assigned at that birth, and the paths get distinct models from stage 3 onward.
[Temperate cattle lines](../README.md#temperate-cattle-lines) describes the feeding rules.
While its eyes are closed, each look is repainted with its entry of `eyelids.json`.

To add another breed, export its adult and calf geometry and textures under its breed ID, then add
each look to the stage lists for its path in `BovineModel`. The animations need no change.

`bovine_adult.animation.json` has `misc.idle`, `misc.eat`, `move.walk`, `move.run`, `misc.sleep_start`,
`misc.sleep_loop`, `misc.sleep_stop`, `misc.rodeo` (bucking under a rider) and `attack.strike` (only wild adults
charge). `bovine_baby.animation.json` has the same animations except `misc.rodeo` and `attack.strike`: calves are
never ridden and never charge.
The `head` bone also follows the look direction in code.

## Chickens

Every species has its own folder in `geo/entity/`, `animations/entity/` and `textures/entity/`, and a root bone
with the name of that folder. Chickens use `chicken/` and follow the rules above, with these differences:

- `ChickenDomestication` lists one skin per stage, at 0%, 25%, 50%, 75% and 100%.
- `<name>.png` is the hen and `<name>_rooster.png` the rooster, on the same `<name>.geo.json` model.
- Chicks use the `_baby` suffix and look the same for both sexes.
- `chicken_adult.animation.json` also has `misc.pecking` and `misc.crow`. The wings flap in code while falling.

## Bovine accessories

Cosmetic accessories have their own guide: [Creating bovine accessories](bovine-accessories.md).

## Notes

- Commits that only add or change assets use the 🎨 emoji and must **not** use
  `[ci skip]`: assets are packaged in the jar.
- Empty folders are kept in git with a `.gitkeep` file, which is excluded from the jar.
