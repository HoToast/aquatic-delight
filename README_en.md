# Aquatic Delight · Installation and getting started

[简体中文](README_cn.md) · [Changelog](CHANGELOG_en.md) · [Content catalog in Chinese](docs/content/README.md)

**Requires [Aquatic Expansion v2.2.2](https://github.com/HoToast/aquatic-expansion/releases/tag/v2.2.2) or later. The 2.2.2-dev build is excluded.**

| Minecraft Java | Loader | Java | Farmer's Delight | Aquatic Delight |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge 47.4.29 | 17 | `1.20.1-1.3.4` | `aquatic_delight-1.0.0.jar` |
| 1.21.1 | NeoForge 21.1.267 | 21 | `1.3.4` | `aquatic_delight-1.21.1-neoforge-1.0.0.jar` |

1. Download one matching JAR from the [release assets](https://github.com/HoToast/aquatic-delight/releases/tag/v1.0.0). The Forge file is `aquatic_delight-1.0.0.jar`.
2. Install [Aquatic Expansion](https://github.com/HoToast/aquatic-expansion/releases/tag/v2.2.2) and the exact Farmer's Delight version in the table. Stop the game or server and place all three JARs in `mods/`. Match the mods on both sides in multiplayer.
3. Optionally install Curios 5.14.1+1.20.1 on Forge or 9.6.1+1.21.1 on NeoForge. JEI can display recipes. Back up your world before changing loaders. Moving basket contents between loaders is untested.

## From the ocean to the kitchen

- Adds 127 items, including 118 edible items. The catalog covers 49 ingredients, 75 dishes, and three pieces of equipment. Try fish balls, seafood skewers, sushi, ramen, and soups.
- Slice fish and shave dried bonito on the cutting board, or use the Meat Mallet to make surimi and fish balls. Harvest wild scallions and wasabi and grow them at home.
- Store your catch in a Fish Basket with 43 dedicated slots across six categories. Use it in hand or sneak to place it. Curios lets you wear the basket and collect compatible drops automatically.
- Each loader includes 202 recipes and six overrides for recipes from the required mods.

## Build

For Forge, use JDK 17 at the repository root and follow the [dependency instructions](libs/README.md). For NeoForge, use JDK 21 in [neoforge-1.21.1](neoforge-1.21.1/README.md). Run `.\gradlew.bat build` on Windows or `./gradlew build` on Linux or macOS. Find the release JAR under the corresponding project's `build/libs/` directory.

[Copyright © 2026 HoToast. All Rights Reserved.](LICENSE)
