package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.world.item.crafting.Recipe;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.integration.jei.FDRecipeTypes;

import java.util.List;

@JeiPlugin
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class FishJeiSmoke implements IModPlugin {
    private static IJeiRuntime runtime;
    private static int previewTicks;
    private static final CuriosPreview CURIOS = new CuriosPreview();
    private static final KnifePreview KNIFE = new KnifePreview();
    private static final BonitoPreview BONITO = new BonitoPreview();

    // Use a virtual pointer in the isolated QA world. Leave the desktop cursor alone.
    @SubscribeEvent
    public static void previewPointer(net.minecraftforge.client.event.ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen
                && screen.getMenu() instanceof aquaticdelight.basket.BasketMenu menu && menu.page() == 4) {
            var slot = menu.getSlot(menu.size() - 3);
            event.setCanceled(true);
            // Keep the cursor transfer test intact but expose the empty slot icon for the screenshot.
            var carried = menu.getCarried();
            try {
                menu.setCarried(ItemStack.EMPTY);
                screen.render(event.getGuiGraphics(), screen.getGuiLeft() + slot.x + 8, screen.getGuiTop() + slot.y + 8, 0);
            } finally {
                menu.setCarried(carried);
            }
        } else if (previewTicks > 0 && event.getScreen() instanceof InventoryScreen screen) {
            event.setCanceled(true);
            screen.render(event.getGuiGraphics(), 20, 20, 0);
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("aquatic_delight:jei_smoke");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jei) {
        runtime = jei;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    @SubscribeEvent
    public static void afterLoad(TickEvent.ClientTickEvent event) {
        var game = Minecraft.getInstance();
        if (runtime == null || event.phase != TickEvent.Phase.END || game.level == null
                || game.player == null || game.getOverlay() != null || game.player.tickCount < 20) return;

        if (CURIOS.waitForSync(game)) return;
        if (BONITO.waitForBoard(game)) return;
        if (KNIFE.capture(game)) return;

        if (previewTicks > 0) {
            if (--previewTicks > 0) return;
            // Check every matching page, even at smaller UI sizes.
            var visible = runtime.getIngredientFilter().getFilteredIngredients(VanillaTypes.ITEM_STACK);
            if (runtime.getIngredientListOverlay().getVisibleIngredients(VanillaTypes.ITEM_STACK).isEmpty())
                throw new IllegalStateException("Empty JEI overlay");
            LogUtils.getLogger().info("JEI filter={} screen={} visible={}",
                    runtime.getIngredientFilter().getFilterText(), game.screen, visible);
            for (var entry : ModItems.ITEMS.getEntries()) {
                if (visible.stream().noneMatch(stack -> stack.is(entry.get()))) {
                    Screenshot.grab(game.gameDirectory, "fish-diagnostic.png", game.getMainRenderTarget(),
                            message -> LogUtils.getLogger().warn("Preview {}", message.getString()));
                    LogUtils.getLogger().error("JEI overlay missing {}", entry.getId());
                    runtime = null;
                    return;
                }
            }
            Screenshot.grab(game.gameDirectory, "bream-inventory.png", game.getMainRenderTarget(),
                    message -> LogUtils.getLogger().info("Meal preview {}", message.getString()));
            LogUtils.getLogger().info("BREAM JEI PASS | crafting, cutting, furnace, smoker, campfire and pot layouts, both tabs and JEI overlay");
            runtime = null;
            return;
        }

        CreativeModeTabs.tryRebuildTabContents(game.level.enabledFeatures(), false, game.level.registryAccess());
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(ResourceLocation.parse("aquatic_delight:ingredients"));
        var food = BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.FOOD_AND_DRINKS);
        for (var entry : ModItems.ITEMS.getEntries()) {
            var stack = new ItemStack(entry.get());
            if (!tab.contains(stack) || (entry.get().isEdible() && !food.contains(stack))) throw new IllegalStateException("Missing " + entry.getId());
        }

        var manager = runtime.getRecipeManager();
        var factory = runtime.getJeiHelpers().getFocusFactory();
        var category = manager.getRecipeCategory(FDRecipeTypes.CUTTING);
        var recipes = manager.createRecipeLookup(FDRecipeTypes.CUTTING).get()
                .filter(recipe -> recipe.getId().getNamespace().equals(AquaticDelight.MOD_ID))
                .toList();
        if (recipes.size() != (BluefinSmoke.hasSteak() ? 54 : 51)) throw new IllegalStateException("JEI cutting recipes " + recipes.size());
        for (var recipe : recipes) {
            var input = recipe.getIngredients().get(0).getItems()[0];
            var output = recipe.getResults().get(0);
            for (var role : List.of(RecipeIngredientRole.INPUT, RecipeIngredientRole.OUTPUT)) {
                var stack = role == RecipeIngredientRole.INPUT ? input : output;
                var focus = factory.createFocus(role, VanillaTypes.ITEM_STACK, stack);
                if (manager.createRecipeLookup(FDRecipeTypes.CUTTING).limitFocus(List.of(focus)).get()
                        .noneMatch(found -> found.getId().equals(recipe.getId()))) {
                    throw new IllegalStateException("JEI lookup " + role + " " + recipe.getId());
                }
            }
            var layout = manager.createRecipeLayoutDrawable(category, recipe, factory.getEmptyFocusGroup()).orElseThrow();
            boolean showsKnife = layout.getRecipeSlotsView().getSlotViews().stream()
                    .flatMap(slot -> slot.getItemStacks()).anyMatch(s -> s.is(ModItems.SEA_PLATINUM_KNIFE.get()));
            if (showsKnife == recipe.getId().getPath().startsWith("cutting/mallet/")) {
                throw new IllegalStateException("Sea platinum knife layout " + recipe.getId());
            }
            if (output.is(ModItems.CRAB_MEAT.get()) || output.is(ModItems.SEA_URCHIN_ROE.get())
                    || output.is(ModItems.CUTTLEFISH_TENTACLES.get())) {
                var slots = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.OUTPUT);
                for (var result : recipe.getRollableResults()) {
                    var stack = result.getStack();
                    var view = slots.stream().filter(slot -> slot.getItemStacks().anyMatch(s ->
                            s.is(stack.getItem()) && s.getCount() == stack.getCount())).findFirst().orElseThrow();
                    var focus = factory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack);
                    if (manager.createRecipeLookup(FDRecipeTypes.CUTTING).limitFocus(List.of(focus)).get()
                            .noneMatch(found -> found.getId().equals(recipe.getId()))) throw new IllegalStateException("Missing " + stack);
                    boolean bone = stack.is(aquaticexpansion.registry.ModItems.CUTTLEBONE.get());
                    if (bone || stack.is(ModItems.CRAB_ROE.get())) {
                        int percent = bone ? 25 : 50;
                        if (result.getChance() * 100 != percent) throw new IllegalStateException("Bonus chance");
                        var tooltip = ((mezz.jei.api.gui.ingredient.IRecipeSlotDrawable) view).getTooltip()
                                .stream().map(line -> line.getString()).toList();
                        LogUtils.getLogger().info("{} tooltip {}", stack, tooltip);
                        if (tooltip.stream().noneMatch(line -> line.contains(percent + "%"))) throw new IllegalStateException("Missing chance " + tooltip);
                    }
                    LogUtils.getLogger().info("JEI {} -> {} chance {}", input, stack, result.getChance());
                }
            }
            if (recipe.getId().getPath().equals("cutting/crab_leg_sushi_roll")) {
                var slots = layout.getRecipeSlotsView();
                var outputs = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).toList();
                if (!input.is(ModItems.CRAB_LEG_SUSHI_ROLL.get()) || outputs.size() != 1
                        || !outputs.get(0).is(ModItems.CRAB_LEG_SUSHI.get()) || outputs.get(0).getCount() != 3
                        || !showsKnife || slots.getSlotViews().stream().flatMap(slot -> slot.getItemStacks())
                        .anyMatch(stack -> stack.is(ModItems.MEAT_MALLET.get()))) {
                    throw new IllegalStateException("Sushi cutting layout " + outputs);
                }
                LogUtils.getLogger().info("SUSHI JEI cutting: {} -> {}, sea platinum included", input, outputs);
            }
            if (recipe.getId().getPath().equals("cutting/dried_bonito")) {
                var slots = layout.getRecipeSlotsView();
                var knife = vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get();
                if (slots.getSlotViews().stream().flatMap(s -> s.getItemStacks()).noneMatch(s -> s.is(knife))
                        || !input.is(ModItems.DRIED_BONITO.get())
                        || !output.is(ModItems.BONITO_FLAKES.get()) || output.getCount() != 1) {
                    throw new IllegalStateException("Bonito JEI layout");
                }
            }
            if (recipe.getId().getPath().startsWith("cutting/mallet/")) {
                var slots = layout.getRecipeSlotsView();
                if (slots.getSlotViews().stream().flatMap(slot -> slot.getItemStacks())
                        .noneMatch(s -> s.is(ModItems.MEAT_MALLET.get()))) {
                    throw new IllegalStateException("Missing tool " + recipe.getId());
                }
                for (var result : recipe.getResults()) {
                    if (slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream().flatMap(slot -> slot.getItemStacks())
                            .noneMatch(s -> s.is(result.getItem()) && s.getCount() == result.getCount())) {
                        throw new IllegalStateException("Missing output " + result);
                    }
                }
                for (var option : recipe.getIngredients().get(0).getItems()) {
                    var focus = factory.createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, option);
                    if (manager.createRecipeLookup(FDRecipeTypes.CUTTING).limitFocus(List.of(focus)).get()
                            .noneMatch(found -> found.getId().equals(recipe.getId()))) {
                        throw new IllegalStateException("Missing input " + option);
                    }
                }
            }
            LogUtils.getLogger().info("JEI lookup and layout OK {}", recipe.getId());
        }
        var ordered = tab.getDisplayItems().stream().map(ItemStack::getItem).toList();
        var expected = ModItems.SKEWERS.stream().map(entry -> entry.get()).toList();
        if (java.util.Collections.indexOfSubList(ordered, expected) < 0) throw new IllegalStateException("Skewer order");
        if (ordered.indexOf(ModItems.SEA_PLATINUM_KNIFE.get()) + 1 != ordered.indexOf(ModItems.MEAT_MALLET.get())) {
            throw new IllegalStateException("Knife creative order");
        }
        if (ordered.indexOf(ModItems.CRAB_LEG_SUSHI_ROLL.get()) + 1 != ordered.indexOf(ModItems.CRAB_LEG_SUSHI.get())) {
            throw new IllegalStateException("Sushi creative order");
        }
        var nigiri = ModItems.NIGIRI.stream().map(entry -> entry.get()).toList();
        int start = java.util.Collections.indexOfSubList(ordered, nigiri);
        if (start < 0 || start + nigiri.size() != ordered.indexOf(ModItems.CRAB_LEG_SUSHI_ROLL.get()))
            throw new IllegalStateException("Nigiri creative order");
        boolean legacy = BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse("aquatic_expansion:raw_king_crab_body"));
        checkRecipes(RecipeTypes.CRAFTING, legacy ? 39 : 40);
        checkRecipes(RecipeTypes.SMELTING, 24);
        checkRecipes(RecipeTypes.SMOKING, 25);
        checkRecipes(RecipeTypes.CAMPFIRE_COOKING, 24);
        checkRecipes(FDRecipeTypes.COOKING, (legacy ? 16 : 17) + (BluefinSmoke.hasSteak() ? 18 : 17));
        if (java.util.Collections.indexOfSubList(ordered, List.of(ModItems.TAKOYAKI.get(), ModItems.OYSTER_OMELETTE.get(),
                ModItems.FISH_AND_CHIPS.get())) < 0) throw new IllegalStateException("Street food order");

        // Client-side preview only in the isolated Board world. Do not send items to the server.
        var inventory = game.player.getInventory();
        var foods = List.of(ModItems.STEAMED_GROUPER, ModItems.SWEET_AND_SOUR_GROUPER, ModItems.SCALLION_GROUPER,
                ModItems.TAI_MESHI, ModItems.BRAISED_SEA_BREAM, ModItems.STEAMED_SEA_BREAM);
        var meals = foods.stream().map(entry -> entry.get()).toList();
        if (java.util.Collections.indexOfSubList(ordered, meals) < 0
                || meals.stream().anyMatch(item -> java.util.Collections.frequency(ordered, item) != 1))
            throw new IllegalStateException("Expected six consecutive, unique fish meals in recipe order");
        for (int i = 0; i < foods.size(); i++) inventory.setItem(10 + i, new ItemStack(foods.get(i).get()));
        var partial = new ItemStack(ModItems.DRIED_BONITO.get());
        partial.setDamageValue(12);
        if (!partial.isBarVisible() || partial.getBarWidth() != 8) throw new IllegalStateException("Bonito bar");
        game.setScreen(new InventoryScreen(game.player));
        runtime.getIngredientFilter().setFilterText("@aquatic @delight");
        previewTicks = 35;
    }

    private static <T extends Recipe<?>> void checkRecipes(RecipeType<T> type, int count) {
        var manager = runtime.getRecipeManager();
        var factory = runtime.getJeiHelpers().getFocusFactory();
        var recipes = manager.createRecipeLookup(type).get()
                .filter(r -> r.getId().getNamespace().equals(AquaticDelight.MOD_ID)).toList();
        if (recipes.size() != count) throw new IllegalStateException("JEI count " + type + ": " + recipes.size());
        for (var recipe : recipes) {
            var output = recipe.getResultItem(Minecraft.getInstance().level.registryAccess());
            var outputs = factory.createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, output);
            if (manager.createRecipeLookup(type).limitFocus(List.of(outputs)).get()
                    .noneMatch(r -> r.getId().equals(recipe.getId()))) throw new IllegalStateException("Output " + output);
            for (var ingredient : recipe.getIngredients()) {
                for (var input : ingredient.getItems()) {
                    var focus = factory.createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, input);
                    if (manager.createRecipeLookup(type).limitFocus(List.of(focus)).get()
                            .noneMatch(r -> r.getId().equals(recipe.getId()))) throw new IllegalStateException("Input " + input);
                }
            }
            var layout = manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe,
                    factory.getEmptyFocusGroup()).orElseThrow();
            if (recipe.getId().getPath().endsWith("_nigiri")) {
                var slots = layout.getRecipeSlotsView();
                var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                var results = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).toList();
                var fish = recipe.getIngredients().get(0).getItems()[0].getItem();
                if (inputs.size() != 3 || inputs.stream().anyMatch(s -> s.getCount() != 1)
                        || inputs.stream().filter(s -> s.is(fish)).count() != 2
                        || inputs.stream().filter(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get())).count() != 1
                        || results.size() != 1 || !results.get(0).is(output.getItem()) || results.get(0).getCount() != 2)
                    throw new IllegalStateException("Nigiri layout " + inputs + " -> " + results);
                LogUtils.getLogger().info("NIGIRI JEI {} -> {}", inputs, results);
            }
            if (output.is(ModItems.TAKOYAKI.get()) || output.is(ModItems.RAW_FISH_BALL_SKEWER.get())) {
                var slots = layout.getRecipeSlotsView();
                var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                var served = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                boolean pot = output.is(ModItems.TAKOYAKI.get());
                var expected = pot ? List.of(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(),
                        ModItems.CUTTLEFISH_TENTACLES.get(), Items.EGG, ModItems.CHOPPED_SCALLIONS.get(), ModItems.BONITO_FLAKES.get())
                        : List.of(Items.STICK, ModItems.FISH_BALL.get(), ModItems.FISH_BALL.get(), ModItems.FISH_BALL.get());
                var actual = new java.util.ArrayList<>(inputs.stream().map(ItemStack::getItem).toList());
                LogUtils.getLogger().info("TAKO JEI {} -> {}", inputs, served);
                if (!type.equals(pot ? FDRecipeTypes.COOKING : RecipeTypes.CRAFTING)
                        || !expected.stream().allMatch(actual::remove) || !actual.isEmpty() || inputs.stream().anyMatch(s -> s.getCount() != 1)
                        // FD displays the same stack in its internal meal slot and the final output slot.
                        || served.size() != (pot ? 2 : 1)
                        || served.stream().anyMatch(s -> !s.is(output.getItem()) || s.getCount() != (pot ? 2 : 1))
                        || slots.getSlotViews().stream().flatMap(slot -> slot.getItemStacks()).anyMatch(s -> s.is(Items.BOWL))) {
                    throw new IllegalStateException("Unexpected layout " + recipe.getId());
                }
            }
            if (output.is(ModItems.CRAB_ROE_NOODLES.get())) {
                var slots = layout.getRecipeSlotsView();
                var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty() && !s.is(Items.BOWL)).toList();
                var served = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                if (!type.equals(FDRecipeTypes.COOKING) || inputs.size() != 3 || inputs.stream().anyMatch(s -> s.getCount() != 1)
                        || inputs.stream().noneMatch(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get()))
                        || inputs.stream().noneMatch(s -> s.is(ModItems.CRAB_MEAT.get()))
                        || inputs.stream().noneMatch(s -> s.is(ModItems.CRAB_ROE.get()))
                        // FD 1.3.4 displays both the stored meal and the bowl served from it.
                        || served.size() != 2 || served.stream().anyMatch(s -> !s.is(output.getItem()) || s.getCount() != 1))
                    throw new IllegalStateException("Noodle layout " + inputs + " -> " + served);
                LogUtils.getLogger().info("NOODLES JEI {} -> {}", inputs, served);
            }
            if (output.is(ModItems.CRAB_FRIED_RICE.get()) || output.is(ModItems.SEAFOOD_FRIED_RICE.get())
                    || output.is(ModItems.SEAFOOD_PAELLA.get()) || output.is(ModItems.ULTIMATE_UMAMI_FRIED_RICE.get())) {
                var inputs = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                if (inputs.stream().filter(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.RICE.get())).count() != 1
                        || inputs.stream().anyMatch(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get())))
                    throw new IllegalStateException("Raw rice " + inputs);
                for (var ingredient : recipe.getIngredients()) {
                    for (var option : ingredient.getItems()) {
                        if (inputs.stream().noneMatch(s -> s.is(option.getItem()))) throw new IllegalStateException("Missing " + option);
                    }
                }
                LogUtils.getLogger().info("RICE JEI {} -> {}", inputs, output);
            }
            if (output.is(ModItems.CRAB_LEG_SUSHI_ROLL.get())) {
                var slots = layout.getRecipeSlotsView();
                var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                var outputsInLayout = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(slot -> slot.getItemStacks()).toList();
                if (inputs.size() != 6 || inputs.stream().anyMatch(s -> s.getCount() != 1)
                        || inputs.stream().filter(s -> s.is(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get())).count() != 2
                        || inputs.stream().filter(s -> s.is(aquaticexpansion.registry.ModItems.COOKED_KING_CRAB_LEG.get())).count() != 1
                        || inputs.stream().filter(s -> s.is(Items.DRIED_KELP)).count() != 3
                        || outputsInLayout.size() != 1 || !outputsInLayout.get(0).is(output.getItem())
                        || outputsInLayout.get(0).getCount() != 1) throw new IllegalStateException("Sushi layout " + inputs);
                LogUtils.getLogger().info("SUSHI JEI crafting: {} -> {}", inputs, outputsInLayout);
            }
            if (recipe instanceof vectorwing.farmersdelight.common.crafting.CookingPotRecipe potRecipe) {
                var slots = layout.getRecipeSlotsView();
                var containers = slots.getSlotViews(RecipeIngredientRole.CATALYST).stream()
                        .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                boolean needsBowl = !potRecipe.getOutputContainer().isEmpty();
                if (containers.size() != (needsBowl ? 1 : 0)
                        || containers.stream().anyMatch(s -> !s.is(Items.BOWL) || s.getCount() != 1)) {
                    throw new IllegalStateException("Container " + recipe.getId() + containers);
                }
                boolean fishMeal = output.is(ModItems.TAI_MESHI.get()) || output.is(ModItems.BRAISED_SEA_BREAM.get())
                        || output.is(ModItems.STEAMED_SEA_BREAM.get()) || output.is(ModItems.STEAMED_GROUPER.get())
                        || output.is(ModItems.SWEET_AND_SOUR_GROUPER.get()) || output.is(ModItems.SCALLION_GROUPER.get());
                if (fishMeal || output.is(ModItems.OYSTER_OMELETTE.get()) || output.is(ModItems.FISH_AND_CHIPS.get())
                        || output.is(ModItems.KOMBU_DASHI.get())) {
                    var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT).stream()
                            .map(slot -> slot.getItemStacks().filter(s -> !s.isEmpty()).toList())
                            .filter(list -> !list.isEmpty()).toList();
                    var expected = new java.util.ArrayList<>(recipe.getIngredients().stream()
                            .map(i -> java.util.Arrays.stream(i.getItems()).map(ItemStack::getItem)
                                    .collect(java.util.stream.Collectors.toSet())).toList());
                    for (var options : inputs) {
                        if (options.stream().anyMatch(s -> s.getCount() != 1) || !expected.remove(options.stream()
                                .map(ItemStack::getItem).collect(java.util.stream.Collectors.toSet())))
                            throw new IllegalStateException("Ingredient slot " + options);
                    }
                    var served = slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                            .flatMap(slot -> slot.getItemStacks()).filter(s -> !s.isEmpty()).toList();
                    boolean singleServing = fishMeal || output.is(ModItems.KOMBU_DASHI.get());
                    if (!expected.isEmpty() || needsBowl != singleServing || served.size() != 2
                            || served.stream().anyMatch(s -> !s.is(output.getItem()) || s.getCount() != (singleServing ? 1 : 2)))
                        throw new IllegalStateException("Pot layout " + recipe.getId() + served);
                    LogUtils.getLogger().info("MEAL JEI {} container {} -> {}", inputs, containers, served);
                }
            }
            LogUtils.getLogger().info("JEI layout and lookup OK {}", recipe.getId());
        }
    }
}
