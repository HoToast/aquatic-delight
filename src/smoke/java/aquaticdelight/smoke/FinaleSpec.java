package aquaticdelight.smoke;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Independent expectations for the release-candidate recipes. */
final class FinaleSpec {
    record Food(String name, int hunger, float saturation, int nourishment, int comfort, boolean bowl) {
        Item item() { return resolve(name); }
    }

    private static final Set<String> SUPPLEMENT = Set.of("curry_fish_balls", "ramen");

    static boolean supplementOnly() {
        return "supplement".equals(System.getenv("FINALE_SECTION"));
    }

    static List<Food> selectedFoods() {
        return supplementOnly() ? FOODS.stream().filter(f -> SUPPLEMENT.contains(f.name())).toList() : FOODS;
    }

    static List<Dish> selectedDishes() {
        return supplementOnly() ? DISHES.stream().filter(d -> SUPPLEMENT.contains(d.name())).toList() : DISHES;
    }

    static final List<Food> FOODS = List.of(
            new Food("curry_fish_balls", 12, 0.8F, 6000, 0, true),
            new Food("ramen", 14, 0.8F, 6000, 6000, true),
            new Food("raw_hairtail_skewer", 4, 0.3F, 0, 0, false),
            new Food("grilled_hairtail_skewer", 8, 0.8F, 0, 0, false),
            new Food("raw_barracuda_skewer", 4, 0.3F, 0, 0, false),
            new Food("grilled_barracuda_skewer", 9, 0.8F, 0, 0, false),
            new Food("tuna_sandwich", 11, 0.9F, 0, 0, false),
            new Food("tuna_salad", 9, 0.8F, 0, 0, true),
            new Food("oden", 14, 0.8F, 6000, 12000, true),
            new Food("marmitako", 14, 0.8F, 7200, 3600, true),
            new Food("seafood_chowder", 14, 0.8F, 7200, 9600, true),
            new Food("braised_hairtail", 12, 0.8F, 6000, 0, true),
            new Food("pan_fried_toothfish", 12, 0.9F, 6000, 0, true),
            new Food("creamy_toothfish", 14, 0.9F, 7200, 3600, true),
            new Food("seared_bluefin_tuna_steak", 14, 0.9F, 7200, 0, true),
            new Food("seafood_pasta", 12, 0.8F, 6000, 0, true),
            new Food("tuna_pasta", 12, 0.8F, 6000, 0, true),
            new Food("creamy_salmon_pasta", 12, 0.8F, 6000, 3600, true),
            new Food("bluefin_tuna_sushi_roll", 16, 0.8F, 0, 0, false),
            new Food("bluefin_tuna_maki", 8, 0.8F, 0, 0, false),
            new Food("negitoro", 5, 0.7F, 0, 0, false),
            new Food("uni_gunkan", 8, 0.8F, 0, 0, false),
            new Food("crab_roe_gunkan", 8, 0.8F, 0, 0, false),
            new Food("negitoro_gunkan", 8, 0.8F, 0, 0, false),
            new Food("skipjack_tuna_onigiri", 6, 0.8F, 0, 0, false),
            new Food("bonito_flakes_onigiri", 4, 0.6F, 0, 0, false),
            new Food("raw_chikuwa", 1, 0.3F, 0, 0, false),
            new Food("chikuwa", 4, 0.6F, 0, 0, false),
            new Food("narutomaki", 2, 0.6F, 0, 0, false),
            new Food("fish_tofu", 3, 0.6F, 0, 0, false),
            new Food("satsuma_age", 4, 0.6F, 0, 0, false),
            new Food("fish_dumplings", 6, 0.7F, 0, 0, false));

    record Dish(String name, int count, int ticks, float xp, String inputs) {
        Item output() { return resolve(name); }
        boolean pot() { return ticks > 0; }
        ResourceLocation id() { return key((pot() ? "cooking/" : "") + name); }
        List<Set<Item>> slots() {
            return Arrays.stream(inputs.split(" ")).map(FinaleSpec::options).toList();
        }
    }

    static final List<Dish> DISHES = List.of(
            new Dish("curry_fish_balls", 1, 200, 0.8F, "fish_ball fish_ball fish_ball mc:potato fd:onion"),
            new Dish("ramen", 1, 300, 1.2F, "fd:raw_pasta narutomaki mc:egg bonito_flakes chopped_scallions mc:dried_kelp"),
            new Dish("raw_hairtail_skewer", 1, 0, 0, "hairtail_cut hairtail_cut stick scallions"),
            new Dish("raw_barracuda_skewer", 1, 0, 0, "barracuda_cut barracuda_cut stick scallions"),
            new Dish("tuna_sandwich", 1, 0, 0, "cookedTuna mc:egg mc:bread vegetable"),
            new Dish("negitoro", 2, 0, 0, "tuna tuna chopped_scallions wasabi_paste"),
            new Dish("uni_gunkan", 2, 0, 0, "sea_urchin_roe fd:cooked_rice mc:dried_kelp"),
            new Dish("crab_roe_gunkan", 2, 0, 0, "crab_roe fd:cooked_rice mc:dried_kelp"),
            new Dish("negitoro_gunkan", 2, 0, 0, "negitoro fd:cooked_rice mc:dried_kelp"),
            new Dish("tuna_salad", 1, 0, 0, "cookedTuna fd:cabbage_leaf fd:tomato fd:onion mc:bowl"),
            new Dish("raw_chikuwa", 1, 0, 0, "fish_paste mc:bamboo"),
            new Dish("bluefin_tuna_sushi_roll", 1, 0, 0,
                    "fd:cooked_rice bluefin_tuna_slice fd:cooked_rice mc:dried_kelp mc:dried_kelp mc:dried_kelp"),
            new Dish("braised_hairtail", 1, 200, 0.8F, "hairtail_cut hairtail_cut mc:sugar fd:onion chopped_scallions"),
            new Dish("pan_fried_toothfish", 1, 200, 0.8F, "ae:toothfish_fillet chopped_scallions"),
            new Dish("seared_bluefin_tuna_steak", 1, 200, 1, "ae:raw_tuna_steak fd:onion fd:tomato"),
            new Dish("seafood_pasta", 1, 200, 0.8F, "fd:raw_pasta slices cuttlefish_tentacles fd:tomato"),
            new Dish("tuna_pasta", 1, 200, 0.8F, "fd:raw_pasta tuna fd:tomato fd:onion"),
            new Dish("creamy_salmon_pasta", 1, 200, 1, "fd:raw_pasta fd:salmon_slice milk fd:onion"),
            new Dish("oden", 1, 300, 1.5F, "kombu_dashi fish_ball chikuwa satsuma_age fish_tofu mc:egg"),
            new Dish("skipjack_tuna_onigiri", 2, 200, 0.5F, "fd:rice mc:dried_kelp skipjack_tuna_slice"),
            new Dish("bonito_flakes_onigiri", 2, 200, 0.3F, "fd:rice mc:dried_kelp bonito_flakes"),
            new Dish("marmitako", 1, 300, 1.2F, "tuna tuna mc:potato fd:tomato fd:onion"),
            new Dish("creamy_toothfish", 1, 200, 1.2F, "ae:toothfish_fillet milk fd:onion"),
            new Dish("seafood_chowder", 1, 300, 1.5F, "slices crab_meat ae:raw_oyster milk mc:potato fd:onion"),
            new Dish("narutomaki", 4, 200, 0.4F, "fish_paste fish_paste mc:beetroot"),
            new Dish("fish_tofu", 2, 200, 0.4F, "fish_paste mc:egg"),
            new Dish("satsuma_age", 2, 200, 0.5F, "fish_paste mc:carrot chopped_scallions"),
            new Dish("fish_dumplings", 2, 200, 0.6F, "fish_paste fd:wheat_dough chopped_scallions"));

    private static Set<Item> options(String slot) {
        String ids = switch (slot) {
            case "tuna" -> "bluefin_tuna_slice skipjack_tuna_slice";
            case "cookedTuna" -> "cooked_bluefin_tuna_slice cooked_skipjack_tuna_slice";
            case "stick" -> "mc:bamboo mc:stick";
            case "scallions" -> "scallion chopped_scallions";
            case "vegetable" -> "mc:carrot fd:tomato fd:onion fd:cabbage fd:cabbage_leaf scallion chopped_scallions";
            case "milk" -> "mc:milk_bucket fd:milk_bottle";
            case "slices" -> "fd:cod_slice fd:salmon_slice mackerel_slice skipjack_tuna_slice bluefin_tuna_slice "
                    + "sailfish_slice shark_slice grouper_slice sea_bream_slice parrotfish_slice toothfish_slice anglerfish_slice";
            default -> slot;
        };
        return Arrays.stream(ids.split(" ")).map(FinaleSpec::resolve).collect(Collectors.toSet());
    }

    static ResourceLocation key(String path) { return ResourceLocation.fromNamespaceAndPath("aquatic_delight", path); }

    static Item resolve(String id) {
        var key = id.contains(":") ? ResourceLocation.parse(id.replace("mc:", "minecraft:")
                .replace("fd:", "farmersdelight:").replace("ae:", "aquatic_expansion:")) : key(id);
        check(ForgeRegistries.ITEMS.containsKey(key), "unregistered " + id);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    static boolean isNew(Item item) {
        return FOODS.stream().anyMatch(food -> food.item() == item);
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Final dishes: " + message);
    }
}
