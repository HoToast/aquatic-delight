package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import com.mojang.logging.LogUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;
import static aquaticdelight.smoke.FinaleSpec.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.integration.jei.FDRecipeTypes;

import java.util.List;

import static aquaticdelight.registry.ModItems.SEA_PLATINUM_KNIFE;

@JeiPlugin
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class FinaleJeiSmoke implements IModPlugin {
    private static IJeiRuntime runtime;
    private static int frames;

    @Override public ResourceLocation getPluginUid() { return id("finale_smoke"); }
    @Override public void onRuntimeAvailable(IJeiRuntime jei) { runtime = jei; }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, path);
    }

    @SubscribeEvent
    public static void afterLoad(TickEvent.ClientTickEvent event) throws java.io.IOException {
        var game = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || runtime == null || game.level == null || game.player == null
                || game.getOverlay() != null || game.player.tickCount < 30) return;
        if (frames++ > 0) {
            if (frames < 32) return;
            check(!runtime.getIngredientListOverlay().getVisibleIngredients(VanillaTypes.ITEM_STACK).isEmpty(), "JEI panel");
            Screenshot.grab(game.gameDirectory, "finale-inventory.png", game.getMainRenderTarget(), msg -> {});
            LogUtils.getLogger().info("FINALE JEI PASS | {} foods, recipe layouts, bilingual names, both creative tabs", selectedFoods().size());
            runtime = null;
            return;
        }
        CreativeModeTabs.tryRebuildTabContents(game.level.enabledFeatures(), false, game.level.registryAccess());
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(key("ingredients"));
        var vanilla = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.FOOD_AND_DRINKS);
        var visible = runtime.getIngredientFilter().getFilteredIngredients(VanillaTypes.ITEM_STACK);
        var foods = selectedFoods();
        if (supplementOnly()) check(foods.size() == 2 && selectedDishes().size() == 2, "supplement");
        var resource = game.getResourceManager();
        try (var zh = resource.openAsReader(key("lang/zh_cn.json")); var en = resource.openAsReader(key("lang/en_us.json"))) {
            var cn = GsonHelper.parse(zh);
            var us = GsonHelper.parse(en);
            for (var food : foods) {
                var stack = new ItemStack(food.item());
                check(tab.contains(stack) && vanilla.contains(stack) && visible.stream().anyMatch(s -> s.is(food.item())), food.name());
                var sprite = game.getItemRenderer().getItemModelShaper().getItemModel(stack)
                        .getParticleIcon(ModelData.EMPTY).contents().name();
                check(sprite.equals(key("item/" + food.name())), "model " + food.name());
                var label = GsonHelper.getAsString(cn, stack.getDescriptionId());
                var title = GsonHelper.getAsString(us, stack.getDescriptionId());
                check(!title.isBlank() && !label.isBlank(), "language");
                if (game.options.languageCode.equals("zh_cn")) check(stack.getHoverName().getString().equals(label), label);
                LogUtils.getLogger().info("FINALE MODEL {} {} {}", sprite, label, title);
            }
        }
        for (var dish : selectedDishes()) {
            if (dish.pot()) layout(FDRecipeTypes.COOKING, dish);
            else layout(RecipeTypes.CRAFTING, dish);
        }
        if (!supplementOnly()) otherLayouts();
        for (int i = 0; i < foods.size(); i++) {
            int slot = supplementOnly() ? 21 + i : (i < 24 ? 9 + i / 8 * 9 + i % 8 : i - 24);
            game.player.getInventory().setItem(slot, new ItemStack(foods.get(i).item()));
        }
        game.setScreen(new InventoryScreen(game.player));
    }

    private static void otherLayouts() {
        for (var pair : List.of("hairtail_skewer", "barracuda_skewer", "chikuwa")) {
            String name = pair.equals("chikuwa") ? pair : "grilled_" + pair;
            var cooked = new Dish(name, 1, 0, 0, "raw_" + pair);
            layout(RecipeTypes.SMELTING, cooked, name + "_from_smelting");
            layout(RecipeTypes.SMOKING, cooked, name + "_from_smoking");
            layout(RecipeTypes.CAMPFIRE_COOKING, cooked, name + "_from_campfire_cooking");
        }
        layout(FDRecipeTypes.CUTTING, new Dish("bluefin_tuna_maki", 3, 0, 0, "bluefin_tuna_sushi_roll"),
                "cutting/bluefin_tuna_sushi_roll");
    }

    private static <T extends Recipe<?>> void layout(RecipeType<T> type, Dish dish) {
        layout(type, dish, dish.id().getPath());
    }

    private static <T extends Recipe<?>> void layout(RecipeType<T> type, Dish dish, String path) {
        var manager = runtime.getRecipeManager();
        var factory = runtime.getJeiHelpers().getFocusFactory();
        var output = factory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, new ItemStack(dish.output()));
        var recipe = manager.createRecipeLookup(type).limitFocus(List.of(output)).get()
                .filter(r -> r.getId().equals(key(path))).findFirst().orElseThrow(() -> new IllegalStateException(path));
        var slots = manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe, factory.getEmptyFocusGroup())
                .orElseThrow().getRecipeSlotsView();
        var expected = new ArrayList<>(dish.slots());
        for (Set<Item> choices : expected) {
            for (Item option : choices) {
                var input = factory.createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, new ItemStack(option));
                check(manager.createRecipeLookup(type).limitFocus(List.of(input)).get()
                        .anyMatch(r -> r.getId().equals(recipe.getId())), "lookup " + option + " " + path);
            }
        }
        for (var slot : slots.getSlotViews(RecipeIngredientRole.INPUT)) {
            var options = slot.getItemStacks().filter(s -> !s.isEmpty()).map(ItemStack::getItem).collect(Collectors.toSet());
            if (!options.isEmpty() && !expected.remove(options)) {
                check(type.equals(FDRecipeTypes.CUTTING) && options.contains(SEA_PLATINUM_KNIFE.get()), "options " + path + options);
            }
        }
        check(expected.isEmpty(), "missing slot " + path + expected);
        var results = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                .flatMap(s -> s.getItemStacks()).filter(s -> !s.isEmpty()).toList();
        check(!results.isEmpty() && results.stream().allMatch(s -> s.is(dish.output()) && s.getCount() == dish.count()),
                "result " + path + results);
        if (dish.pot()) {
            var bowls = slots.getSlotViews(RecipeIngredientRole.CATALYST).stream()
                    .flatMap(s -> s.getItemStacks()).filter(s -> !s.isEmpty()).toList();
            check(bowls.size() == (dish.count() == 1 ? 1 : 0)
                    && bowls.stream().allMatch(s -> s.is(Items.BOWL) && s.getCount() == 1), "container " + path);
        }
        LogUtils.getLogger().info("FINALE JEI layout {} x{}", path, dish.count());
    }
}
