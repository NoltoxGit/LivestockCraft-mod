# Créer des accessoires pour bovins

<a href="bovine-accessories.md">🇬🇧 English</a> •
<b>🇫🇷 Français</b>

Les accessoires sont des items cosmétiques portés par les bovins adultes apprivoisés. Chacun est un
petit modèle [Blockbench](https://www.blockbench.net/) qui suit les animations de l'animal : vous
n'avez jamais besoin de l'animer.

Pour la mise en place de Blockbench et GeckoLib, lisez d'abord le
[workflow des assets GeckoLib](geckolib-workflow.fr.md).

## Slots

Un bovin possède deux slots. Choisissez-en un, puis placez vos cubes dans son bone.

| Slot | Bone où placer les cubes | Exemple existant |
| ---- | ------------------------ | ---------------- |
| Tête | `head` | `flower_crown` |
| Corps | `body` | `tricolor_sash` |

Les exemples se trouvent dans `src/main/resources/assets/livestockcraft/geo/accessory/bovine/`.

## Fichiers

Tous les chemins partent de `src/main/resources/assets/livestockcraft/` :

| Fichier | Contenu | Taille |
| ------- | ------- | ------ |
| `geo/accessory/bovine/<model>.geo.json` | Le modèle 3D | |
| `textures/accessory/bovine/<texture>.png` | La texture peinte sur le modèle | La même que dans Blockbench, par ex. 32x32 ou 64x64 |
| `textures/item/accessory/bovine/<item>.png` | L'icône d'inventaire | 16x16 |
| `versions/datagen/.../models/item/<item>.json` | Item model généré (via `runDatagen`) | |

Utilisez des noms en `snake_case` minuscule. Le modèle et sa texture portent généralement le nom de l'item.

## Créer le modèle dans Blockbench

Le plus simple pour avoir le bon squelette est de partir de la vache elle-même.

1. Dans Blockbench, installez le plugin **GeckoLib Animation Utils** (*File > Plugins*, recherchez « GeckoLib »).
2. Copiez `geo/entity/bovine/aurochs_tame.geo.json`, nommez la copie `<model>.geo.json` et ouvrez-la dans Blockbench.
   Convertissez le projet au format **GeckoLib Animated Model**, type d'objet **Entity**.
   Pour voir la vache pendant que vous travaillez, chargez aussi `textures/entity/bovine/aurochs_tame.png`.
3. Ajoutez vos cubes dans le bone de votre slot (voir le tableau ci-dessus), autour de la partie du corps.
   Donnez-leur une petite valeur d'**Inflate** (les exemples utilisent 0.35 à 0.6) pour éviter qu'ils
   clignotent à travers la peau de la vache.
4. Supprimez tous les cubes de la vache, puis les bones que vous n'utilisez pas. Gardez toujours le
   root bone `bovine`.
5. Réglez la taille de la texture, créez une nouvelle texture et peignez vos cubes.
6. Dans les réglages du projet Blockbench, réglez le model identifier pour que le fichier exporté contienne
   `"identifier": "geometry.livestockcraft.<model>"`.
7. Exportez le modèle vers `geo/accessory/bovine/<model>.geo.json` et la texture vers
   `textures/accessory/bovine/<texture>.png`.

### Règles

- **Ne renommez, ne déplacez et ne tournez aucun bone.** Le jeu copie la pose animée de la vache sur vos
  bones, d'après leur nom. Le bone `body` garde sa rotation de 90°.
- **Gardez les parents.** Chaque bone reste sous le même parent que dans le modèle de la vache.
  N'ajoutez pas de nouveaux bones.
- **Utilisez uniquement `head` et `body`.** Ne placez jamais de cubes sur `tail`, les oreilles ou
  les pattes : ils peuvent être mal placés sur certaines races.
- **Pas de fichier d'animation.** Exportez uniquement le modèle et la texture. La marche, le broutage,
  le sommeil, le rodéo et les mouvements de tête fonctionnent tout seuls.
- **Un seul modèle va à toutes les races.** En jeu, chaque cube de l'accessoire suit le cube de la vache
  le plus proche : il se déplace et s'étire comme ce cube sur la race portée (par exemple le poitrail plus
  profond du Black Angus). Collez donc vos cubes contre le corps de la vache : un cube loin de tout
  cube de la vache ne s'adapte pas. Un cube tourné se déplace sans s'étirer.
- **Les poils sont gérés.** Sur une race à poils (Highland, aurochs laineux...), l'accessoire passe
  par-dessus tous les cubes de la même partie du corps qu'il touche : un pelage gonflé autour de la
  peau, ou une touffe sur la tête. Une nouvelle race n'a besoin d'aucun code pour ça : modélisez son
  pelage avec des cubes autour de la peau. Le test unitaire `AccessoryFitTest` vérifie chaque race
  adulte avec chaque accessoire.

## L'ajouter au mod

Cet exemple ajoute un chapeau de paille dans le slot tête.

1. **Item**, dans `src/main/java/fr/noltox/livestockcraft/registry/ModItems.java` :

   ```java
   /** Head accessory for tamed adult bovines. */
   public static final Supplier<Item> STRAW_HAT = LivestockCraft.xplat().register(
       BuiltInRegistries.ITEM, "straw_hat",
       () -> new BovineAccessoryItem(AccessorySlot.HEAD, "straw_hat", new Item.Properties().stacksTo(1))
   );
   ```

   Ajoutez `output.accept(STRAW_HAT.get());` à l'onglet créatif dans le même fichier. Si le modèle et la
   texture ont des noms différents, passez les deux : `AccessorySlot.HEAD, "hat", "straw_hat"`.
   Ajoutez `ModItems.STRAW_HAT` à `COMMON` ou `RARE` dans `ModTrades`, pour que le marchand ambulant le vende.

2. **Tag**, qui décide quel slot accepte l'item. Dans `addTags` de
   `src/main/java/fr/noltox/livestockcraft/platform/fabric/datagen/FabricDataGeneratorEntrypoint.java` :

   ```java
   getOrCreateTagBuilder(ModTags.BOVINE_HEAD_ACCESSORIES).add(ModItems.STRAW_HAT.get());
   ```

   L'autre tag est `BOVINE_BODY_ACCESSORIES`. Lancez ensuite
   `./gradlew :1.21.1-fabric:runDatagen` et commitez les fichiers générés.

3. **Icône** : dessinez `textures/item/accessory/bovine/straw_hat.png`, ajoutez `flatItem(generator, ModItems.STRAW_HAT.get(), "accessory/bovine/straw_hat")` dans `Models.generateItemModels` de `FabricDataGeneratorEntrypoint`, puis relancez `./gradlew :1.21.1-fabric:runDatagen` pour générer `models/item/straw_hat.json`.

4. **Nom** : ajoutez `item.livestockcraft.straw_hat` dans **les deux** fichiers `lang/en_us.json` et
   `lang/fr_fr.json`.

## Vérifier

1. Lancez `./gradlew check`. Les tests signalent un mauvais identifier, un bone qui ne correspond pas à
   la vache, une texture d'item inutilisée ou une traduction manquante.
2. Démarrez le jeu (`./gradlew :1.21.1-fabric:runClient` ou `:1.21.1-neoforge:runClient`).
3. Obtenez l'item avec `/give @s livestockcraft:straw_hat`, apprivoisez un bovin adulte avec du blé et
   faites un clic droit dessus avec l'item. Accroupissez-vous et faites un clic droit pour ouvrir son
   inventaire.
4. Vérifiez le rendu sur plusieurs races (avec les spawn eggs de l'onglet créatif), dont la Black Angus, pendant que l'animal marche, broute et dort.

Seuls les items enregistrés comme `BovineAccessoryItem` sont affichés sur l'animal. Un autre item ajouté
à un tag par un datapack peut être équipé, mais reste invisible.
