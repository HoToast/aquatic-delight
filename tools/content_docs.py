"""Refresh docs/content tables from the two source trees. Python >=3.11, no game or jars needed."""
import argparse
import json
import re
import sys
import tomllib
from collections import Counter, defaultdict
from decimal import Decimal
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs/content"
FORGE = ROOT / "src/main"
NEO = ROOT / "neoforge-1.21.1/src/main"
AD = "aquatic_delight:"
FILES = "README ingredients dishes recipes crops equipment tags compatibility".split()
CROPS = {"scallion", "chopped_scallions", "wasabi", "wasabi_paste", "wild_scallions", "wild_wasabi"}
GEAR = {"fish_basket", "sea_platinum_knife", "meat_mallet"}
EXTRA = {
    "minecraft": "bamboo 竹子 beetroot 甜菜根 bone_meal 骨粉 bowl 碗 bread 面包 carrot 胡萝卜 "
                 "cod 生鳕鱼 dried_kelp 干海带 egg 鸡蛋 iron_ingot 铁锭 iron_nugget 铁粒 potato 马铃薯 "
                 "salmon 生鲑鱼 stick 木棍 string 线 sugar 糖 tropical_fish 热带鱼 milk_bucket 奶桶",
    "farmersdelight": "cabbage 卷心菜 cabbage_leaf 卷心菜叶 cod_slice 生鳕鱼片 cooked_cod_slice 熟鳕鱼片 "
                      "cooked_rice 米饭 cooked_salmon_slice 熟鲑鱼片 onion 洋葱 raw_pasta 生意面 rice 稻米（生米） "
                      "salmon_slice 生鲑鱼片 tomato 番茄 wheat_dough 面团 milk_bottle 奶瓶",
    "aquatic_expansion": "cuttlebone 乌贼骨 sea_platinum_ingot 海铂金锭 sailfish_fillet 生旗鱼排 "
                         "toothfish_fillet 生犬牙鱼排 raw_oyster 生牡蛎",
}
FISH = ("anglerfish 安康鱼 barracuda 梭子鱼 cuttlefish 乌贼 grouper 石斑鱼 grouper_fillet 石斑鱼排 "
        "hairtail 带鱼 king_crab_leg 雪蟹腿 mackerel 青花鱼 parrotfish 鹦嘴鱼 sailfish_fillet 旗鱼排 "
        "sea_bream 鲷鱼 shark_steak 鲨鱼排 skipjack_tuna 鲣鱼 toothfish_fillet 犬牙鱼排 tropical_fish 热带鱼 "
        "tuna_steak 蓝鳍金枪鱼排 brown_crab 黄道蟹 catfish 鲶鱼 marine_angelfish 神仙鱼 sea_urchin 海胆 "
        "sturgeon 鲟鱼 swimming_crab 梭子蟹")
BIOMES = ("plains 平原 sunflower_plains 向日葵平原 meadow 草甸 forest 森林 birch_forest 白桦森林 "
          "flower_forest 繁花森林 cherry_grove 樱花树林 taiga 针叶林 river 河流 old_growth_pine_taiga "
          "原始松木针叶林 old_growth_spruce_taiga 原始云杉针叶林 lush_caves 繁茂洞穴")


def pairs(text):
    seq = iter(text.split())
    return dict(zip(seq, seq, strict=True))


def read(path):
    return path.read_text(encoding="utf-8-sig")


def load(path):
    return json.loads(read(path))


def require(ok, message):
    if not ok:
        raise ValueError(message)


def link(label, path):
    return f"[{label}](../../{path.relative_to(ROOT).as_posix()})"


def table(header, rows):
    def row(cells):
        return "| " + " | ".join(str(x).replace("|", r"\|") for x in cells) + " |"
    labels = header.split()
    return "\n".join([row(labels), row(["---"] * len(labels)), *(row(x) for x in rows)])


def shared(f, n, label):
    if f != n:
        keys = [k for k in f.keys() | n.keys() if f.get(k) != n.get(k)]
        raise ValueError(f"两端{label}不一致，请核实或分别记录：{sorted(keys)[:12]}")
    return f


def food_data(java):
    # Parse only the project's known registration helpers. Refuse unclassified factories.
    code = read(java / "registry/ModItems.java")
    fields = re.findall(r'(?:RegistryObject<Item>|DeferredHolder<Item, Item>)\s+\w+\s*=\s*([^;]+);', code)
    require("stacksTo(16).craftRemainder(Items.BOWL)" in code and
            re.search(r"nutrition\(nutrition\).saturationMod(?:ifier)?\(0\.8F\)", code) and
            re.search(r"nutrition\(nutrition\).saturationMod(?:ifier)?\(0\.3F\)", code),
            "公共食物属性或餐具变更，请同步更新文档解析")
    items = {}
    for call in fields:
        match = re.match(r'(fish|registerFood|meal|ITEMS\.register)\("(\w+)",\s*(.+)', call, re.S)
        require(match, f"新物品工厂需补充解析：{call}")
        kind, key, args = match.groups()
        require(key not in items, f"重复注册 {key}")
        effects = []
        points, mod = 0, "0"
        if kind == "ITEMS.register":
            require(key in CROPS | GEAR | {"dried_bonito", "bonito_flakes"}, f"需给 {key} 指定类型与属性")
            if food := re.search(r'food\((\d+)\)', args):
                points, mod = int(food[1]), "0.3"
        elif kind == "meal":
            values = re.match(r'(\d+),\s*(\d+),\s*(\d+)', args)
            require(values, f"无法解析料理 {key}")
            points, nourishment, comfort = map(int, values.groups())
            mod = next(iter(re.findall(r'saturationMod(?:ifier)?\(([\d.]+)F\)', args)), "0.8")
            if nourishment:
                effects.append(f"营养均衡Ⅰ {nourishment}")
            if comfort:
                effects.append(f"舒适Ⅰ {comfort}")
            names = {"REGENERATION": "生命恢复", "DAMAGE_RESISTANCE": "抗性提升", "LUCK": "幸运"}
            extras = re.findall(r'MobEffects\.(\w+),\s*(\d+)(?:,\s*(\d+))?\),\s*1\.0F', args)
            require(len(extras) == args.count(".effect("), f"未知效果或概率 {key}")
            for effect, ticks, level in extras:
                effects.append(f"{names[effect]}{'ⅠⅡⅢⅣⅤ'[int(level or 0)]} {ticks}")
        else:
            points = int(args.split(",")[0].rstrip(")"))
            mod = "0.3" if kind == "fish" else re.search(r',\s*([\d.]+)F', args)[1]
        items[key] = (points, mod, kind == "meal", "、".join(effects) or "—")
    require(len(fields) == code.count("ITEMS.register(") - 3 + len(re.findall(
        r'=\s*(?:fish|registerFood|meal)\("', code)), "请检查新增的注册方式")
    return items


def languages(root, keys):
    assets = root / "resources/assets/aquatic_delight"
    zh, en = (load(assets / f"lang/{lang}.json") for lang in ("zh_cn", "en_us"))
    names = {}
    for k in keys:
        token = ("item." if "item.aquatic_delight." + k in zh else "block.") + "aquatic_delight." + k
        names[k] = (zh[token], en[token])
        require((assets / f"models/item/{k}.json").is_file(), f"缺少物品模型 {k}")
    return names


def definitions(root, folder):
    entries = {}
    for namespace in sorted((root / "resources/data").iterdir()):
        base = namespace / folder
        for path in sorted(base.rglob("*.json")):
            key = path.relative_to(base).with_suffix("").as_posix()
            entries[namespace.name + ":" + key] = path
    return entries


def ingredient(obj):
    if isinstance(obj, list):
        return tuple(map(ingredient, obj))
    if obj.get("type") == "neoforge:compound":
        return ingredient(obj["children"])
    return "#" + obj["tag"] if "tag" in obj else obj["item"]


def stack(obj):
    if isinstance(obj, str):
        return obj, 1, 1
    inner = obj["item"] if isinstance(obj.get("item"), dict) else obj
    return inner.get("id") or inner["item"], inner.get("count", 1), obj.get("chance", 1)


def recipe(path):
    obj = load(path)
    typ = obj["type"].split(":")[1]
    if typ == "crafting_shaped":
        raw = [obj["key"][k] for k in "".join(obj["pattern"]) if k != " "]
    elif "ingredient" in obj:
        raw = [obj["ingredient"]]
    else:
        raw = obj["ingredients"]
    inputs = tuple(map(ingredient, raw))
    outputs = obj["result"]
    if not isinstance(outputs, list):
        outputs = [outputs]
    if typ == "cutting":
        tool = obj["tool"]
        if tool == {"tag": "aquatic_delight:meat_mallets"}:
            typ = "mallet"
        else:
            require(isinstance(tool, list) and {v.get("action") or v.get("tag") for v in tool} ==
                    {"knife_dig", "farmersdelight:tools/knives", "c:tools/knife" if "neoforge-1.21.1" in path.parts
                     else "forge:tools/knives"}, f"需记录新的工具条件 {path}")
    return (typ, inputs, tuple(map(stack, outputs)), tuple(obj.get("pattern", [])),
            obj.get("cookingtime"), obj.get("experience"), stack(obj["container"]) if "container" in obj else None)


def tags(root, folder):
    result = {}
    for key, path in definitions(root, "tags/" + folder).items():
        data = load(path)
        require(not data.get("replace"), f"请说明覆盖标签 {path}")
        result[key] = [v if isinstance(v, str) else v["id"] + ("" if v.get("required", True) else "？")
                       for v in data["values"]]
    return result


def config(root):
    props = dict(line.split("=", 1) for line in read(root.parents[1]/"gradle.properties").splitlines()
                 if "=" in line and not line.startswith("#"))
    raw = read(next((root / "resources/META-INF").glob("*mods.toml")))
    meta = tomllib.loads(re.sub(r'\$\{(\w+)\}', lambda m: props[m[1]], raw))
    deps = {dep["modId"]: dep["versionRange"] for dep in meta["dependencies"]["aquatic_delight"]}
    return props, deps


def render():
    fj, nj = [root / "java/aquaticdelight" for root in (FORGE, NEO)]
    fr, nr = [root / "resources/data/aquatic_delight" for root in (FORGE, NEO)]
    items = shared(food_data(fj), food_data(nj), "物品属性")
    names = shared(languages(FORGE, items), languages(NEO, items), "物品名称")
    zh = load(FORGE / "resources/assets/aquatic_delight/lang/zh_cn.json")
    local = {AD + k: v[0] for k, v in names.items()}
    labels = {ns + ":" + k: v for ns, words in EXTRA.items() for k, v in pairs(words).items()}
    for key, value in pairs(FISH).items():
        labels["aquatic_expansion:raw_" + key] = "生" + value
        labels["aquatic_expansion:cooked_" + key] = "熟" + value
    labels.update(local)
    ids = definitions(FORGE, "recipes")
    neo_ids = definitions(NEO, "recipe")
    recipes = {k: recipe(p) for k, p in ids.items()}
    # NeoForge represents the two milk alternatives as a compound ingredient.
    milk = ("minecraft:milk_bucket", "farmersdelight:milk_bottle")
    canonical = {k: (t, tuple(milk if a == "#forge:milk" else a for a in args), *more)
                 for k, (t, args, *more) in recipes.items()}
    shared(canonical, {k: recipe(p) for k, p in neo_ids.items()}, "配方")
    cat = shared(load(fr/"fish_basket/categories.json"), load(nr/"fish_basket/categories.json"), "鱼篓配置")
    pages = defaultdict(list)
    capacities = {}
    for group in cat["categories"]:
        title = zh[group["name"]]
        for value in group["items"]:
            entry = {"item": value} if isinstance(value, str) else value
            key = entry["item"]
            require(key not in capacities, f"鱼篓重复物品 {key}")
            capacities[key] = entry.get("capacity", group.get("capacity", 64))
            pages[title].append((key, entry.get("optional", False)))
    ft = tags(FORGE, "items")
    nt = tags(NEO, "item")
    snow = load(FORGE / "resources/snow_crab/data/aquatic_delight/tags/items/raw_crab_meat.json")
    ft[AD+"raw_crab_meat"] += snow["values"]
    shared({k:v for k,v in ft.items() if not k.startswith("forge:")},
           {k:v for k,v in nt.items() if not k.startswith("c:")}, "物品标签")
    bt = shared(tags(FORGE, "blocks"), tags(NEO, "block"), "方块标签")
    biomes = shared(tags(FORGE, "worldgen/biome"), tags(NEO, "worldgen/biome"), "群系标签")
    fp, fd = config(FORGE)
    np, nd = config(NEO)
    data = {}
    outputs = defaultdict(list)
    methods = {"cutting":"厨刀", "mallet":"肉槌", "crafting_shaped":"有序合成", "crafting_shapeless":"无序合成",
               "cooking":"烹饪锅", "smelting":"熔炉", "smoking":"烟熏炉", "campfire_cooking":"营火"}
    for rid, (kind, args, results, *_) in recipes.items():
        for k, _, _ in results:
            require(not k.startswith(AD) or k in local, f"未注册的产物 {k}")
            outputs[k].append((rid, methods[kind]))

    for key, values in ft.items():
        for value in values:
            token = value.removesuffix("？")
            if token.startswith("#"+AD):
                require(token[1:] in ft, f"标签 {key} 缺少嵌套标签 {token}")
            elif token.startswith(AD):
                require(token in local, f"标签 {key} 包含未注册的物品 {token}")

    def show(k):
        require(k in labels, f"请补齐物品名称 {k}")
        return labels[k]

    def input_text(k):
        if isinstance(k, tuple):
            return "（" + " 或 ".join(map(input_text, k)) + "）"
        if k.startswith("#"):
            require(not k.startswith("#"+AD) or k[1:] in ft, f"未定义的标签 {k}")
            return "牛奶选项" if k == "#forge:milk" else f"`#{k.removeprefix('#'+AD)}`"
        require(not k.startswith(AD) or k in local, f"未注册的原料 {k}")
        return show(k)

    def amount(name, count):
        return name if count == 1 else f"{name} ×{count}"

    def result_text(results):
        return " ＋ ".join(f"{show(k)} ×{q}" + (f"（{p*100:g}%）" if p != 1 else "") for k,q,p in results)

    def recipe_link(rid):
        return link("`" + rid.removeprefix(AD) + "`", ids[rid])

    def how(key):
        if key in ("scallion","wasabi"):
            return "野采、种植"
        if key.startswith("wild_"):
            return "剪刀采集"
        sources = outputs[AD+key]
        require(sources, f"没有获取配方，请记录来源 {key}")
        stats = Counter(method for _,method in sources)
        if set(stats) >= {"熔炉","烟熏炉","营火"}:
            for device in ("熔炉","烟熏炉","营火"):
                del stats[device]
            stats["三种加热"] = 1
        anchors = {label: code for code,label in methods.items()}
        anchors["三种加热"] = "smelting"
        return "、".join(f"[{method}](recipes.md#{anchors[method]})" for method in stats)

    def name_cell(k):
        assets = Path("resources/assets/aquatic_delight")
        model = assets / f"models/item/{k}.json"
        layers = [load(root/model).get("textures", {}).get("layer0") for root in (FORGE, NEO)]
        require(layers[0] and layers[0] == layers[1] and layers[0].startswith(AD),
                f"请核对物品模型图层 {k}")
        texture = assets / "textures" / (layers[0].removeprefix(AD) + ".png")
        require((NEO/texture).is_file(), f"NeoForge 缺少贴图 {texture}")
        return "!" + link("", FORGE/texture) + " " + names[k][0]

    def section(k):
        if k in GEAR:
            return "工具与鱼篓"
        if k in CROPS:
            return "种植与调味"
        if k.endswith(("_slice","_cut")):
            return "熟鱼片与鱼段" if k.startswith("cooked_") else "生鱼片与鱼段"
        if k in {"fish_paste","cooked_fish_paste","fish_ball","cooked_fish_ball","raw_chikuwa","chikuwa",
                 "narutomaki","fish_tofu","satsuma_age","fish_dumplings"}:
            return "鱼糜与加工食品"
        if k in {"cuttlefish_tentacles","cooked_cuttlefish_tentacles","crab_meat","cooked_crab_meat","crab_roe","sea_urchin_roe"}:
            return "乌贼、蟹与海胆"
        if k in {"dried_bonito","bonito_flakes","kombu_dashi"}:
            return "鲣鱼干与汤底"
        if k.endswith("_skewer"):
            return "串烧"
        if k.endswith("_nigiri"):
            return "炙寿司" if k.startswith("aburi_") else "握寿司"
        if k.endswith(("_sushi","_sushi_roll","_maki","_gunkan","_onigiri")) or k == "negitoro":
            return "卷寿司、军舰、葱拌金枪鱼与饭团"
        if k.endswith(("_rice","_meshi","_paella")):
            return "米饭料理"
        if k.endswith(("_noodles","_pasta")) or k == "ramen":
            return "面食"
        if k in {"bouillabaisse","oden","marmitako","seafood_chowder","fish_ball_soup","curry_fish_balls"}:
            return "汤与炖煮"
        if k in {"takoyaki","oyster_omelette","fish_and_chips","tuna_sandwich","tuna_salad"}:
            return "小吃、三明治与沙拉"
        if k.endswith(("_grouper","_sea_bream","_hairtail","_toothfish","_tuna_steak")):
            return "鱼类主菜"
        raise ValueError(f"请在 section() 为 {k} 分配分类")

    groups = defaultdict(list)
    for key in items:
        groups[section(key)].append(key)
    require(GEAR <= items.keys(), "请同步工具与鱼篓清单")
    ing = ["种植与调味","生鱼片与鱼段","熟鱼片与鱼段","鱼糜与加工食品","乌贼、蟹与海胆","鲣鱼干与汤底"]
    dishes = [g for g in groups if g not in ing and g != "工具与鱼篓"]
    for page, sections in (("ingredients", ing), ("dishes", dishes)):
        parts = []
        for group in sections:
            rows = []
            for key in groups[group]:
                hunger, factor, bowl, effects = items[key]
                nutrition = f"{hunger} / {factor} / {2*hunger*Decimal(factor):f}" if hunger else "—"
                if page == "ingredients":
                    tail = str(capacities.get(AD+key, "—"))
                    if effects != "—":
                        tail += " / " + effects
                else:
                    tail = effects
                rows.append([name_cell(key), names[key][1], f"`{key}`", nutrition,
                             "16 / 碗" if bowl else "1 / —" if key == "dried_bonito" else "64 / —", how(key), tail])
            title = "名称 英文 物品ID 饱食/系数/饱和 堆叠/返还 获取 " + ("鱼篓上限/效果（tick）" if page == "ingredients" else "效果与时长（tick）")
            parts.append(f"## {group} · {len(rows)}\n\n" + table(title, rows))
        data[page] = "\n\n".join(parts)

    own = sum(key.startswith(AD) for key in recipes)
    data["overview"] = table("查阅入口 当前收录", [
        ("[基础食材](ingredients.md)", f"{sum(len(groups[g]) for g in ing)} 项，含作物、鱼材、鱼糜制品和汤底"),
        ("[成品料理](dishes.md)", f"{sum(len(groups[g]) for g in dishes)} 项，含生串、寿司、主菜、汤品和主食"),
        ("[工具与鱼篓](equipment.md)", f"{len(GEAR)} 件装备，鱼篓 {len(pages)} 类、{len(capacities)} 个专属格"),
        ("[全部配方](recipes.md)", f"{len(recipes)} 项，含 {own} 项自有配方及 {len(recipes)-own} 项前置配方覆盖"),
        ("[作物与自然生成](crops.md)", f"{len(biomes)} 组野生植株生成配置，含栽培、采集与堆肥"),
        ("[标签字典](tags.md)", f"{len(ft)} 个物品标签、{len(bt)} 个方块标签、{len(biomes)} 个群系标签（按单端计）"),
        ("[版本兼容](compatibility.md)", f"Forge {fp['minecraft_version']} 与 NeoForge {np['minecraft_version']} 的依赖及差异"),
    ]) + (f"\n\n两端共用 **{len(items)} 个物品 ID**，其中 **{sum(bool(x[0]) for x in items.values())} 种可食用**，"
          f"**{sum(x[2] for x in items.values())} 种食用后返碗**。食材、料理和装备三表互斥，作物页另述同名方块。"
          f"当前项目版本为 Forge `{fp['mod_version']}`、NeoForge `{np['mod_version']}`。")

    sections = []
    foreign = set()
    for method, title in methods.items():
        rows = []
        for rid, (kind, args, results, pattern, ticks, xp, container) in sorted(recipes.items()):
            if kind != method:
                continue
            for val in [*args, *(k for k,q,p in results)]:
                for key in (val if isinstance(val, tuple) else (val,)):
                    if not key.startswith((AD,"#")):
                        foreign.add(key)
            raw = " ＋ ".join(amount(input_text(a), q) for a,q in Counter(args).items())
            if rid == AD+"cutting/dried_bonito":
                raw += "（扣 1 耐久）"
            if pattern:
                legend = load(ids[rid])["key"]
                raw += "<br>`" + " / ".join(line.replace(" ", "·") for line in pattern) + "` " + "、".join(
                    k + "=" + input_text(ingredient(v)) for k,v in legend.items())
            row = [raw, result_text(results)]
            if kind == "cooking":
                key = results[0][0].removeprefix(AD)
                row += [show(container[0]) if container else "碗（推断）" if items[key][2] else "—"]
            if ticks is not None:
                row += [ticks, f"{xp:g}"]
            row += [recipe_link(rid)]
            rows.append(row)
        time = " tick 经验" if method in ("smelting","campfire_cooking","smoking","cooking") else ""
        header = "投入 产物" + (" 盛装" if method == "cooking" else "") + time + " 配方ID"
        sections.append(f'<a id="{method}"></a>\n\n' + f"## {title} · {len(rows)}\n\n" + table(header, rows))
    foreign.update(x for x in capacities if not x.startswith(AD))
    foreign.update(milk)
    sections.append("## 外部物品对照\n\n" + table("名称 完整ID", [(show(k), f"`{k}`") for k in sorted(foreign)]))
    nav = " · ".join(f"[{label}](#{key})" for key, label in methods.items())
    data["recipes"] = nav + "\n\n" + "\n\n".join(sections)
    data["gear"] = table("名称 英文 注册ID 合成材料", [
        (name_cell(k), names[k][1], recipe_link(AD+k), " ＋ ".join(
            amount(input_text(a), q) for a,q in Counter(recipes[AD+k][1]).items())) for k in items if k in GEAR])
    data["basket"] = "\n\n".join(f"### {title} · {len(entries)} 格\n\n" + table("物品 完整ID 配置上限",
        [(show(k) + ("（可选）" if opt else ""), f"`{k}`", capacities[k]) for k,opt in entries])
        for title, entries in pages.items())
    uses = defaultdict(list)
    for rid, (_, args, results, *_) in recipes.items():
        for arg in set(args):
            if isinstance(arg, str) and arg.startswith("#"):
                uses[arg[1:]].append(show(results[0][0]))
    def members(values):
        return "、".join("`" + x.rstrip("？") + "`" + ("（可选）" if x.endswith("？") else "") for x in values)
    data["tags"] = table("物品标签 直接成员或嵌套标签 配方直接产物", [
        (f"`#{k}`", members(ft[k]), "、".join(dict.fromkeys(uses[k])) or
         ("肉槌工具条件" if k.endswith("meat_mallets") else "—")) for k in sorted(ft) if k.startswith(AD)])
    data["other_tags"] = table("范围 物品标签 本模组写入", [
        (label, f"`#{k}`", members(vals)) for label, group, prefix in
        [("两端",ft,("curios:","minecraft:","farmersdelight:")),("Forge",ft,"forge:"),("NeoForge",nt,"c:")]
        for k,vals in sorted(group.items()) if k.startswith(prefix)])
    data["block_tags"] = table("方块标签 本模组写入", [(f"`#{k}`", members(v)) for k,v in sorted(bt.items())])
    data["biomes"] = table("群系标签 包含群系", [(f"`#{k}`", members(v)) for k,v in sorted(biomes.items())])
    worlds = []
    for path in sorted((fr/"worldgen/configured_feature").glob("*.json")):
        key = path.stem
        config_path = path.relative_to(fr)
        placed_path = Path("worldgen/placed_feature") / path.name
        rule = load(path)["config"]
        if "value" in rule["count"]:
            rule["count"].update(rule["count"].pop("value"))
        shared(rule, load(nr/config_path)["config"], key)
        placed = shared(load(fr/placed_path), load(nr/placed_path), key)
        period = next(v["chance"] for v in placed["placement"] if v["type"] == "minecraft:rarity_filter")
        span = rule["count"]
        names_biome = [pairs(BIOMES).get(k.split(":")[1], k) for k in biomes[rule["biomes"][1:]]]
        worlds.append((link("`"+key+"`", path), "、".join(names_biome), link("1/"+str(period), fr/placed_path),
                       f"{span['min_inclusive']}–{span['max_inclusive']}", rule["radius"],
                       rule.get("water_radius","—"), "地下" if rule.get("underground") else "地表"))
    data["worldgen"] = table("配置名 群系 每区块尝试 目标株数 半径 水源半径 定位", worlds)
    compost = {AD + k.lower():float(v) for k,v in re.findall(r'COMPOSTABLES.put\(ModItems\.(\w+).get\(\), ([\d.]+)F\)',
                                                            read(fj/"AquaticDelight.java"))}
    neo_compost = load(nr.parent/"neoforge/data_maps/item/compostables.json")["values"]
    shared(compost, {k:v["chance"] for k,v in neo_compost.items()}, "堆肥")
    data["compost"] = table("物品 注册ID 成功率", [(show(k), f"`{k}`", f"{v:.0%}") for k,v in compost.items()])
    data["versions"] = table("组件 Forge工程 NeoForge工程", [
        ("Minecraft",fp["minecraft_version"],np["minecraft_version"]),
        ("构建加载器",fp["forge_version"],np["neo_version"]),
        ("允许加载器",f"`{fd['forge']}`",f"`{nd['neoforge']}`"),
        ("Java",17,21),
        ("主模组构建版本",fp["aquatic_version"],np["aquatic_version"]),
        ("主模组准入范围",f"`{fd['aquatic_expansion']}`",f"`{nd['aquatic_expansion']}`"),
        ("Farmer’s Delight",f"`{fd['farmersdelight']}`",f"`{nd['farmersdelight']}`"),
        ("Curios 可选",f"`{fd['curios']}`",f"`{nd['curios']}`"),
    ])
    conditions = []
    for rid,path in sorted(ids.items()):
        if cond := load(path).get("conditions"):
            text = ["缺少 `"+v["value"]["item"]+"`" if v["type"]=="forge:not" else "存在 `"+v["item"]+"`" for v in cond]
            conditions.append((recipe_link(rid)," 且 ".join(text)))
    data["conditions"] = table("Forge配方 生效条件", conditions)
    return data


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    flags = parser.add_mutually_exclusive_group(required=True)
    flags.add_argument("--write", action="store_true", help="只替换标记间的表格")
    flags.add_argument("--check", action="store_true", help="只读，过期时退出码为 1")
    args = parser.parse_args()
    tables = render()
    pattern = re.compile(r"(<!-- content:(\w+) -->\n).*?(<!-- /content -->)", re.S)
    changed = {}
    pages = {}
    for page in FILES:
        path = DOCS / (page + ".md")
        old = read(path)
        new = pattern.sub(lambda m: m[1] + tables.pop(m[2]) + "\n" + m[3], old)
        pages[path.name] = new
        if old != new:
            changed[path] = new
    require(not tables, f"缺少表格标记 {list(tables)}")
    for page, text in pages.items():
        for url in re.findall(r'\]\(([^)\n]+)\)', text):
            if "://" in url:
                continue
            file, _, anchor = url.partition("#")
            require((DOCS / file).exists(), f"{page} 无效链接 {url}")
            if anchor and (file or page) in pages:
                require(f'id="{anchor}"' in pages[file or page], f"{page} 无效锚点 {url}")
    if args.write:
        for path, text in changed.items():
            path.write_text(text, encoding="utf-8", newline="\n")
    elif changed:
        sys.exit("文档过期，请运行 --write 并检查说明文字：" + ", ".join(p.name for p in changed))
    print(f"内容文档 {len(FILES)} 页，更新 {len(changed)} 页。")


if __name__ == "__main__":
    try:
        main()
    except (KeyError, ValueError, FileNotFoundError) as exc:
        sys.exit(f"内容检查失败：{exc}")
