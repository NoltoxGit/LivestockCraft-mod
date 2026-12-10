# GeckoLib asset workflow

LivestockCraft animals are modelled in [Blockbench](https://www.blockbench.net/) and
rendered with [GeckoLib](https://github.com/bernie-g/geckolib) 4.x (Minecraft 1.21.1).

## Folders

All paths are under `src/main/resources/assets/livestockcraft/`:

| Folder | Content | File name |
| ------ | ------- | --------- |
| `geo/` | Models | `<name>.geo.json` |
| `animations/` | Animations | `<name>.animation.json` |
| `textures/entity/` | Textures | `<name>.png`, `<name>_eyes_full_closed.png` |

Use the same lowercase `snake_case` name for the three files of one model,
e.g. `aurochs.geo.json`, `aurochs.animation.json`, `aurochs.png`.

## From Blockbench to the mod

1. In Blockbench, install the **GeckoLib Animation Utils** plugin
   (*File > Plugins*, search "GeckoLib").
2. Create the model with *File > New > GeckoLib Animated Model*, object type **Entity**.
   Keep the texture size used by the model (e.g. 64x64).
3. Name bones clearly (`head`, `body`, `leg_front_left`...): renderers and animations
   reference bones by name.
4. Export with the GeckoLib plugin's export actions:
   - the model (`.geo.json`) into `geo/`
   - the animations (`.animation.json`, from the *Animate* tab) into `animations/`
   - the texture (`.png`, from the texture's context menu) into `textures/entity/`
5. Run the dev client (`./gradlew :1.21.1-fabric:runClient` or
   `:1.21.1-neoforge:runClient`) and check the entity in game.

## Domestication stages

Each domestication stage of a tamed bovine can have its own adult and calf looks. `BovineModel` picks them from
the synced stage. `BovineDomestication` defines the thresholds at 0%, 5%, 25%, 50%, 75%, and 100%.

| Look | Model and texture | Animations |
| ---- | ----------------- | ---------- |
| Aurochs calf | `aurochs_baby` | `aurochs_baby` |
| Wild adult | `aurochs` | `aurochs` |
| Tamed adult, stage 0 or 1 | `aurochs_tame` | `aurochs` |
| Bos taurus adult, stage 2 | `bos_taurus` | `bos_taurus` |
| Bos taurus calf, stage 2 | `bos_taurus_baby` | `aurochs_baby` |
| Aberdeenshire Hummlies adult, stage 3 | `aberdeenshire_hummlies` | `aurochs` |
| Aberdeenshire Hummlies calf, stage 3 | `aberdeenshire_hummlies_baby` | `aurochs_baby` |
| Angus Doddie adult, stage 4 | `angus_doddie` | `aurochs` |
| Angus Doddie calf, stage 4 | `angus_doddie_baby` | `aurochs_baby` |
| Black Angus adult, stage 5 | `black_angus` | `aurochs` |
| Black Angus calf, stage 5 | `black_angus_baby` | `aurochs_baby` |

With the default inheritance, two tamed parents at 20% have a Bos taurus calf at 25%, two Bos
taurus parents at 45% have an Aberdeenshire Hummlies calf at 50%, two Aberdeenshire Hummlies
parents at 70% have an Angus Doddie calf at 75%, and two Angus Doddie parents at 95% have a
Black Angus calf at 100%.
Each bovine look uses its own `_eyes_full_closed.png` texture while its eyes are closed.

To add another breed, export its adult and calf geometry and textures under its breed ID. Export
animations when its bones require different tracks, and wire both looks in `BovineModel`.

Every adult model needs a `head` bone (it follows the look direction) and these animations:
`misc.idle`, `misc.eat`, `move.walk`, `move.run`, `misc.sleep_start`, `misc.sleep_loop` and
`misc.sleep_stop`. The wild adult also needs `attack.strike`: only wild bovines charge.

## Notes

- Commits that only add or change assets use the 🎨 emoji and must **not** use
  `[ci skip]`: assets are packaged in the jar.
- Empty folders are kept in git with a `.gitkeep` file, which is excluded from the jar.
