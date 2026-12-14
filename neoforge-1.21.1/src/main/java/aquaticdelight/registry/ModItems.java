package aquaticdelight.registry;

import aquaticdelight.AquaticDelight;
import aquaticdelight.item.DriedBonitoItem;
import aquaticdelight.item.MeatMalletItem;
import aquaticexpansion.item.SeaPlatinumTier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.KnifeItem;
import vectorwing.farmersdelight.common.registry.ModEffects;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, AquaticDelight.MOD_ID);

    public static final DeferredHolder<Item, Item> SCALLION = ITEMS.register("scallion",
            () -> new ItemNameBlockItem(ModBlocks.SCALLIONS.get(), food(2)));
    public static final DeferredHolder<Item, Item> CHOPPED_SCALLIONS = ITEMS.register("chopped_scallions",
            () -> new Item(food(1)));
    public static final DeferredHolder<Item, Item> WASABI = ITEMS.register("wasabi",
            () -> new ItemNameBlockItem(ModBlocks.WASABI.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> WASABI_PASTE = ITEMS.register("wasabi_paste",
            () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> WILD_SCALLIONS = ITEMS.register("wild_scallions",
            () -> new BlockItem(ModBlocks.WILD_SCALLIONS.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> WILD_WASABI = ITEMS.register("wild_wasabi",
            () -> new BlockItem(ModBlocks.WILD_WASABI.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> MACKEREL_SLICE = fish("mackerel_slice", 1);
    public static final DeferredHolder<Item, Item> SKIPJACK_TUNA_SLICE = fish("skipjack_tuna_slice", 2);
    public static final DeferredHolder<Item, Item> BLUEFIN_TUNA_SLICE = fish("bluefin_tuna_slice", 3);
    public static final DeferredHolder<Item, Item> SAILFISH_SLICE = fish("sailfish_slice", 2);
    public static final DeferredHolder<Item, Item> SHARK_SLICE = fish("shark_slice", 2);
    public static final DeferredHolder<Item, Item> GROUPER_SLICE = fish("grouper_slice", 2);
    public static final DeferredHolder<Item, Item> SEA_BREAM_SLICE = fish("sea_bream_slice", 1);
    public static final DeferredHolder<Item, Item> PARROTFISH_SLICE = fish("parrotfish_slice", 1);
    public static final DeferredHolder<Item, Item> TOOTHFISH_SLICE = fish("toothfish_slice", 2);
    public static final DeferredHolder<Item, Item> HAIRTAIL_CUT = fish("hairtail_cut", 1);
    public static final DeferredHolder<Item, Item> BARRACUDA_CUT = fish("barracuda_cut", 1);
    public static final DeferredHolder<Item, Item> ANGLERFISH_SLICE = fish("anglerfish_slice", 1);

    public static final java.util.List<DeferredHolder<Item, Item>> FISH_PORTIONS = java.util.List.of(
            MACKEREL_SLICE, SKIPJACK_TUNA_SLICE, BLUEFIN_TUNA_SLICE, SAILFISH_SLICE, SHARK_SLICE, GROUPER_SLICE,
            SEA_BREAM_SLICE, PARROTFISH_SLICE, TOOTHFISH_SLICE, HAIRTAIL_CUT, BARRACUDA_CUT, ANGLERFISH_SLICE);

    public static final DeferredHolder<Item, Item> COOKED_MACKEREL_SLICE = registerFood("cooked_mackerel_slice", 3, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_SKIPJACK_TUNA_SLICE = registerFood("cooked_skipjack_tuna_slice", 4, 0.8F);
    public static final DeferredHolder<Item, Item> COOKED_BLUEFIN_TUNA_SLICE = registerFood("cooked_bluefin_tuna_slice", 5, 0.8F);
    public static final DeferredHolder<Item, Item> COOKED_SAILFISH_SLICE = registerFood("cooked_sailfish_slice", 4, 0.8F);
    public static final DeferredHolder<Item, Item> COOKED_SHARK_SLICE = registerFood("cooked_shark_slice", 4, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_GROUPER_SLICE = registerFood("cooked_grouper_slice", 3, 0.8F);
    public static final DeferredHolder<Item, Item> COOKED_SEA_BREAM_SLICE = registerFood("cooked_sea_bream_slice", 3, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_PARROTFISH_SLICE = registerFood("cooked_parrotfish_slice", 3, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_TOOTHFISH_SLICE = registerFood("cooked_toothfish_slice", 4, 0.8F);
    public static final DeferredHolder<Item, Item> COOKED_HAIRTAIL_CUT = registerFood("cooked_hairtail_cut", 3, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_BARRACUDA_CUT = registerFood("cooked_barracuda_cut", 3, 0.6F);
    public static final DeferredHolder<Item, Item> COOKED_ANGLERFISH_SLICE = registerFood("cooked_anglerfish_slice", 3, 0.6F);

    public static final java.util.List<DeferredHolder<Item, Item>> COOKED_FISH_PORTIONS = java.util.List.of(
            COOKED_MACKEREL_SLICE, COOKED_SKIPJACK_TUNA_SLICE, COOKED_BLUEFIN_TUNA_SLICE, COOKED_SAILFISH_SLICE,
            COOKED_SHARK_SLICE, COOKED_GROUPER_SLICE, COOKED_SEA_BREAM_SLICE,
            COOKED_PARROTFISH_SLICE, COOKED_TOOTHFISH_SLICE, COOKED_HAIRTAIL_CUT,
            COOKED_BARRACUDA_CUT, COOKED_ANGLERFISH_SLICE);

    public static final DeferredHolder<Item, Item> RAW_FISH_SKEWER =
            registerFood("raw_fish_skewer", 4, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_FISH_SKEWER =
            registerFood("grilled_fish_skewer", 7, 0.8F);
    public static final DeferredHolder<Item, Item> RAW_CUTTLEFISH_SKEWER =
            registerFood("raw_cuttlefish_skewer", 5, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_CUTTLEFISH_SKEWER =
            registerFood("grilled_cuttlefish_skewer", 8, 0.8F);
    public static final DeferredHolder<Item, Item> RAW_SEA_BREAM_SKEWER =
            registerFood("raw_sea_bream_skewer", 5, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_SEA_BREAM_SKEWER =
            registerFood("grilled_sea_bream_skewer", 9, 0.8F);
    public static final DeferredHolder<Item, Item> RAW_SKIPJACK_TUNA_SKEWER =
            registerFood("raw_skipjack_tuna_skewer", 5, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_SKIPJACK_TUNA_SKEWER =
            registerFood("grilled_skipjack_tuna_skewer", 10, 0.8F);

    public static final DeferredHolder<Item, Item> RAW_FISH_BALL_SKEWER = registerFood("raw_fish_ball_skewer", 4, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_FISH_BALL_SKEWER = registerFood("grilled_fish_ball_skewer", 10, 0.8F);
    public static final DeferredHolder<Item, Item> RAW_HAIRTAIL_SKEWER = registerFood("raw_hairtail_skewer", 4, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_HAIRTAIL_SKEWER = registerFood("grilled_hairtail_skewer", 8, 0.8F);
    public static final DeferredHolder<Item, Item> RAW_BARRACUDA_SKEWER = registerFood("raw_barracuda_skewer", 4, 0.3F);
    public static final DeferredHolder<Item, Item> GRILLED_BARRACUDA_SKEWER = registerFood("grilled_barracuda_skewer", 9, 0.8F);

    public static final java.util.List<DeferredHolder<Item, Item>> SKEWERS = java.util.List.of(
            RAW_FISH_SKEWER, GRILLED_FISH_SKEWER, RAW_CUTTLEFISH_SKEWER, GRILLED_CUTTLEFISH_SKEWER,
            RAW_SEA_BREAM_SKEWER, GRILLED_SEA_BREAM_SKEWER,
            RAW_SKIPJACK_TUNA_SKEWER, GRILLED_SKIPJACK_TUNA_SKEWER, RAW_FISH_BALL_SKEWER, GRILLED_FISH_BALL_SKEWER,
            RAW_HAIRTAIL_SKEWER, GRILLED_HAIRTAIL_SKEWER, RAW_BARRACUDA_SKEWER, GRILLED_BARRACUDA_SKEWER);

    public static final DeferredHolder<Item, Item> SEA_PLATINUM_KNIFE = ITEMS.register("sea_platinum_knife",
            () -> new KnifeItem(SeaPlatinumTier.INSTANCE, new Item.Properties().attributes(
                    net.minecraft.world.item.DiggerItem.createAttributes(SeaPlatinumTier.INSTANCE, 0.5F, -2.0F))));
    public static final DeferredHolder<Item, Item> MEAT_MALLET = ITEMS.register("meat_mallet", MeatMalletItem::new);
    public static final DeferredHolder<Item, Item> FISH_PASTE = registerFood("fish_paste", 1, 0.3F);
    public static final DeferredHolder<Item, Item> COOKED_FISH_PASTE = registerFood("cooked_fish_paste", 2, 0.6F);
    public static final DeferredHolder<Item, Item> FISH_BALL = registerFood("fish_ball", 1, 0.3F);
    public static final DeferredHolder<Item, Item> COOKED_FISH_BALL = registerFood("cooked_fish_ball", 3, 0.6F);
    public static final DeferredHolder<Item, Item> CUTTLEFISH_TENTACLES = registerFood("cuttlefish_tentacles", 2, 0.3F);
    public static final DeferredHolder<Item, Item> COOKED_CUTTLEFISH_TENTACLES = registerFood("cooked_cuttlefish_tentacles", 4, 0.6F);
    public static final DeferredHolder<Item, Item> RAW_CHIKUWA = registerFood("raw_chikuwa", 1, 0.3F);
    public static final DeferredHolder<Item, Item> CHIKUWA = registerFood("chikuwa", 4, 0.6F);
    public static final DeferredHolder<Item, Item> NARUTOMAKI = registerFood("narutomaki", 2, 0.6F);
    public static final DeferredHolder<Item, Item> FISH_TOFU = registerFood("fish_tofu", 3, 0.6F);
    public static final DeferredHolder<Item, Item> SATSUMA_AGE = registerFood("satsuma_age", 4, 0.6F);
    public static final DeferredHolder<Item, Item> FISH_DUMPLINGS = registerFood("fish_dumplings", 6, 0.7F);
    public static final java.util.List<DeferredHolder<Item, Item>> FISH_PRODUCTS = java.util.List.of(
            FISH_PASTE, COOKED_FISH_PASTE, FISH_BALL, COOKED_FISH_BALL, CUTTLEFISH_TENTACLES, COOKED_CUTTLEFISH_TENTACLES,
            RAW_CHIKUWA, CHIKUWA, NARUTOMAKI, FISH_TOFU, SATSUMA_AGE, FISH_DUMPLINGS);

    public static final DeferredHolder<Item, Item> DRIED_BONITO = ITEMS.register("dried_bonito", DriedBonitoItem::new);
    public static final DeferredHolder<Item, Item> BONITO_FLAKES = ITEMS.register("bonito_flakes",
            () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> TAKOYAKI = registerFood("takoyaki", 7, 0.8F);
    public static final DeferredHolder<Item, Item> OYSTER_OMELETTE = registerFood("oyster_omelette", 8, 0.8F);
    public static final DeferredHolder<Item, Item> FISH_AND_CHIPS = registerFood("fish_and_chips", 8, 0.8F);
    public static final DeferredHolder<Item, Item> TUNA_SANDWICH = registerFood("tuna_sandwich", 11, 0.9F);
    public static final DeferredHolder<Item, Item> TUNA_SALAD = meal("tuna_salad", 9, 0, 0);
    public static final DeferredHolder<Item, Item> BOUILLABAISSE = meal("bouillabaisse", 12, 6000, 3600);
    public static final DeferredHolder<Item, Item> ODEN = meal("oden", 14, 6000, 12000);
    public static final DeferredHolder<Item, Item> MARMITAKO = meal("marmitako", 14, 7200, 3600);
    public static final DeferredHolder<Item, Item> SEAFOOD_CHOWDER = meal("seafood_chowder", 14, 7200, 9600);
    public static final DeferredHolder<Item, Item> STEAMED_GROUPER = meal("steamed_grouper", 12, 6000, 7200);
    public static final DeferredHolder<Item, Item> SWEET_AND_SOUR_GROUPER = meal("sweet_and_sour_grouper", 14, 7200, 0);
    public static final DeferredHolder<Item, Item> SCALLION_GROUPER = meal("scallion_grouper", 10, 6000, 0);
    public static final DeferredHolder<Item, Item> TAI_MESHI = meal("tai_meshi", 12, 6000, 3600);
    public static final DeferredHolder<Item, Item> BRAISED_SEA_BREAM = meal("braised_sea_bream", 12, 7200, 0);
    public static final DeferredHolder<Item, Item> STEAMED_SEA_BREAM = meal("steamed_sea_bream", 10, 4800, 6000);
    public static final DeferredHolder<Item, Item> BRAISED_HAIRTAIL = meal("braised_hairtail", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> PAN_FRIED_TOOTHFISH = meal("pan_fried_toothfish", 12, 6000, 0, food -> food.saturationModifier(0.9F));
    public static final DeferredHolder<Item, Item> CREAMY_TOOTHFISH = meal("creamy_toothfish", 14, 7200, 3600, food -> food.saturationModifier(0.9F));
    public static final DeferredHolder<Item, Item> SEARED_BLUEFIN_TUNA_STEAK = meal("seared_bluefin_tuna_steak", 14, 7200, 0, food -> food.saturationModifier(0.9F));
    public static final DeferredHolder<Item, Item> SEAFOOD_PASTA = meal("seafood_pasta", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> TUNA_PASTA = meal("tuna_pasta", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> CREAMY_SALMON_PASTA = meal("creamy_salmon_pasta", 12, 6000, 3600);
    public static final DeferredHolder<Item, Item> RAMEN = meal("ramen", 14, 6000, 6000);
    public static final DeferredHolder<Item, Item> FISH_BALL_SOUP = meal("fish_ball_soup", 10, 0, 6000);
    public static final DeferredHolder<Item, Item> CURRY_FISH_BALLS = meal("curry_fish_balls", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> KOMBU_DASHI =
            meal("kombu_dashi", 2, 0, 2400, food -> food.saturationModifier(0.5F));

    public static final DeferredHolder<Item, Item> MACKEREL_NIGIRI = registerFood("mackerel_nigiri", 7, 0.6F);
    public static final DeferredHolder<Item, Item> SKIPJACK_TUNA_NIGIRI = registerFood("skipjack_tuna_nigiri", 8, 0.6F);
    public static final DeferredHolder<Item, Item> BLUEFIN_TUNA_NIGIRI = registerFood("bluefin_tuna_nigiri", 9, 0.6F);
    public static final DeferredHolder<Item, Item> SAILFISH_NIGIRI = registerFood("sailfish_nigiri", 8, 0.6F);
    public static final DeferredHolder<Item, Item> GROUPER_NIGIRI = registerFood("grouper_nigiri", 8, 0.6F);
    public static final DeferredHolder<Item, Item> SEA_BREAM_NIGIRI = registerFood("sea_bream_nigiri", 7, 0.6F);
    public static final DeferredHolder<Item, Item> PARROTFISH_NIGIRI = registerFood("parrotfish_nigiri", 7, 0.6F);
    public static final DeferredHolder<Item, Item> TOOTHFISH_NIGIRI = registerFood("toothfish_nigiri", 8, 0.6F);
    public static final DeferredHolder<Item, Item> CUTTLEFISH_NIGIRI = registerFood("cuttlefish_nigiri", 7, 0.6F);
    public static final DeferredHolder<Item, Item> ABURI_COD_NIGIRI = registerFood("aburi_cod_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_SALMON_NIGIRI = registerFood("aburi_salmon_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_MACKEREL_NIGIRI = registerFood("aburi_mackerel_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_SKIPJACK_TUNA_NIGIRI = registerFood("aburi_skipjack_tuna_nigiri", 8, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_BLUEFIN_TUNA_NIGIRI = registerFood("aburi_bluefin_tuna_nigiri", 9, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_SAILFISH_NIGIRI = registerFood("aburi_sailfish_nigiri", 8, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_GROUPER_NIGIRI = registerFood("aburi_grouper_nigiri", 8, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_SEA_BREAM_NIGIRI = registerFood("aburi_sea_bream_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_PARROTFISH_NIGIRI = registerFood("aburi_parrotfish_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_TOOTHFISH_NIGIRI = registerFood("aburi_toothfish_nigiri", 8, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_CUTTLEFISH_NIGIRI = registerFood("aburi_cuttlefish_nigiri", 7, 0.9F);
    public static final DeferredHolder<Item, Item> ABURI_MIXED_FISH_NIGIRI = registerFood("aburi_mixed_fish_nigiri", 6, 0.9F);

    public static final java.util.List<DeferredHolder<Item, Item>> NIGIRI = java.util.List.of(
            MACKEREL_NIGIRI, SKIPJACK_TUNA_NIGIRI, BLUEFIN_TUNA_NIGIRI, SAILFISH_NIGIRI,
            GROUPER_NIGIRI, SEA_BREAM_NIGIRI, PARROTFISH_NIGIRI,
            TOOTHFISH_NIGIRI, CUTTLEFISH_NIGIRI, ABURI_COD_NIGIRI,
            ABURI_SALMON_NIGIRI, ABURI_MACKEREL_NIGIRI, ABURI_SKIPJACK_TUNA_NIGIRI, ABURI_BLUEFIN_TUNA_NIGIRI,
            ABURI_SAILFISH_NIGIRI, ABURI_GROUPER_NIGIRI, ABURI_SEA_BREAM_NIGIRI,
            ABURI_PARROTFISH_NIGIRI, ABURI_TOOTHFISH_NIGIRI, ABURI_CUTTLEFISH_NIGIRI,
            ABURI_MIXED_FISH_NIGIRI);

    public static final DeferredHolder<Item, Item> CRAB_LEG_SUSHI_ROLL = registerFood("crab_leg_sushi_roll", 14, 0.8F);
    public static final DeferredHolder<Item, Item> CRAB_LEG_SUSHI = registerFood("crab_leg_sushi", 7, 0.8F);
    public static final DeferredHolder<Item, Item> BLUEFIN_TUNA_SUSHI_ROLL = registerFood("bluefin_tuna_sushi_roll", 16, 0.8F);
    public static final DeferredHolder<Item, Item> BLUEFIN_TUNA_MAKI = registerFood("bluefin_tuna_maki", 8, 0.8F);
    public static final DeferredHolder<Item, Item> NEGITORO = registerFood("negitoro", 5, 0.7F);
    public static final DeferredHolder<Item, Item> UNI_GUNKAN = registerFood("uni_gunkan", 8, 0.8F);
    public static final DeferredHolder<Item, Item> CRAB_ROE_GUNKAN = registerFood("crab_roe_gunkan", 8, 0.8F);
    public static final DeferredHolder<Item, Item> NEGITORO_GUNKAN = registerFood("negitoro_gunkan", 8, 0.8F);
    public static final DeferredHolder<Item, Item> SKIPJACK_TUNA_ONIGIRI = registerFood("skipjack_tuna_onigiri", 6, 0.8F);
    public static final DeferredHolder<Item, Item> BONITO_FLAKES_ONIGIRI = registerFood("bonito_flakes_onigiri", 4, 0.6F);

    public static final DeferredHolder<Item, Item> CRAB_MEAT = registerFood("crab_meat", 2, 0.3F);
    public static final DeferredHolder<Item, Item> COOKED_CRAB_MEAT = registerFood("cooked_crab_meat", 4, 0.8F);
    public static final DeferredHolder<Item, Item> CRAB_ROE = registerFood("crab_roe", 2, 0.6F);
    public static final DeferredHolder<Item, Item> SEA_URCHIN_ROE = registerFood("sea_urchin_roe", 2, 0.6F);
    public static final DeferredHolder<Item, Item> CRAB_FRIED_RICE = meal("crab_fried_rice", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> CRAB_ROE_NOODLES = meal("crab_roe_noodles", 12, 6000, 3600);
    public static final DeferredHolder<Item, Item> SEAFOOD_FRIED_RICE = meal("seafood_fried_rice", 12, 6000, 0);
    public static final DeferredHolder<Item, Item> SEAFOOD_PAELLA = meal("seafood_paella", 16, 9600, 0);
    public static final DeferredHolder<Item, Item> ULTIMATE_UMAMI_FRIED_RICE =
            meal("ultimate_umami_fried_rice", 14, 12000, 12000, food -> food
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 300, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3600), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.LUCK, 6000), 1.0F));

    private static DeferredHolder<Item, Item> meal(String name, int nutrition, int nourishmentTicks, int comfortTicks) {
        return meal(name, nutrition, nourishmentTicks, comfortTicks, food -> {});
    }

    private static DeferredHolder<Item, Item> meal(String name, int nutrition, int nourishmentTicks, int comfortTicks,
                                             java.util.function.Consumer<FoodProperties.Builder> configureFood) {
        return ITEMS.register(name, () -> {
            var food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(0.8F);
            if (nourishmentTicks > 0) {
                food.effect(() -> FoodValues.nourishment(nourishmentTicks), 1.0F);
            }
            if (comfortTicks > 0) {
                food.effect(() -> new MobEffectInstance(ModEffects.COMFORT, comfortTicks, 0, false, false), 1.0F);
            }
            configureFood.accept(food);
            return new ConsumableItem(new Item.Properties().stacksTo(16).craftRemainder(Items.BOWL).food(food.build()));
        });
    }

    private static DeferredHolder<Item, Item> registerFood(String name, int nutrition, float saturation) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturation).build())));
    }

    private static DeferredHolder<Item, Item> fish(String name, int nutrition) {
        return ITEMS.register(name, () -> new Item(food(nutrition)));
    }

    private static Item.Properties food(int nutrition) {
        return new Item.Properties().food(new FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(0.3F).build());
    }

    public static final DeferredHolder<Item, Item> FISH_BASKET = ITEMS.register("fish_basket",
            () -> new aquaticdelight.basket.BasketItem(ModBlocks.FISH_BASKET.get()));

    private ModItems() {}
}
