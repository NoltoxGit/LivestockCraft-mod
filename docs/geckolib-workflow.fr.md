# Workflow des assets GeckoLib

<a href="geckolib-workflow.md">🇬🇧 English</a> •
<b>🇫🇷 Français</b>

Les animaux de LivestockCraft sont modélisés dans [Blockbench](https://www.blockbench.net/) puis
affichés et animés avec [GeckoLib](https://github.com/bernie-g/geckolib) 4.x (Minecraft 1.21.1).

## Dossiers

Tous les chemins partent de `src/main/resources/assets/livestockcraft/` :

| Dossier | Contenu | Nom de fichier |
| ------- | ------- | -------------- |
| `geo/entity/bovine/` | Modèles | `<name>.geo.json`, `<name>_baby.geo.json` pour un veau |
| `animations/entity/bovine/` | Animations partagées | `bovine_adult.animation.json` (adultes), `bovine_baby.animation.json` (veaux) |
| `textures/entity/bovine/` | Textures | `<name>.png`, et les paupières de chacune dans `eyelids.json` |

Utilisez le même nom en `snake_case` minuscule pour le modèle et sa texture, par ex.
`aurochs.geo.json` et `aurochs.png`. Pas de PNG aux yeux fermés : `eyelids.json` liste les pixels à repeindre et leur couleur.

Les deux fichiers d'animation sont la seule source de vérité pour les animations des bovins : chaque
modèle adulte utilise `bovine_adult.animation.json`, chaque modèle de veau `bovine_baby.animation.json`.
Ne les modifiez que pour ajouter ou changer une animation, jamais pour une race en particulier.

Chaque modèle doit suivre le même squelette, vérifié par des tests unitaires :

- identifier `geometry.livestockcraft.<name>`
- un seul root bone nommé `bovine`, parent de `body`, `head` et des quatre pattes
- tous les bones animés par le fichier d'animation partagé : `body`, `tail`, `head`, `left_ear`,
  `right_ear`, `leg_front_left`, `leg_front_right`, `leg_left` et `leg_right`

Réglez l'identifier et le nom du root bone dans le projet Blockbench lui-même, sinon le prochain export
ramène les anciens noms.

## De Blockbench au mod

1. Dans Blockbench, installez le plugin **GeckoLib Animation Utils**
   (*File > Plugins*, recherchez « GeckoLib »).
2. Créez le modèle avec *File > New > GeckoLib Animated Model*, type d'objet **Entity**.
   Gardez la taille de texture utilisée par le modèle (par ex. 64x64).
3. Nommez clairement les bones (`head`, `body`, `leg_front_left`...) : les renderers et les animations
   les référencent par leur nom.
4. Exportez avec les actions d'export du plugin GeckoLib :
   - le modèle (`.geo.json`) dans `geo/entity/bovine/`
   - la texture (`.png`, depuis le menu contextuel de la texture) dans `textures/entity/bovine/`
   - les animations (`.animation.json`, depuis l'onglet *Animate*) dans `animations/entity/bovine/`, uniquement
     quand vous modifiez le fichier partagé `bovine_adult` ou `bovine_baby`
5. Lancez le client de développement (`./gradlew :1.21.1-fabric:runClient` ou
   `:1.21.1-neoforge:runClient`) et vérifiez l'entité en jeu.

## Stades de domestication

Chaque stade de domestication d'un bovin apprivoisé peut avoir sa propre apparence d'adulte et de veau.
`BovineModel` les choisit d'après le stade et la lignée synchronisés. `BovineDomestication` définit les seuils à 0 %,
5 %, 25 %, 50 %, 75 % et 100 %.

| Apparence | Modèle et texture |
| --------- | ----------------- |
| Veau aurochs (sauvage, ou apprivoisé au stade 0 ou 1) | `aurochs_baby` |
| Adulte sauvage | `aurochs` |
| Adulte apprivoisé, stade 0 ou 1 | `aurochs_tame` |
| Adulte Bos taurus, stade 2 | `bos_taurus` |
| Veau Bos taurus, stade 2 | `bos_taurus_baby` |
| Adulte Aberdeenshire Hummlies, stade 3 | `aberdeenshire_hummlies` |
| Veau Aberdeenshire Hummlies, stade 3 | `aberdeenshire_hummlies_baby` |
| Adulte Angus Doddie, stade 4 | `angus_doddie` |
| Veau Angus Doddie, stade 4 | `angus_doddie_baby` |
| Adulte Black Angus, stade 5 | `black_angus` |
| Veau Black Angus, stade 5 | `black_angus_baby` |
| Adulte et veau Pie noir, stade 3 | `black_pie`, `black_pie_baby` |
| Adulte et veau Holstein, stade 4 | `holstein`, `holstein_baby` |
| Adulte et veau Prim'Holstein, stade 5 | `prim_holstein`, `prim_holstein_baby` |

Avec l'héritage par défaut, deux parents apprivoisés à 20 % ont un veau Bos taurus à 25 %. Sa lignée
est fixée à cette naissance. Les lignées affichent des modèles distincts à partir du stade 3.
Les règles d'alimentation sont décrites dans les [lignées bovines tempérées](../README.fr.md#lignées-bovines-tempérées).
Quand les yeux sont fermés, chaque apparence est repeinte avec son entrée de `eyelids.json`.

Pour ajouter une race, exportez les géométries et textures de l'adulte et du veau sous l'ID de la race,
puis ajoutez les apparences aux listes de stades de la lignée dans `BovineModel`. Les animations ne
changent pas.

`bovine_adult.animation.json` contient `misc.idle`, `misc.eat`, `move.walk`, `move.run`,
`misc.sleep_start`, `misc.sleep_loop`, `misc.sleep_stop`, `misc.rodeo` (ruades sous un cavalier) et
`attack.strike` (seuls les adultes sauvages chargent). `bovine_baby.animation.json` contient les mêmes
animations sauf `misc.rodeo` et `attack.strike` : les veaux ne sont jamais montés et ne chargent jamais.
Le bone `head` suit aussi la direction du regard, géré dans le code.

## Poulets

Chaque espèce a son dossier dans `geo/entity/`, `animations/entity/` et `textures/entity/`, et un root bone du nom
de ce dossier. Les poulets utilisent `chicken/` et suivent les règles ci-dessus, avec ces différences :

- `ChickenDomestication` liste une apparence par stade, à 0 %, 25 %, 50 %, 75 % et 100 %.
- `<name>.png` est la poule et `<name>_rooster.png` le coq, sur le même modèle `<name>.geo.json`.
- Les poussins ont le suffixe `_baby` et la même apparence pour les deux sexes.
- `chicken_adult.animation.json` a aussi `misc.pecking` et `misc.crow`. Les ailes battent par code pendant la chute.

## Accessoires pour bovins

Les accessoires cosmétiques ont leur propre guide : [Créer des accessoires pour bovins](bovine-accessories.fr.md).

## Notes

- Les commits qui ajoutent ou modifient uniquement des assets utilisent l'emoji 🎨 et ne doivent **pas**
  utiliser `[ci skip]` : les assets sont inclus dans le jar.
- Les dossiers vides sont conservés dans git avec un fichier `.gitkeep`, exclu du jar.
