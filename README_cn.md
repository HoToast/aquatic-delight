# Aquatic Delight · 安装和入门

[English](README_en.md) · [更新日志](CHANGELOG_cn.md) · [内容总览](docs/content/README.md)

**最低主模组版本为 [Aquatic Expansion v2.2.2 正式版](https://github.com/HoToast/aquatic-expansion/releases/tag/v2.2.2)。不支持 2.2.2-dev。**

| Minecraft Java | Loader | Java | Farmer's Delight | Aquatic Delight |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge 47.4.29 | 17 | `1.20.1-1.3.4` | `aquatic_delight-1.0.0.jar` |
| 1.21.1 | NeoForge 21.1.267 | 21 | `1.3.4` | `aquatic_delight-1.21.1-neoforge-1.0.0.jar` |

1. 从 [Releases](https://github.com/HoToast/aquatic-delight/releases/tag/v1.0.0) 的 Assets 下载对应平台的一个安装包。Forge 文件名为 `aquatic_delight-1.0.0.jar`。
2. 同时安装[主模组](https://github.com/HoToast/aquatic-expansion/releases/tag/v2.2.2)和上表指定版本的 Farmer's Delight。关闭游戏或服务器，将三个 JAR 放入 `mods/`，多人游戏请在两端保持一致。
3. 可选安装 Curios，Forge 使用 5.14.1+1.20.1，NeoForge 使用 9.6.1+1.21.1。JEI 可用于查询配方。跨加载器转移鱼篓存货未经验证，请先备份世界。

## 从渔获到餐桌

- 新增 127 种物品，其中 118 种可食用。收录 49 项食材、75 项料理和 3 件装备，包括鱼丸、海鲜串、寿司、拉面和汤品。
- 在砧板上切鱼片、刨木鱼花，或用肉槌把鱼材捶成鱼糜和鱼丸。小葱和山葵可在野外采集，也能自行种植。
- 鱼篓分为六类，共有 43 个专属格。可手持使用或潜行放置，安装 Curios 后还可背戴并自动收集适配的渔获。
- 两端各有 202 项自有配方和 6 项前置配方覆盖。

[食材](docs/content/ingredients.md) · [料理](docs/content/dishes.md) · [工具与鱼篓](docs/content/equipment.md) · [配方](docs/content/recipes.md) · [作物](docs/content/crops.md)

## 从源码构建

Forge 工程位于仓库根目录，使用 JDK 17，按 [libs 说明](libs/README.md)放入主模组。NeoForge 工程位于 [neoforge-1.21.1](neoforge-1.21.1/README.md)，使用 JDK 21。进入对应目录，在 Windows 运行 `.\gradlew.bat build`，在 Linux 或 macOS 运行 `./gradlew build`。成品在对应目录的 `build/libs/` 下。

[Copyright © 2026 HoToast. All Rights Reserved.](LICENSE)
