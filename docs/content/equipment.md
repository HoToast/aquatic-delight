# 厨房工具与鱼篓

[内容总览](README.md) · [有序合成图样](recipes.md#crafting_shaped) · [砧板加工](recipes.md#cutting) · [Curios 兼容](compatibility.md)

三件物品的堆叠上限均为 1。点击 ID 可查原始合成配方。

<!-- content:gear -->
| 名称 | 英文 | 注册ID | 合成材料 |
| --- | --- | --- | --- |
| ![](../../src/main/resources/assets/aquatic_delight/textures/item/sea_platinum_knife.png) 海铂金刀 | Sea Platinum Knife | [`sea_platinum_knife`](../../src/main/resources/data/aquatic_delight/recipes/sea_platinum_knife.json) | 海铂金锭 ＋ 木棍 |
| ![](../../src/main/resources/assets/aquatic_delight/textures/item/meat_mallet.png) 肉槌 | Meat Mallet | [`meat_mallet`](../../src/main/resources/data/aquatic_delight/recipes/meat_mallet.json) | 铁粒 ×2 ＋ 铁锭 ＋ 木棍 |
| ![](../../src/main/resources/assets/aquatic_delight/textures/item/fish_basket.png) 鱼篓 | Fish Basket | [`fish_basket`](../../src/main/resources/data/aquatic_delight/recipes/fish_basket.json) | 线 ×2 ＋ 竹子 ×5 |
<!-- /content -->

## 砧板工具

| 项目 | 海铂金刀 | 肉槌 |
| --- | --- | --- |
| 耐久 | 继承主模组海铂金材质，2.2.2 为 1327 | 250 |
| 修复材料 | 海铂金锭 | 铁锭 |
| 常规加工 | [厨刀配方](recipes.md#cutting)，兼容农夫乐事原生厨刀用途 | [肉槌配方](recipes.md#mallet)，可将鱼材捶成生鱼糜、再捶成生鱼丸 |
| 识别条件 | `knife_dig` 能力、公共厨刀标签或 `#farmersdelight:tools/knives` | `#aquatic_delight:meat_mallets` |
| 附加产量 | 无 | 无 |

海铂金刀复用 Farmer’s Delight 的 `KnifeItem` 和主模组 `SeaPlatinumTier.INSTANCE`。它与其他标准厨刀共用砧板配方。肉槌不能切寿司卷或刨鲣鱼干，厨刀也不能执行肉槌配方。

**鲣鱼干是耐久型食材。** 每次用合格厨刀切出一份木鱼花，鲣鱼干固定扣 1 点耐久。最后一次照常产出并移除原料。剩余次数保存在物品自身，取下、转移或更换砧板时保留。禁止普通合并修复和附魔。参见[食材属性](../../src/main/java/aquaticdelight/item/DriedBonitoItem.java)和[切割处理](../../src/main/java/aquaticdelight/mixin/CuttingBoardMixin.java)。

<a id="basket"></a>

## 鱼篓操作

| 状态 | 操作 | 自动收集 |
| --- | --- | --- |
| 手持 | 右键打开，潜行对方块使用可放置。打开时锁定来源格 | 不触发 |
| 放置 | 右键开盖，多人共享内容。正常破坏掉落装有原内容的鱼篓 | 不触发 |
| Curios 穿戴 | 装在标准 `back` 功能槽，默认按 B 打开，可改键。与胸甲栏分离 | 取第一个有效鱼篓，按该鱼篓保存的开关执行 |

右上角按钮切换自动收集，默认开启。装饰槽、普通物品栏和掉落状态都不会激活收集。关闭背饰渲染只隐藏模型。

服务端每 5 tick 检查半径 4 格内的掉落物，并处理玩家接触拾取。检查可见路径、拾取延迟、归属、事件权限及格内余量。只移动能放入的数量，余量留在地面。Shift 快速存入可跨分类定位。每个格只收一种已登记的物品，堆叠还要满足数据一致性。

## 默认分区

实际每格上限取配置、物品自身堆叠上限和 64 的最小值。标有「可选」的条目在物品 ID 缺失时跳过。熟制品、成品料理及未列出的新鱼种不自动入篓。

<!-- content:basket -->
### 礁区水产 · 8 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生石斑鱼 | `aquatic_expansion:raw_grouper` | 64 |
| 生石斑鱼排 | `aquatic_expansion:raw_grouper_fillet` | 64 |
| 石斑鱼片 | `aquatic_delight:grouper_slice` | 64 |
| 生鲷鱼 | `aquatic_expansion:raw_sea_bream` | 64 |
| 鲷鱼片 | `aquatic_delight:sea_bream_slice` | 64 |
| 生神仙鱼 | `aquatic_expansion:raw_marine_angelfish` | 64 |
| 生鹦嘴鱼 | `aquatic_expansion:raw_parrotfish` | 64 |
| 鹦嘴鱼片 | `aquatic_delight:parrotfish_slice` | 64 |

### 远洋水产 · 14 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生青花鱼 | `aquatic_expansion:raw_mackerel` | 64 |
| 青花鱼片 | `aquatic_delight:mackerel_slice` | 64 |
| 生鲣鱼 | `aquatic_expansion:raw_skipjack_tuna` | 64 |
| 鲣鱼片 | `aquatic_delight:skipjack_tuna_slice` | 64 |
| 生旗鱼排 | `aquatic_expansion:sailfish_fillet` | 64 |
| 旗鱼片 | `aquatic_delight:sailfish_slice` | 64 |
| 生鲨鱼排 | `aquatic_expansion:raw_shark_steak` | 64 |
| 鲨鱼片 | `aquatic_delight:shark_slice` | 64 |
| 生梭子鱼 | `aquatic_expansion:raw_barracuda` | 64 |
| 梭鱼段 | `aquatic_delight:barracuda_cut` | 64 |
| 生犬牙鱼排 | `aquatic_expansion:toothfish_fillet` | 64 |
| 犬牙鱼片 | `aquatic_delight:toothfish_slice` | 64 |
| 生蓝鳍金枪鱼排（可选） | `aquatic_expansion:raw_tuna_steak` | 64 |
| 蓝鳍金枪鱼片 | `aquatic_delight:bluefin_tuna_slice` | 64 |

### 原版水产 · 5 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生鳕鱼 | `minecraft:cod` | 64 |
| 生鳕鱼片 | `farmersdelight:cod_slice` | 64 |
| 生鲑鱼 | `minecraft:salmon` | 64 |
| 生鲑鱼片 | `farmersdelight:salmon_slice` | 64 |
| 热带鱼 | `minecraft:tropical_fish` | 64 |

### 深海水产 · 4 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生带鱼 | `aquatic_expansion:raw_hairtail` | 64 |
| 带鱼段 | `aquatic_delight:hairtail_cut` | 64 |
| 生安康鱼 | `aquatic_expansion:raw_anglerfish` | 64 |
| 安康鱼片 | `aquatic_delight:anglerfish_slice` | 64 |

### 杂项水产 · 10 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生乌贼 | `aquatic_expansion:raw_cuttlefish` | 64 |
| 生梭子蟹 | `aquatic_expansion:raw_swimming_crab` | 64 |
| 生黄道蟹 | `aquatic_expansion:raw_brown_crab` | 64 |
| 生海胆 | `aquatic_expansion:raw_sea_urchin` | 64 |
| 生雪蟹腿 | `aquatic_expansion:raw_king_crab_leg` | 64 |
| 生牡蛎 | `aquatic_expansion:raw_oyster` | 64 |
| 生蟹肉 | `aquatic_delight:crab_meat` | 64 |
| 蟹黄 | `aquatic_delight:crab_roe` | 64 |
| 海胆黄 | `aquatic_delight:sea_urchin_roe` | 64 |
| 乌贼须 | `aquatic_delight:cuttlefish_tentacles` | 64 |

### 加工鱼材 · 2 格

| 物品 | 完整ID | 配置上限 |
| --- | --- | --- |
| 生鱼糜 | `aquatic_delight:fish_paste` | 64 |
| 生鱼丸 | `aquatic_delight:fish_ball` | 64 |
<!-- /content -->

## 分类维护与存档

1. 同步编辑 [Forge 分类](../../src/main/resources/data/aquatic_delight/fish_basket/categories.json)和 [NeoForge 分类](../../neoforge-1.21.1/src/main/resources/data/aquatic_delight/fish_basket/categories.json)。数组顺序决定显示顺序。每页最多 18 格，同类超出后分页，常规配置最多 32 页。
2. 每个 ID 只能出现一次。物品须可食用、允许放入容器且不带物品栏能力。方块物品只为主模组生牡蛎保留例外。类别标题用两端的中英文语言键维护。
3. 数据重载后旧菜单失效。仍注册但移出分类的存货进入「仅可取出」页。删除或更改物品注册 ID 需要先考虑存档迁移，取回页无法识别已不存在的物品。
4. Forge 将存货写入 `AquaticBasket.Contents`，NeoForge 使用 `DataComponents.CONTAINER`。两版的收集开关随物品保存。尚无跨加载器存档迁移工具。

[分类校验](../../src/main/java/aquaticdelight/basket/BasketCatalog.java) · [收集逻辑](../../src/main/java/aquaticdelight/basket/BasketPickup.java) · [菜单同步](../../src/main/java/aquaticdelight/basket/BasketMenu.java)
