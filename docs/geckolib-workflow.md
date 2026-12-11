# GeckoLib asset workflow

LivestockCraft animals are modelled in [Blockbench](https://www.blockbench.net/) and
rendered with [GeckoLib](https://github.com/bernie-g/geckolib) 4.x (Minecraft 1.21.1).

## Folders

All paths are under `src/main/resources/assets/livestockcraft/`:

| Folder | Content | File name |
| ------ | ------- | --------- |
| `geo/entity/` | Models | `<name>.geo.json`, `<name>_baby.geo.json` for a calf |
| `animations/entity/` | Shared animations | `bovine_adult.animation.json` (adults), `bovine_baby.animation.json` (calves) |
| `textures/entity/` | Textures | `<name>.png`, `<name>_eyes_full_closed.png` |

Use the same lowercase `snake_case` name for the model and its textures, e.g. `aurochs.geo.json`,
`aurochs.png` and `aurochs_eyes_full_closed.png`.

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
   - the model (`.geo.json`) into `geo/entity/`
   - the texture (`.png`, from the texture's context menu) into `textures/entity/`
   - the animations (`.animation.json`, from the *Animate* tab) into `animations/entity/`, only
     when you change the shared `bovine_adult` or `bovine_baby` file
5. Run the dev client (`./gradlew :1.21.1-fabric:runClient` or
   `:1.21.1-neoforge:runClient`) and check the entity in game.

## Domestication stages

Each domestication stage of a tamed bovine can have its own adult and calf looks. `BovineModel` picks them from
the synced stage. `BovineDomestication` defines the thresholds at 0%, 5%, 25%, 50%, 75%, and 100%.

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

With the default inheritance, two tamed parents at 20% have a Bos taurus calf at 25%, two Bos
taurus parents at 45% have an Aberdeenshire Hummlies calf at 50%, two Aberdeenshire Hummlies
parents at 70% have an Angus Doddie calf at 75%, and two Angus Doddie parents at 95% have a
Black Angus calf at 100%.
Each bovine look uses its own `_eyes_full_closed.png` texture while its eyes are closed.

To add another breed, export its adult and calf geometry and textures under its breed ID, then add
one line for each look to the stage lists in `BovineModel`. The animations need no change.

`bovine_adult.animation.json` has `misc.idle`, `misc.eat`, `move.walk`, `move.run`, `misc.sleep_start`,
`misc.sleep_loop`, `misc.sleep_stop`, `misc.rodeo` (bucking under a rider) and `attack.strike` (only wild adults
charge). `bovine_baby.animation.json` has the same animations except `misc.rodeo` and `attack.strike`: calves are
never ridden and never charge.
The `head` bone also follows the look direction in code.

## Bovine accessories

Cosmetic accessories for tamed adult bovines live under:

- `geo/accessory/bovine/<model>.geo.json` (`"format_version": "1.12.0"`)
- `textures/accessory/bovine/<texture>.png`

`BovineAccessoryLayer` copies bone rotations, positions and scales from the animated bovine model
onto the accessory model before rendering, by bone name. Give the model the identifier
`geometry.livestockcraft.<model>`, the `bovine` root bone, and only bones of the adult skeleton under the same
parent (`head`, `body`, `tail`, `leg_left`, `leg_right`, `leg_front_right`, `leg_front_left`). Use the
pivots of `aurochs_tame`: the layer moves each bone onto the pivot of the breed it is worn by, so
accessories follow walking, grazing, sleeping, rodeo and head-look animations. A unit test checks
the identifier and the bones. Accessories need no animation file of their own.

## Notes

- Commits that only add or change assets use the 🎨 emoji and must **not** use
  `[ci skip]`: assets are packaged in the jar.
- Empty folders are kept in git with a `.gitkeep` file, which is excluded from the jar.
