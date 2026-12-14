# 制作与加工配方

[内容总览](README.md) · [食材](ingredients.md) · [料理](dishes.md) · [标签字典](tags.md) · [版本差异](compatibility.md)

每行代表一份配方。点击配方 ID 可查看 Forge 原始 JSON。NeoForge 使用相同的命名空间和 ID，目录为 [aquatic_delight/recipe](../../neoforge-1.21.1/src/main/resources/data/aquatic_delight/recipe) 和 [farmersdelight/recipe](../../neoforge-1.21.1/src/main/resources/data/farmersdelight/recipe)。带 `farmersdelight:` 的行覆盖农夫乐事熟鳕鱼片、熟鲑鱼片的原有加热配方。

## 如何读配方

- **数量和选项**　输入未写数量时取一份。`×2` 表示两份原料，烹饪锅中占两个食材槽。括号内的「或」表示每个槽独立选一种。`#` 后是标签名，成员见[标签字典](tags.md)。某些料理允许鲣鱼和蓝鳍金枪鱼二选一，其他配方仍按具体鱼种匹配。
- **砧板**　每次处理一份输入，工具基础消耗 1 点耐久。鲣鱼干只扣 1 点原料耐久，可连续切 32 次。未标概率的产物固定获得。蟹黄和乌贼骨按每刀整组判定，例如黄道蟹一次额外出两份蟹黄或不出，概率各半。
- **合成**　有序图样从上到下排列，`/` 分行，`·` 是空格。无序合成不看顺序。含 `farmersdelight:cooked_rice` 的合成每用一份米饭返一个碗。炒饭、鲷鱼饭和饭团使用 `farmersdelight:rice` 生米。
- **烹饪锅**　原料格无序，盛装容器另放。表中「碗」由配方明确指定，「碗（推断）」来自成品的餐具属性，「—」可直接取出。牛奶选项在 Forge 使用 `#forge:milk`，NeoForge 接受奶桶或农夫乐事奶瓶。
- **时间与经验**　时间单位为 tick。经验按配方字段列出。营火不提供经验。熟鲣鱼二次加工为鲣鱼干只用烟熏炉。

<!-- content:recipes -->
[厨刀](#cutting) · [肉槌](#mallet) · [有序合成](#crafting_shaped) · [无序合成](#crafting_shapeless) · [烹饪锅](#cooking) · [熔炉](#smelting) · [烟熏炉](#smoking) · [营火](#campfire_cooking)

<a id="cutting"></a>

## 厨刀 · 35

| 投入 | 产物 | 配方ID |
| --- | --- | --- |
| 蓝鳍金枪鱼寿司卷 | 蓝鳍金枪鱼卷寿司 ×3 | [`cutting/bluefin_tuna_sushi_roll`](../../src/main/resources/data/aquatic_delight/recipes/cutting/bluefin_tuna_sushi_roll.json) |
| 熟安康鱼 | 熟安康鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/cooked_anglerfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_anglerfish.json) |
| 熟梭子鱼 | 熟梭鱼段 ×3 ＋ 骨粉 ×1 | [`cutting/cooked_barracuda`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_barracuda.json) |
| 熟石斑鱼 | 熟石斑鱼排 ×2 ＋ 骨粉 ×1 | [`cutting/cooked_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_grouper.json) |
| 熟石斑鱼排 | 熟石斑鱼片 ×2 | [`cutting/cooked_grouper_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_grouper_fillet.json) |
| 熟带鱼 | 熟带鱼段 ×3 ＋ 骨粉 ×1 | [`cutting/cooked_hairtail`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_hairtail.json) |
| 熟青花鱼 | 熟青花鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/cooked_mackerel`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_mackerel.json) |
| 熟鹦嘴鱼 | 熟鹦嘴鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/cooked_parrotfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_parrotfish.json) |
| 熟旗鱼排 | 熟旗鱼片 ×2 | [`cutting/cooked_sailfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_sailfish_fillet.json) |
| 熟鲷鱼 | 熟鲷鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/cooked_sea_bream`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_sea_bream.json) |
| 熟鲨鱼排 | 熟鲨鱼片 ×2 | [`cutting/cooked_shark_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_shark_steak.json) |
| 熟鲣鱼 | 熟鲣鱼片 ×3 ＋ 骨粉 ×1 | [`cutting/cooked_skipjack_tuna`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_skipjack_tuna.json) |
| 熟犬牙鱼排 | 熟犬牙鱼片 ×2 | [`cutting/cooked_toothfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_toothfish_fillet.json) |
| 熟蓝鳍金枪鱼排 | 熟蓝鳍金枪鱼片 ×2 | [`cutting/cooked_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/cooked_tuna_steak.json) |
| 蟹腿寿司卷 | 蟹腿寿司 ×3 | [`cutting/crab_leg_sushi_roll`](../../src/main/resources/data/aquatic_delight/recipes/cutting/crab_leg_sushi_roll.json) |
| 鲣鱼干（扣 1 耐久） | 木鱼花 ×1 | [`cutting/dried_bonito`](../../src/main/resources/data/aquatic_delight/recipes/cutting/dried_bonito.json) |
| 生安康鱼 | 安康鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/raw_anglerfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_anglerfish.json) |
| 生梭子鱼 | 梭鱼段 ×3 ＋ 骨粉 ×1 | [`cutting/raw_barracuda`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_barracuda.json) |
| 生黄道蟹 | 生蟹肉 ×3 ＋ 蟹黄 ×2（50%） | [`cutting/raw_brown_crab`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_brown_crab.json) |
| 生乌贼 | 乌贼须 ×2 ＋ 乌贼骨 ×1（25%） | [`cutting/raw_cuttlefish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_cuttlefish.json) |
| 生石斑鱼 | 生石斑鱼排 ×2 ＋ 骨粉 ×1 | [`cutting/raw_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_grouper.json) |
| 生石斑鱼排 | 石斑鱼片 ×2 | [`cutting/raw_grouper_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_grouper_fillet.json) |
| 生带鱼 | 带鱼段 ×3 ＋ 骨粉 ×1 | [`cutting/raw_hairtail`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_hairtail.json) |
| 生青花鱼 | 青花鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/raw_mackerel`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_mackerel.json) |
| 生鹦嘴鱼 | 鹦嘴鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/raw_parrotfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_parrotfish.json) |
| 生鲷鱼 | 鲷鱼片 ×2 ＋ 骨粉 ×1 | [`cutting/raw_sea_bream`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_sea_bream.json) |
| 生海胆 | 海胆黄 ×2 | [`cutting/raw_sea_urchin`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_sea_urchin.json) |
| 生鲨鱼排 | 鲨鱼片 ×2 | [`cutting/raw_shark_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_shark_steak.json) |
| 生鲣鱼 | 鲣鱼片 ×3 ＋ 骨粉 ×1 | [`cutting/raw_skipjack_tuna`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_skipjack_tuna.json) |
| 生梭子蟹 | 生蟹肉 ×2 ＋ 蟹黄 ×1（50%） | [`cutting/raw_swimming_crab`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_swimming_crab.json) |
| 生蓝鳍金枪鱼排 | 蓝鳍金枪鱼片 ×2 | [`cutting/raw_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/raw_tuna_steak.json) |
| 生旗鱼排 | 旗鱼片 ×2 | [`cutting/sailfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/sailfish_fillet.json) |
| 小葱 | 葱花 ×2 | [`cutting/scallion`](../../src/main/resources/data/aquatic_delight/recipes/cutting/scallion.json) |
| 生犬牙鱼排 | 犬牙鱼片 ×2 | [`cutting/toothfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/toothfish_fillet.json) |
| 山葵 | 芥末 ×2 | [`cutting/wasabi`](../../src/main/resources/data/aquatic_delight/recipes/cutting/wasabi.json) |

<a id="mallet"></a>

## 肉槌 · 19

| 投入 | 产物 | 配方ID |
| --- | --- | --- |
| 生鳕鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/cod`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/cod.json) |
| 生安康鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/raw_anglerfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_anglerfish.json) |
| 生梭子鱼 | 生鱼糜 ×3 ＋ 骨粉 ×1 | [`cutting/mallet/raw_barracuda`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_barracuda.json) |
| `#raw_fish_cuts` | 生鱼糜 ×1 | [`cutting/mallet/raw_fish_cuts`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_fish_cuts.json) |
| `#raw_fish_pastes` | 生鱼丸 ×1 | [`cutting/mallet/raw_fish_pastes`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_fish_pastes.json) |
| `#raw_fish_slices` | 生鱼糜 ×1 | [`cutting/mallet/raw_fish_slices`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_fish_slices.json) |
| 生石斑鱼 | 生鱼糜 ×4 ＋ 骨粉 ×1 | [`cutting/mallet/raw_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_grouper.json) |
| 生石斑鱼排 | 生鱼糜 ×2 | [`cutting/mallet/raw_grouper_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_grouper_fillet.json) |
| 生带鱼 | 生鱼糜 ×3 ＋ 骨粉 ×1 | [`cutting/mallet/raw_hairtail`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_hairtail.json) |
| 生青花鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/raw_mackerel`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_mackerel.json) |
| 生神仙鱼 | 生鱼糜 ×1 ＋ 骨粉 ×1 | [`cutting/mallet/raw_marine_angelfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_marine_angelfish.json) |
| 生鹦嘴鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/raw_parrotfish`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_parrotfish.json) |
| 生鲷鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/raw_sea_bream`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_sea_bream.json) |
| 生鲨鱼排 | 生鱼糜 ×2 | [`cutting/mallet/raw_shark_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_shark_steak.json) |
| 生鲣鱼 | 生鱼糜 ×3 ＋ 骨粉 ×1 | [`cutting/mallet/raw_skipjack_tuna`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_skipjack_tuna.json) |
| 生蓝鳍金枪鱼排 | 生鱼糜 ×2 | [`cutting/mallet/raw_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/raw_tuna_steak.json) |
| 生旗鱼排 | 生鱼糜 ×2 | [`cutting/mallet/sailfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/sailfish_fillet.json) |
| 生鲑鱼 | 生鱼糜 ×2 ＋ 骨粉 ×1 | [`cutting/mallet/salmon`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/salmon.json) |
| 生犬牙鱼排 | 生鱼糜 ×2 | [`cutting/mallet/toothfish_fillet`](../../src/main/resources/data/aquatic_delight/recipes/cutting/mallet/toothfish_fillet.json) |

<a id="crafting_shaped"></a>

## 有序合成 · 5

| 投入 | 产物 | 配方ID |
| --- | --- | --- |
| 米饭 ×2 ＋ 蓝鳍金枪鱼片 ＋ 干海带 ×3<br>`RCR / KKK` R=米饭、C=蓝鳍金枪鱼片、K=干海带 | 蓝鳍金枪鱼寿司卷 ×1 | [`bluefin_tuna_sushi_roll`](../../src/main/resources/data/aquatic_delight/recipes/bluefin_tuna_sushi_roll.json) |
| 米饭 ×2 ＋ 熟雪蟹腿 ＋ 干海带 ×3<br>`RCR / KKK` R=米饭、C=熟雪蟹腿、K=干海带 | 蟹腿寿司卷 ×1 | [`crab_leg_sushi_roll`](../../src/main/resources/data/aquatic_delight/recipes/crab_leg_sushi_roll.json) |
| 线 ×2 ＋ 竹子 ×5<br>`S·S / B·B / BBB` S=线、B=竹子 | 鱼篓 ×1 | [`fish_basket`](../../src/main/resources/data/aquatic_delight/recipes/fish_basket.json) |
| 铁粒 ×2 ＋ 铁锭 ＋ 木棍<br>`NIN / ·S·` N=铁粒、I=铁锭、S=木棍 | 肉槌 ×1 | [`meat_mallet`](../../src/main/resources/data/aquatic_delight/recipes/meat_mallet.json) |
| 海铂金锭 ＋ 木棍<br>`I / S` I=海铂金锭、S=木棍 | 海铂金刀 ×1 | [`sea_platinum_knife`](../../src/main/resources/data/aquatic_delight/recipes/sea_platinum_knife.json) |

<a id="crafting_shapeless"></a>

## 无序合成 · 35

| 投入 | 产物 | 配方ID |
| --- | --- | --- |
| 熟蓝鳍金枪鱼片 ×2 ＋ 米饭 | 蓝鳍金枪鱼炙寿司 ×2 | [`aburi_bluefin_tuna_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_bluefin_tuna_nigiri.json) |
| 熟鳕鱼片 ×2 ＋ 米饭 | 炙鳕鱼寿司 ×2 | [`aburi_cod_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_cod_nigiri.json) |
| 熟乌贼 ×2 ＋ 米饭 | 炙乌贼寿司 ×2 | [`aburi_cuttlefish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_cuttlefish_nigiri.json) |
| 熟石斑鱼片 ×2 ＋ 米饭 | 炙石斑鱼寿司 ×2 | [`aburi_grouper_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_grouper_nigiri.json) |
| 熟青花鱼片 ×2 ＋ 米饭 | 炙青花鱼寿司 ×2 | [`aburi_mackerel_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_mackerel_nigiri.json) |
| 熟热带鱼 ×2 ＋ 米饭 | 杂鱼炙寿司 ×2 | [`aburi_mixed_fish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_mixed_fish_nigiri.json) |
| 熟鹦嘴鱼片 ×2 ＋ 米饭 | 炙鹦嘴鱼寿司 ×2 | [`aburi_parrotfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_parrotfish_nigiri.json) |
| 熟旗鱼片 ×2 ＋ 米饭 | 炙旗鱼寿司 ×2 | [`aburi_sailfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_sailfish_nigiri.json) |
| 熟鲑鱼片 ×2 ＋ 米饭 | 炙鲑鱼寿司 ×2 | [`aburi_salmon_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_salmon_nigiri.json) |
| 熟鲷鱼片 ×2 ＋ 米饭 | 炙鲷鱼寿司 ×2 | [`aburi_sea_bream_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_sea_bream_nigiri.json) |
| 熟鲣鱼片 ×2 ＋ 米饭 | 炙鲣鱼寿司 ×2 | [`aburi_skipjack_tuna_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_skipjack_tuna_nigiri.json) |
| 熟犬牙鱼片 ×2 ＋ 米饭 | 炙银鳕鱼寿司 ×2 | [`aburi_toothfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/aburi_toothfish_nigiri.json) |
| 蓝鳍金枪鱼片 ×2 ＋ 米饭 | 蓝鳍金枪鱼寿司 ×2 | [`bluefin_tuna_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/bluefin_tuna_nigiri.json) |
| 蟹黄 ＋ 米饭 ＋ 干海带 | 蟹黄军舰寿司 ×2 | [`crab_roe_gunkan`](../../src/main/resources/data/aquatic_delight/recipes/crab_roe_gunkan.json) |
| 生乌贼 ×2 ＋ 米饭 | 乌贼寿司 ×2 | [`cuttlefish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/cuttlefish_nigiri.json) |
| 石斑鱼片 ×2 ＋ 米饭 | 石斑鱼寿司 ×2 | [`grouper_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/grouper_nigiri.json) |
| 青花鱼片 ×2 ＋ 米饭 | 青花鱼寿司 ×2 | [`mackerel_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/mackerel_nigiri.json) |
| （蓝鳍金枪鱼片 或 鲣鱼片） ×2 ＋ 葱花 ＋ 芥末 | 葱拌金枪鱼 ×2 | [`negitoro`](../../src/main/resources/data/aquatic_delight/recipes/negitoro.json) |
| 葱拌金枪鱼 ＋ 米饭 ＋ 干海带 | 葱拌金枪鱼军舰寿司 ×2 | [`negitoro_gunkan`](../../src/main/resources/data/aquatic_delight/recipes/negitoro_gunkan.json) |
| 鹦嘴鱼片 ×2 ＋ 米饭 | 鹦嘴鱼寿司 ×2 | [`parrotfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/parrotfish_nigiri.json) |
| 梭鱼段 ×2 ＋ `#skewers` ＋ `#scallion_ingredients` | 生梭鱼串 ×1 | [`raw_barracuda_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_barracuda_skewer.json) |
| 生鱼糜 ＋ 竹子 | 生竹轮 ×1 | [`raw_chikuwa`](../../src/main/resources/data/aquatic_delight/recipes/raw_chikuwa.json) |
| `#skewers` ＋ 生乌贼 ＋ `#scallion_ingredients` | 生乌贼串 ×1 | [`raw_cuttlefish_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_cuttlefish_skewer.json) |
| 木棍 ＋ 生鱼丸 ×3 | 鱼丸串 ×1 | [`raw_fish_ball_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_fish_ball_skewer.json) |
| `#skewers` ＋ `#fish_skewer_ingredients` ＋ `#scallion_ingredients` | 生鱼串 ×1 | [`raw_fish_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_fish_skewer.json) |
| 带鱼段 ×2 ＋ `#skewers` ＋ `#scallion_ingredients` | 生带鱼串 ×1 | [`raw_hairtail_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_hairtail_skewer.json) |
| `#skewers` ＋ 生鲷鱼 ＋ `#scallion_ingredients` | 生鲷鱼串 ×1 | [`raw_sea_bream_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_sea_bream_skewer.json) |
| `#skewers` ＋ 生鲣鱼 ＋ `#scallion_ingredients` | 生鲣鱼串 ×1 | [`raw_skipjack_tuna_skewer`](../../src/main/resources/data/aquatic_delight/recipes/raw_skipjack_tuna_skewer.json) |
| 旗鱼片 ×2 ＋ 米饭 | 旗鱼寿司 ×2 | [`sailfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/sailfish_nigiri.json) |
| 鲷鱼片 ×2 ＋ 米饭 | 鲷鱼寿司 ×2 | [`sea_bream_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/sea_bream_nigiri.json) |
| 鲣鱼片 ×2 ＋ 米饭 | 鲣鱼寿司 ×2 | [`skipjack_tuna_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/skipjack_tuna_nigiri.json) |
| 犬牙鱼片 ×2 ＋ 米饭 | 银鳕鱼寿司 ×2 | [`toothfish_nigiri`](../../src/main/resources/data/aquatic_delight/recipes/toothfish_nigiri.json) |
| （熟蓝鳍金枪鱼片 或 熟鲣鱼片） ＋ 卷心菜叶 ＋ 番茄 ＋ 洋葱 ＋ 碗 | 金枪鱼沙拉 ×1 | [`tuna_salad`](../../src/main/resources/data/aquatic_delight/recipes/tuna_salad.json) |
| （熟蓝鳍金枪鱼片 或 熟鲣鱼片） ＋ 鸡蛋 ＋ 面包 ＋ `#sandwich_vegetables` | 金枪鱼三明治 ×1 | [`tuna_sandwich`](../../src/main/resources/data/aquatic_delight/recipes/tuna_sandwich.json) |
| 海胆黄 ＋ 米饭 ＋ 干海带 | 海胆军舰寿司 ×2 | [`uni_gunkan`](../../src/main/resources/data/aquatic_delight/recipes/uni_gunkan.json) |

<a id="cooking"></a>

## 烹饪锅 · 35

| 投入 | 产物 | 盛装 | tick | 经验 | 配方ID |
| --- | --- | --- | --- | --- | --- |
| 稻米（生米） ＋ 干海带 ＋ 木鱼花 | 木鱼花饭团 ×2 | — | 200 | 0.3 | [`cooking/bonito_flakes_onigiri`](../../src/main/resources/data/aquatic_delight/recipes/cooking/bonito_flakes_onigiri.json) |
| `#raw_fish_meat` ×3 ＋ 洋葱 ＋ 番茄 | 马赛鱼汤 ×1 | 碗（推断） | 200 | 1 | [`cooking/bouillabaisse`](../../src/main/resources/data/aquatic_delight/recipes/cooking/bouillabaisse.json) |
| 带鱼段 ×2 ＋ 糖 ＋ 洋葱 ＋ 葱花 | 红烧带鱼 ×1 | 碗 | 200 | 0.8 | [`cooking/braised_hairtail`](../../src/main/resources/data/aquatic_delight/recipes/cooking/braised_hairtail.json) |
| 生鲷鱼 ＋ 糖 ＋ 洋葱 ＋ 葱花 | 红烧鲷鱼 ×1 | 碗（推断） | 200 | 0.8 | [`cooking/braised_sea_bream`](../../src/main/resources/data/aquatic_delight/recipes/cooking/braised_sea_bream.json) |
| 稻米（生米） ＋ `#raw_crab_meat` ＋ 鸡蛋 ＋ 葱花 | 蟹肉炒饭 ×1 | 碗 | 200 | 0.8 | [`cooking/crab_fried_rice`](../../src/main/resources/data/aquatic_delight/recipes/cooking/crab_fried_rice.json) |
| 生意面 ＋ 生蟹肉 ＋ 蟹黄 | 蟹黄面 ×1 | 碗 | 200 | 1 | [`cooking/crab_roe_noodles`](../../src/main/resources/data/aquatic_delight/recipes/cooking/crab_roe_noodles.json) |
| 生意面 ＋ 生鲑鱼片 ＋ 牛奶选项 ＋ 洋葱 | 奶油鲑鱼意面 ×1 | 碗 | 200 | 1 | [`cooking/creamy_salmon_pasta`](../../src/main/resources/data/aquatic_delight/recipes/cooking/creamy_salmon_pasta.json) |
| 生犬牙鱼排 ＋ 牛奶选项 ＋ 洋葱 | 奶油银鳕鱼 ×1 | 碗 | 200 | 1.2 | [`cooking/creamy_toothfish`](../../src/main/resources/data/aquatic_delight/recipes/cooking/creamy_toothfish.json) |
| 生鱼丸 ×3 ＋ 马铃薯 ＋ 洋葱 | 咖喱鱼丸 ×1 | 碗 | 200 | 0.8 | [`cooking/curry_fish_balls`](../../src/main/resources/data/aquatic_delight/recipes/cooking/curry_fish_balls.json) |
| `#fish_and_chips_ingredients` ×2 ＋ 马铃薯 ×2 ＋ 鸡蛋 | 炸鱼薯条 ×2 | — | 200 | 1 | [`cooking/fish_and_chips`](../../src/main/resources/data/aquatic_delight/recipes/cooking/fish_and_chips.json) |
| 生鱼丸 ×3 ＋ 葱花 | 鱼丸汤 ×1 | 碗（推断） | 200 | 0.7 | [`cooking/fish_ball_soup`](../../src/main/resources/data/aquatic_delight/recipes/cooking/fish_ball_soup.json) |
| 生鱼糜 ＋ 面团 ＋ 葱花 | 鱼肉饺子 ×2 | — | 200 | 0.6 | [`cooking/fish_dumplings`](../../src/main/resources/data/aquatic_delight/recipes/cooking/fish_dumplings.json) |
| 生鱼糜 ＋ 鸡蛋 | 鱼豆腐 ×2 | — | 200 | 0.4 | [`cooking/fish_tofu`](../../src/main/resources/data/aquatic_delight/recipes/cooking/fish_tofu.json) |
| 干海带 ＋ 木鱼花 | 昆布高汤 ×1 | 碗（推断） | 100 | 0.3 | [`cooking/kombu_dashi`](../../src/main/resources/data/aquatic_delight/recipes/cooking/kombu_dashi.json) |
| （蓝鳍金枪鱼片 或 鲣鱼片） ×2 ＋ 马铃薯 ＋ 番茄 ＋ 洋葱 | 金枪鱼土豆炖锅 ×1 | 碗 | 300 | 1.2 | [`cooking/marmitako`](../../src/main/resources/data/aquatic_delight/recipes/cooking/marmitako.json) |
| 生鱼糜 ×2 ＋ 甜菜根 | 鸣门卷 ×4 | — | 200 | 0.4 | [`cooking/narutomaki`](../../src/main/resources/data/aquatic_delight/recipes/cooking/narutomaki.json) |
| 昆布高汤 ＋ 生鱼丸 ＋ 熟竹轮 ＋ 萨摩扬 ＋ 鱼豆腐 ＋ 鸡蛋 | 关东煮 ×1 | 碗 | 300 | 1.5 | [`cooking/oden`](../../src/main/resources/data/aquatic_delight/recipes/cooking/oden.json) |
| 生牡蛎 ×2 ＋ 鸡蛋 ＋ 面团 ＋ 葱花 | 海蛎煎 ×2 | — | 200 | 0.8 | [`cooking/oyster_omelette`](../../src/main/resources/data/aquatic_delight/recipes/cooking/oyster_omelette.json) |
| 生犬牙鱼排 ＋ 葱花 | 香煎银鳕鱼 ×1 | 碗 | 200 | 0.8 | [`cooking/pan_fried_toothfish`](../../src/main/resources/data/aquatic_delight/recipes/cooking/pan_fried_toothfish.json) |
| 生意面 ＋ 鸣门卷 ＋ 鸡蛋 ＋ 木鱼花 ＋ 葱花 ＋ 干海带 | 拉面 ×1 | 碗 | 300 | 1.2 | [`cooking/ramen`](../../src/main/resources/data/aquatic_delight/recipes/cooking/ramen.json) |
| 生鱼糜 ＋ 胡萝卜 ＋ 葱花 | 萨摩扬 ×2 | — | 200 | 0.5 | [`cooking/satsuma_age`](../../src/main/resources/data/aquatic_delight/recipes/cooking/satsuma_age.json) |
| 石斑鱼片 ×2 ＋ 小葱 ＋ 洋葱 | 葱爆石斑 ×1 | 碗（推断） | 200 | 0.8 | [`cooking/scallion_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cooking/scallion_grouper.json) |
| `#raw_fish_slices` ＋ 生蟹肉 ＋ 生牡蛎 ＋ 牛奶选项 ＋ 马铃薯 ＋ 洋葱 | 奶油海鲜浓汤 ×1 | 碗 | 300 | 1.5 | [`cooking/seafood_chowder`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seafood_chowder.json) |
| 稻米（生米） ＋ `#raw_fish_meat` ＋ 鸡蛋 ＋ 葱花 | 海鲜炒饭 ×1 | 碗 | 200 | 0.8 | [`cooking/seafood_fried_rice`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seafood_fried_rice.json) |
| 稻米（生米） ＋ `#raw_fish_slices` ＋ 生蟹肉 ＋ 生牡蛎 ＋ 番茄 | 西班牙海鲜饭 ×1 | 碗 | 300 | 1.2 | [`cooking/seafood_paella`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seafood_paella.json) |
| 生意面 ＋ `#raw_fish_slices` ＋ 乌贼须 ＋ 番茄 | 海鲜意面 ×1 | 碗 | 200 | 0.8 | [`cooking/seafood_pasta`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seafood_pasta.json) |
| 生蓝鳍金枪鱼排 ＋ 洋葱 ＋ 番茄 | 香煎蓝鳍金枪鱼排 ×1 | 碗 | 200 | 1 | [`cooking/seared_bluefin_tuna_steak`](../../src/main/resources/data/aquatic_delight/recipes/cooking/seared_bluefin_tuna_steak.json) |
| 稻米（生米） ＋ 干海带 ＋ 鲣鱼片 | 鲣鱼饭团 ×2 | — | 200 | 0.5 | [`cooking/skipjack_tuna_onigiri`](../../src/main/resources/data/aquatic_delight/recipes/cooking/skipjack_tuna_onigiri.json) |
| 生石斑鱼 ＋ 葱花 ×2 | 清蒸石斑鱼 ×1 | 碗（推断） | 200 | 1 | [`cooking/steamed_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cooking/steamed_grouper.json) |
| 生鲷鱼 ＋ 葱花 ×2 | 清蒸鲷鱼 ×1 | 碗（推断） | 200 | 0.6 | [`cooking/steamed_sea_bream`](../../src/main/resources/data/aquatic_delight/recipes/cooking/steamed_sea_bream.json) |
| 生石斑鱼 ＋ 糖 ×2 ＋ 番茄 | 糖醋石斑鱼 ×1 | 碗（推断） | 200 | 1 | [`cooking/sweet_and_sour_grouper`](../../src/main/resources/data/aquatic_delight/recipes/cooking/sweet_and_sour_grouper.json) |
| 生鲷鱼 ＋ 稻米（生米） ＋ 昆布高汤 | 鲷鱼饭 ×1 | 碗（推断） | 200 | 1 | [`cooking/tai_meshi`](../../src/main/resources/data/aquatic_delight/recipes/cooking/tai_meshi.json) |
| 面团 ＋ 乌贼须 ＋ 鸡蛋 ＋ 葱花 ＋ 木鱼花 | 章鱼烧 ×2 | — | 200 | 0.8 | [`cooking/takoyaki`](../../src/main/resources/data/aquatic_delight/recipes/cooking/takoyaki.json) |
| 生意面 ＋ （蓝鳍金枪鱼片 或 鲣鱼片） ＋ 番茄 ＋ 洋葱 | 金枪鱼意面 ×1 | 碗 | 200 | 0.8 | [`cooking/tuna_pasta`](../../src/main/resources/data/aquatic_delight/recipes/cooking/tuna_pasta.json) |
| 稻米（生米） ＋ 蟹黄 ＋ 生雪蟹腿 ＋ 海胆黄 ＋ 木鱼花 ＋ 葱花 | 味极炒饭 ×1 | 碗 | 400 | 2 | [`cooking/ultimate_umami_fried_rice`](../../src/main/resources/data/aquatic_delight/recipes/cooking/ultimate_umami_fried_rice.json) |

<a id="smelting"></a>

## 熔炉 · 26

| 投入 | 产物 | tick | 经验 | 配方ID |
| --- | --- | --- | --- | --- |
| 生竹轮 | 熟竹轮 ×1 | 200 | 0.2 | [`chikuwa_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/chikuwa_from_smelting.json) |
| 安康鱼片 | 熟安康鱼片 ×1 | 100 | 0.2 | [`cooked_anglerfish_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_anglerfish_slice_from_smelting.json) |
| 梭鱼段 | 熟梭鱼段 ×1 | 100 | 0.2 | [`cooked_barracuda_cut_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_barracuda_cut_from_smelting.json) |
| 蓝鳍金枪鱼片 | 熟蓝鳍金枪鱼片 ×1 | 100 | 0.2 | [`cooked_bluefin_tuna_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_bluefin_tuna_slice_from_smelting.json) |
| 生蟹肉 | 熟蟹肉 ×1 | 100 | 0.2 | [`cooked_crab_meat_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_crab_meat_from_smelting.json) |
| 乌贼须 | 熟乌贼须 ×1 | 100 | 0.2 | [`cooked_cuttlefish_tentacles_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_cuttlefish_tentacles_from_smelting.json) |
| 生鱼丸 | 熟鱼丸 ×1 | 200 | 0.2 | [`cooked_fish_ball_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_ball_from_smelting.json) |
| 生鱼糜 | 熟鱼糜 ×1 | 200 | 0.2 | [`cooked_fish_paste_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_paste_from_smelting.json) |
| 石斑鱼片 | 熟石斑鱼片 ×1 | 100 | 0.2 | [`cooked_grouper_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_grouper_slice_from_smelting.json) |
| 带鱼段 | 熟带鱼段 ×1 | 100 | 0.2 | [`cooked_hairtail_cut_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_hairtail_cut_from_smelting.json) |
| 青花鱼片 | 熟青花鱼片 ×1 | 100 | 0.2 | [`cooked_mackerel_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_mackerel_slice_from_smelting.json) |
| 鹦嘴鱼片 | 熟鹦嘴鱼片 ×1 | 100 | 0.2 | [`cooked_parrotfish_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_parrotfish_slice_from_smelting.json) |
| 旗鱼片 | 熟旗鱼片 ×1 | 100 | 0.2 | [`cooked_sailfish_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sailfish_slice_from_smelting.json) |
| 鲷鱼片 | 熟鲷鱼片 ×1 | 100 | 0.2 | [`cooked_sea_bream_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sea_bream_slice_from_smelting.json) |
| 鲨鱼片 | 熟鲨鱼片 ×1 | 100 | 0.2 | [`cooked_shark_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_shark_slice_from_smelting.json) |
| 鲣鱼片 | 熟鲣鱼片 ×1 | 100 | 0.2 | [`cooked_skipjack_tuna_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_skipjack_tuna_slice_from_smelting.json) |
| 犬牙鱼片 | 熟犬牙鱼片 ×1 | 100 | 0.2 | [`cooked_toothfish_slice_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/cooked_toothfish_slice_from_smelting.json) |
| 生梭鱼串 | 烤梭鱼串 ×1 | 200 | 0.35 | [`grilled_barracuda_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_barracuda_skewer_from_smelting.json) |
| 生乌贼串 | 烤乌贼串 ×1 | 200 | 0.35 | [`grilled_cuttlefish_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_cuttlefish_skewer_from_smelting.json) |
| 鱼丸串 | 烤鱼丸串 ×1 | 200 | 0.35 | [`grilled_fish_ball_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_ball_skewer_from_smelting.json) |
| 生鱼串 | 烤鱼串 ×1 | 200 | 0.35 | [`grilled_fish_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_skewer_from_smelting.json) |
| 生带鱼串 | 烤带鱼串 ×1 | 200 | 0.35 | [`grilled_hairtail_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_hairtail_skewer_from_smelting.json) |
| 生鲷鱼串 | 烤鲷鱼串 ×1 | 200 | 0.35 | [`grilled_sea_bream_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_sea_bream_skewer_from_smelting.json) |
| 生鲣鱼串 | 烤鲣鱼串 ×1 | 200 | 0.35 | [`grilled_skipjack_tuna_skewer_from_smelting`](../../src/main/resources/data/aquatic_delight/recipes/grilled_skipjack_tuna_skewer_from_smelting.json) |
| 生鳕鱼片 | 熟鳕鱼片 ×1 | 100 | 0.35 | [`farmersdelight:cooked_cod_slice`](../../src/main/resources/data/farmersdelight/recipes/cooked_cod_slice.json) |
| 生鲑鱼片 | 熟鲑鱼片 ×1 | 100 | 0.35 | [`farmersdelight:cooked_salmon_slice`](../../src/main/resources/data/farmersdelight/recipes/cooked_salmon_slice.json) |

<a id="smoking"></a>

## 烟熏炉 · 27

| 投入 | 产物 | tick | 经验 | 配方ID |
| --- | --- | --- | --- | --- |
| 生竹轮 | 熟竹轮 ×1 | 100 | 0.2 | [`chikuwa_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/chikuwa_from_smoking.json) |
| 安康鱼片 | 熟安康鱼片 ×1 | 50 | 0.2 | [`cooked_anglerfish_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_anglerfish_slice_from_smoking.json) |
| 梭鱼段 | 熟梭鱼段 ×1 | 50 | 0.2 | [`cooked_barracuda_cut_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_barracuda_cut_from_smoking.json) |
| 蓝鳍金枪鱼片 | 熟蓝鳍金枪鱼片 ×1 | 50 | 0.2 | [`cooked_bluefin_tuna_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_bluefin_tuna_slice_from_smoking.json) |
| 生蟹肉 | 熟蟹肉 ×1 | 50 | 0.2 | [`cooked_crab_meat_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_crab_meat_from_smoking.json) |
| 乌贼须 | 熟乌贼须 ×1 | 50 | 0.2 | [`cooked_cuttlefish_tentacles_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_cuttlefish_tentacles_from_smoking.json) |
| 生鱼丸 | 熟鱼丸 ×1 | 100 | 0.2 | [`cooked_fish_ball_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_ball_from_smoking.json) |
| 生鱼糜 | 熟鱼糜 ×1 | 100 | 0.2 | [`cooked_fish_paste_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_paste_from_smoking.json) |
| 石斑鱼片 | 熟石斑鱼片 ×1 | 50 | 0.2 | [`cooked_grouper_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_grouper_slice_from_smoking.json) |
| 带鱼段 | 熟带鱼段 ×1 | 50 | 0.2 | [`cooked_hairtail_cut_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_hairtail_cut_from_smoking.json) |
| 青花鱼片 | 熟青花鱼片 ×1 | 50 | 0.2 | [`cooked_mackerel_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_mackerel_slice_from_smoking.json) |
| 鹦嘴鱼片 | 熟鹦嘴鱼片 ×1 | 50 | 0.2 | [`cooked_parrotfish_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_parrotfish_slice_from_smoking.json) |
| 旗鱼片 | 熟旗鱼片 ×1 | 50 | 0.2 | [`cooked_sailfish_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sailfish_slice_from_smoking.json) |
| 鲷鱼片 | 熟鲷鱼片 ×1 | 50 | 0.2 | [`cooked_sea_bream_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sea_bream_slice_from_smoking.json) |
| 鲨鱼片 | 熟鲨鱼片 ×1 | 50 | 0.2 | [`cooked_shark_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_shark_slice_from_smoking.json) |
| 鲣鱼片 | 熟鲣鱼片 ×1 | 50 | 0.2 | [`cooked_skipjack_tuna_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_skipjack_tuna_slice_from_smoking.json) |
| 犬牙鱼片 | 熟犬牙鱼片 ×1 | 50 | 0.2 | [`cooked_toothfish_slice_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_toothfish_slice_from_smoking.json) |
| 熟鲣鱼 | 鲣鱼干 ×1 | 400 | 0.5 | [`dried_bonito_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/dried_bonito_from_smoking.json) |
| 生梭鱼串 | 烤梭鱼串 ×1 | 100 | 0.35 | [`grilled_barracuda_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_barracuda_skewer_from_smoking.json) |
| 生乌贼串 | 烤乌贼串 ×1 | 100 | 0.35 | [`grilled_cuttlefish_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_cuttlefish_skewer_from_smoking.json) |
| 鱼丸串 | 烤鱼丸串 ×1 | 100 | 0.35 | [`grilled_fish_ball_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_ball_skewer_from_smoking.json) |
| 生鱼串 | 烤鱼串 ×1 | 100 | 0.35 | [`grilled_fish_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_skewer_from_smoking.json) |
| 生带鱼串 | 烤带鱼串 ×1 | 100 | 0.35 | [`grilled_hairtail_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_hairtail_skewer_from_smoking.json) |
| 生鲷鱼串 | 烤鲷鱼串 ×1 | 100 | 0.35 | [`grilled_sea_bream_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_sea_bream_skewer_from_smoking.json) |
| 生鲣鱼串 | 烤鲣鱼串 ×1 | 100 | 0.35 | [`grilled_skipjack_tuna_skewer_from_smoking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_skipjack_tuna_skewer_from_smoking.json) |
| 生鳕鱼片 | 熟鳕鱼片 ×1 | 50 | 0.35 | [`farmersdelight:cooked_cod_slice_from_smoking`](../../src/main/resources/data/farmersdelight/recipes/cooked_cod_slice_from_smoking.json) |
| 生鲑鱼片 | 熟鲑鱼片 ×1 | 50 | 0.35 | [`farmersdelight:cooked_salmon_slice_from_smoking`](../../src/main/resources/data/farmersdelight/recipes/cooked_salmon_slice_from_smoking.json) |

<a id="campfire_cooking"></a>

## 营火 · 26

| 投入 | 产物 | tick | 经验 | 配方ID |
| --- | --- | --- | --- | --- |
| 生竹轮 | 熟竹轮 ×1 | 600 | 0 | [`chikuwa_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/chikuwa_from_campfire_cooking.json) |
| 安康鱼片 | 熟安康鱼片 ×1 | 300 | 0 | [`cooked_anglerfish_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_anglerfish_slice_from_campfire_cooking.json) |
| 梭鱼段 | 熟梭鱼段 ×1 | 300 | 0 | [`cooked_barracuda_cut_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_barracuda_cut_from_campfire_cooking.json) |
| 蓝鳍金枪鱼片 | 熟蓝鳍金枪鱼片 ×1 | 300 | 0 | [`cooked_bluefin_tuna_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_bluefin_tuna_slice_from_campfire_cooking.json) |
| 生蟹肉 | 熟蟹肉 ×1 | 300 | 0 | [`cooked_crab_meat_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_crab_meat_from_campfire_cooking.json) |
| 乌贼须 | 熟乌贼须 ×1 | 300 | 0 | [`cooked_cuttlefish_tentacles_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_cuttlefish_tentacles_from_campfire_cooking.json) |
| 生鱼丸 | 熟鱼丸 ×1 | 600 | 0 | [`cooked_fish_ball_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_ball_from_campfire_cooking.json) |
| 生鱼糜 | 熟鱼糜 ×1 | 600 | 0 | [`cooked_fish_paste_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_fish_paste_from_campfire_cooking.json) |
| 石斑鱼片 | 熟石斑鱼片 ×1 | 300 | 0 | [`cooked_grouper_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_grouper_slice_from_campfire_cooking.json) |
| 带鱼段 | 熟带鱼段 ×1 | 300 | 0 | [`cooked_hairtail_cut_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_hairtail_cut_from_campfire_cooking.json) |
| 青花鱼片 | 熟青花鱼片 ×1 | 300 | 0 | [`cooked_mackerel_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_mackerel_slice_from_campfire_cooking.json) |
| 鹦嘴鱼片 | 熟鹦嘴鱼片 ×1 | 300 | 0 | [`cooked_parrotfish_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_parrotfish_slice_from_campfire_cooking.json) |
| 旗鱼片 | 熟旗鱼片 ×1 | 300 | 0 | [`cooked_sailfish_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sailfish_slice_from_campfire_cooking.json) |
| 鲷鱼片 | 熟鲷鱼片 ×1 | 300 | 0 | [`cooked_sea_bream_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_sea_bream_slice_from_campfire_cooking.json) |
| 鲨鱼片 | 熟鲨鱼片 ×1 | 300 | 0 | [`cooked_shark_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_shark_slice_from_campfire_cooking.json) |
| 鲣鱼片 | 熟鲣鱼片 ×1 | 300 | 0 | [`cooked_skipjack_tuna_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_skipjack_tuna_slice_from_campfire_cooking.json) |
| 犬牙鱼片 | 熟犬牙鱼片 ×1 | 300 | 0 | [`cooked_toothfish_slice_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/cooked_toothfish_slice_from_campfire_cooking.json) |
| 生梭鱼串 | 烤梭鱼串 ×1 | 600 | 0 | [`grilled_barracuda_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_barracuda_skewer_from_campfire_cooking.json) |
| 生乌贼串 | 烤乌贼串 ×1 | 600 | 0 | [`grilled_cuttlefish_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_cuttlefish_skewer_from_campfire_cooking.json) |
| 鱼丸串 | 烤鱼丸串 ×1 | 600 | 0 | [`grilled_fish_ball_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_ball_skewer_from_campfire_cooking.json) |
| 生鱼串 | 烤鱼串 ×1 | 600 | 0 | [`grilled_fish_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_fish_skewer_from_campfire_cooking.json) |
| 生带鱼串 | 烤带鱼串 ×1 | 600 | 0 | [`grilled_hairtail_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_hairtail_skewer_from_campfire_cooking.json) |
| 生鲷鱼串 | 烤鲷鱼串 ×1 | 600 | 0 | [`grilled_sea_bream_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_sea_bream_skewer_from_campfire_cooking.json) |
| 生鲣鱼串 | 烤鲣鱼串 ×1 | 600 | 0 | [`grilled_skipjack_tuna_skewer_from_campfire_cooking`](../../src/main/resources/data/aquatic_delight/recipes/grilled_skipjack_tuna_skewer_from_campfire_cooking.json) |
| 生鳕鱼片 | 熟鳕鱼片 ×1 | 300 | 0.35 | [`farmersdelight:cooked_cod_slice_from_campfire_cooking`](../../src/main/resources/data/farmersdelight/recipes/cooked_cod_slice_from_campfire_cooking.json) |
| 生鲑鱼片 | 熟鲑鱼片 ×1 | 300 | 0.35 | [`farmersdelight:cooked_salmon_slice_from_campfire_cooking`](../../src/main/resources/data/farmersdelight/recipes/cooked_salmon_slice_from_campfire_cooking.json) |

## 外部物品对照

| 名称 | 完整ID |
| --- | --- |
| 熟安康鱼 | `aquatic_expansion:cooked_anglerfish` |
| 熟梭子鱼 | `aquatic_expansion:cooked_barracuda` |
| 熟乌贼 | `aquatic_expansion:cooked_cuttlefish` |
| 熟石斑鱼 | `aquatic_expansion:cooked_grouper` |
| 熟石斑鱼排 | `aquatic_expansion:cooked_grouper_fillet` |
| 熟带鱼 | `aquatic_expansion:cooked_hairtail` |
| 熟雪蟹腿 | `aquatic_expansion:cooked_king_crab_leg` |
| 熟青花鱼 | `aquatic_expansion:cooked_mackerel` |
| 熟鹦嘴鱼 | `aquatic_expansion:cooked_parrotfish` |
| 熟旗鱼排 | `aquatic_expansion:cooked_sailfish_fillet` |
| 熟鲷鱼 | `aquatic_expansion:cooked_sea_bream` |
| 熟鲨鱼排 | `aquatic_expansion:cooked_shark_steak` |
| 熟鲣鱼 | `aquatic_expansion:cooked_skipjack_tuna` |
| 熟犬牙鱼排 | `aquatic_expansion:cooked_toothfish_fillet` |
| 熟热带鱼 | `aquatic_expansion:cooked_tropical_fish` |
| 熟蓝鳍金枪鱼排 | `aquatic_expansion:cooked_tuna_steak` |
| 乌贼骨 | `aquatic_expansion:cuttlebone` |
| 生安康鱼 | `aquatic_expansion:raw_anglerfish` |
| 生梭子鱼 | `aquatic_expansion:raw_barracuda` |
| 生黄道蟹 | `aquatic_expansion:raw_brown_crab` |
| 生乌贼 | `aquatic_expansion:raw_cuttlefish` |
| 生石斑鱼 | `aquatic_expansion:raw_grouper` |
| 生石斑鱼排 | `aquatic_expansion:raw_grouper_fillet` |
| 生带鱼 | `aquatic_expansion:raw_hairtail` |
| 生雪蟹腿 | `aquatic_expansion:raw_king_crab_leg` |
| 生青花鱼 | `aquatic_expansion:raw_mackerel` |
| 生神仙鱼 | `aquatic_expansion:raw_marine_angelfish` |
| 生牡蛎 | `aquatic_expansion:raw_oyster` |
| 生鹦嘴鱼 | `aquatic_expansion:raw_parrotfish` |
| 生鲷鱼 | `aquatic_expansion:raw_sea_bream` |
| 生海胆 | `aquatic_expansion:raw_sea_urchin` |
| 生鲨鱼排 | `aquatic_expansion:raw_shark_steak` |
| 生鲣鱼 | `aquatic_expansion:raw_skipjack_tuna` |
| 生梭子蟹 | `aquatic_expansion:raw_swimming_crab` |
| 生蓝鳍金枪鱼排 | `aquatic_expansion:raw_tuna_steak` |
| 生旗鱼排 | `aquatic_expansion:sailfish_fillet` |
| 海铂金锭 | `aquatic_expansion:sea_platinum_ingot` |
| 生犬牙鱼排 | `aquatic_expansion:toothfish_fillet` |
| 卷心菜叶 | `farmersdelight:cabbage_leaf` |
| 生鳕鱼片 | `farmersdelight:cod_slice` |
| 熟鳕鱼片 | `farmersdelight:cooked_cod_slice` |
| 米饭 | `farmersdelight:cooked_rice` |
| 熟鲑鱼片 | `farmersdelight:cooked_salmon_slice` |
| 奶瓶 | `farmersdelight:milk_bottle` |
| 洋葱 | `farmersdelight:onion` |
| 生意面 | `farmersdelight:raw_pasta` |
| 稻米（生米） | `farmersdelight:rice` |
| 生鲑鱼片 | `farmersdelight:salmon_slice` |
| 番茄 | `farmersdelight:tomato` |
| 面团 | `farmersdelight:wheat_dough` |
| 竹子 | `minecraft:bamboo` |
| 甜菜根 | `minecraft:beetroot` |
| 骨粉 | `minecraft:bone_meal` |
| 碗 | `minecraft:bowl` |
| 面包 | `minecraft:bread` |
| 胡萝卜 | `minecraft:carrot` |
| 生鳕鱼 | `minecraft:cod` |
| 干海带 | `minecraft:dried_kelp` |
| 鸡蛋 | `minecraft:egg` |
| 铁锭 | `minecraft:iron_ingot` |
| 铁粒 | `minecraft:iron_nugget` |
| 奶桶 | `minecraft:milk_bucket` |
| 马铃薯 | `minecraft:potato` |
| 生鲑鱼 | `minecraft:salmon` |
| 木棍 | `minecraft:stick` |
| 线 | `minecraft:string` |
| 糖 | `minecraft:sugar` |
| 热带鱼 | `minecraft:tropical_fish` |
<!-- /content -->
