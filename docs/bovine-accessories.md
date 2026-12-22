# Creating bovine accessories

<b>🇬🇧 English</b> •
<a href="bovine-accessories.fr.md">🇫🇷 Français</a>

Accessories are cosmetic items worn by tamed adult bovines. Each one is a small
[Blockbench](https://www.blockbench.net/) model that follows the animal's animations, so you
never have to animate it.

For the Blockbench and GeckoLib setup, read the [GeckoLib asset workflow](geckolib-workflow.md) first.

## Slots

A bovine has two slots. Pick one, then put your cubes in its bone.

| Slot | Bone to put cubes in | Existing example |
| ---- | -------------------- | ---------------- |
| Head | `head` | `flower_crown` |
| Body | `body` | `tricolor_sash` |

The examples live in `src/main/resources/assets/livestockcraft/geo/accessory/bovine/`.

## Files

All paths are under `src/main/resources/assets/livestockcraft/`:

| File | Content | Size |
| ---- | ------- | ---- |
| `geo/accessory/bovine/<model>.geo.json` | The 3D model | |
| `textures/accessory/bovine/<texture>.png` | The texture painted on the model | Same as in Blockbench, e.g. 32x32 or 64x64 |
| `textures/item/accessory/bovine/<item>.png` | The inventory icon | 16x16 |
| `versions/datagen/.../models/item/<item>.json` | Generated item model (via `runDatagen`) | |

Use lowercase `snake_case` names. The model and its texture usually share the item's name.

## Make the model in Blockbench

The easiest way to get the skeleton right is to start from the cow itself.

1. In Blockbench, install the **GeckoLib Animation Utils** plugin (*File > Plugins*, search "GeckoLib").
2. Copy `geo/entity/bovine/aurochs_tame.geo.json`, name the copy `<model>.geo.json` and open it in Blockbench.
   Convert the project to the **GeckoLib Animated Model** format, object type **Entity**.
   To see the cow while you work, also load `textures/entity/bovine/aurochs_tame.png`.
3. Add your cubes inside the bone of your slot (see the table above), around the body part.
   Give them a small **Inflate** value (the examples use 0.35 to 0.6) so they don't flicker
   through the cow's skin.
4. Delete all the cow's cubes, then the bones you don't use. Always keep the `bovine` root bone.
5. Set the texture size, create a new texture and paint your cubes.
6. In the Blockbench project settings, set the model identifier so that the exported file contains
   `"identifier": "geometry.livestockcraft.<model>"`.
7. Export the model to `geo/accessory/bovine/<model>.geo.json` and the texture to
   `textures/accessory/bovine/<texture>.png`.

### Rules

- **Don't rename, move or rotate bones.** The game copies the cow's animated pose onto your bones
  by name. The `body` bone keeps its 90° rotation.
- **Keep the parents.** Each bone stays under the same parent as in the cow model. Don't add new bones.
- **Only use `head` and `body`.** Never put cubes on `tail`, the ears or the legs: they can end
  up misplaced on some breeds.
- **No animation file.** Export only the model and the texture. Walking, grazing, sleeping, rodeo
  and head movements work on their own.
- **One model fits every breed.** In game, each accessory cube follows the nearest cow cube: it moves
  and stretches like that cube does on the breed wearing it (e.g. the deeper chest of the Black Angus).
  So keep your cubes against the cow's body: a cube far from every cow cube does not adapt. A rotated
  cube moves but does not stretch.
- **Coats are handled.** On a breed with fur (Highland, woolly aurochs...), an accessory goes over every
  cube of the same body part that it touches: an inflated coat around the skin, or a tuft on the head.
  A new breed needs no code for this: model its coat as cubes around the skin. The
  `AccessoryFitTest` unit test checks every adult breed against every accessory.

## Add it to the mod

This example adds a straw hat in the head slot.

1. **Item**, in `src/main/java/fr/noltox/livestockcraft/registry/ModItems.java`:

   ```java
   /** Head accessory for tamed adult bovines. */
   public static final Supplier<Item> STRAW_HAT = LivestockCraft.xplat().register(
       BuiltInRegistries.ITEM, "straw_hat",
       () -> new BovineAccessoryItem(AccessorySlot.HEAD, "straw_hat", new Item.Properties().stacksTo(1))
   );
   ```

   Add `output.accept(STRAW_HAT.get());` to the creative tab in the same file. If the model and the
   texture have different names, pass both: `AccessorySlot.HEAD, "hat", "straw_hat"`.
   Add `ModItems.STRAW_HAT` to `COMMON` or `RARE` in `ModTrades`, so the wandering trader sells it.

2. **Tag**, which decides the slot that accepts the item. In `addTags` of
   `src/main/java/fr/noltox/livestockcraft/platform/fabric/datagen/FabricDataGeneratorEntrypoint.java`:

   ```java
   getOrCreateTagBuilder(ModTags.BOVINE_HEAD_ACCESSORIES).add(ModItems.STRAW_HAT.get());
   ```

   The other tag is `BOVINE_BODY_ACCESSORIES`. Then run
   `./gradlew :1.21.1-fabric:runDatagen` and commit the generated files.

3. **Icon**: draw `textures/item/accessory/bovine/straw_hat.png`, register `flatItem(generator, ModItems.STRAW_HAT.get(), "accessory/bovine/straw_hat")` in `Models.generateItemModels` inside `FabricDataGeneratorEntrypoint`, and re-run `./gradlew :1.21.1-fabric:runDatagen` to generate `models/item/straw_hat.json`.

4. **Name**: add `item.livestockcraft.straw_hat` to **both** `lang/en_us.json` and `lang/fr_fr.json`.

## Check it

1. Run `./gradlew check`. The tests report a wrong identifier, a bone that doesn't match the cow,
   an unused item texture or a missing translation.
2. Start the game (`./gradlew :1.21.1-fabric:runClient` or `:1.21.1-neoforge:runClient`).
3. Get the item with `/give @s livestockcraft:straw_hat`, tame an adult bovine with wheat and
   right-click it with the item. Sneak and right-click to open its inventory.
4. Check it on several breeds (use the spawn eggs of the creative tab), including Black Angus, while the animal walks, grazes and sleeps.

Only items registered as `BovineAccessoryItem` are drawn on the animal. Another item added to a tag
by a datapack can be equipped, but stays invisible.
