package aquaticdelight.smoke;

import aquaticdelight.basket.BasketStorage;
import aquaticdelight.registry.ModItems;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

import static vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE;
import static vectorwing.farmersdelight.common.registry.ModItems.RICE;

final class NigiriSmoke {
    private record Sushi(String id, String ingredient, int hunger, float saturation) {}
    private record Portion(String id, int hunger, float saturation) {}
    private static final List<Portion> PORTIONS = List.of(
            new Portion("mackerel_slice", 3, 0.6F),
            new Portion("skipjack_tuna_slice", 4, 0.8F),
            new Portion("sailfish_slice", 4, 0.8F),
            new Portion("shark_slice", 4, 0.6F),
            new Portion("grouper_slice", 3, 0.8F),
            new Portion("sea_bream_slice", 3, 0.6F),
            new Portion("parrotfish_slice", 3, 0.6F),
            new Portion("toothfish_slice", 4, 0.8F),
            new Portion("hairtail_cut", 3, 0.6F),
            new Portion("barracuda_cut", 3, 0.6F),
            new Portion("anglerfish_slice", 3, 0.6F));
    private static final List<Sushi> SUSHI = List.of(
            new Sushi("aquatic_delight:mackerel_nigiri", "aquatic_delight:mackerel_slice", 7, 0.6F),
            new Sushi("aquatic_delight:skipjack_tuna_nigiri", "aquatic_delight:skipjack_tuna_slice", 8, 0.6F),
            new Sushi("aquatic_delight:sailfish_nigiri", "aquatic_delight:sailfish_slice", 8, 0.6F),
            new Sushi("aquatic_delight:grouper_nigiri", "aquatic_delight:grouper_slice", 8, 0.6F),
            new Sushi("aquatic_delight:sea_bream_nigiri", "aquatic_delight:sea_bream_slice", 7, 0.6F),
            new Sushi("aquatic_delight:parrotfish_nigiri", "aquatic_delight:parrotfish_slice", 7, 0.6F),
            new Sushi("aquatic_delight:toothfish_nigiri", "aquatic_delight:toothfish_slice", 8, 0.6F),
            new Sushi("aquatic_delight:cuttlefish_nigiri", "aquatic_expansion:raw_cuttlefish", 7, 0.6F),
            new Sushi("aquatic_delight:aburi_cod_nigiri", "farmersdelight:cooked_cod_slice", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_salmon_nigiri", "farmersdelight:cooked_salmon_slice", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_mackerel_nigiri", "aquatic_delight:cooked_mackerel_slice", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_skipjack_tuna_nigiri", "aquatic_delight:cooked_skipjack_tuna_slice", 8, 0.9F),
            new Sushi("aquatic_delight:aburi_sailfish_nigiri", "aquatic_delight:cooked_sailfish_slice", 8, 0.9F),
            new Sushi("aquatic_delight:aburi_grouper_nigiri", "aquatic_delight:cooked_grouper_slice", 8, 0.9F),
            new Sushi("aquatic_delight:aburi_sea_bream_nigiri", "aquatic_delight:cooked_sea_bream_slice", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_parrotfish_nigiri", "aquatic_delight:cooked_parrotfish_slice", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_toothfish_nigiri", "aquatic_delight:cooked_toothfish_slice", 8, 0.9F),
            new Sushi("aquatic_delight:aburi_cuttlefish_nigiri", "aquatic_expansion:cooked_cuttlefish", 7, 0.9F),
            new Sushi("aquatic_delight:aburi_mixed_fish_nigiri", "aquatic_expansion:cooked_tropical_fish", 6, 0.9F),
            new Sushi("farmersdelight:cod_roll", "farmersdelight:cod_slice", 7, 0.6F),
            new Sushi("farmersdelight:salmon_roll", "farmersdelight:salmon_slice", 7, 0.6F));

    static void run(ServerLevel level) {
        var player = FakePlayerFactory.get(level, new GameProfile(
                UUID.fromString("4790897a-1037-477d-99ff-ff540855af6a"), "NigiriQA"));
        var basket = new BasketStorage(new ItemStack(ModItems.FISH_BASKET.get()), () -> {});
        check(basket.getContainerSize() > 0, "empty schema");
        for (var p : PORTIONS) {
            var cooked = item("aquatic_delight:cooked_" + p.id);
            SkewerSmoke.eat(level, cooked, p.hunger, p.saturation);
            check(!basket.canAddItem(new ItemStack(cooked)), "cooked fish in basket");
            cook(level, item("aquatic_delight:" + p.id), cooked, 0.2F, 0);
        }
        for (var fish : List.of("cod", "salmon")) {
            cook(level, item("farmersdelight:" + fish + "_slice"),
                    item("farmersdelight:cooked_" + fish + "_slice"), 0.35F, 0.35F);
        }
        LogUtils.getLogger().info("PORTIONS PASS | 13 fish x 3 devices, time, quantity and XP");
        for (var spec : SUSHI) {
            var fish = item(spec.ingredient);
            var sushi = item(spec.id);
            if (spec.id.startsWith("aquatic_delight:")) {
                SkewerSmoke.eat(level, sushi, spec.hunger, spec.saturation);
                check(!basket.canAddItem(new ItemStack(sushi)), "sushi in basket");
                check(level.getRecipeManager().getRecipes().stream()
                        .filter(r -> r.getResultItem(level.registryAccess()).is(sushi)).count() == 1, "alternative " + sushi);
            }
            var grid = new TransientCraftingContainer(player.inventoryMenu, 2, 2);
            grid.setItem(0, new ItemStack(fish));
            grid.setItem(2, new ItemStack(COOKED_RICE.get()));
            grid.setItem(3, new ItemStack(fish));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
            check(recipe instanceof ShapelessRecipe && recipe.getId().toString().equals(spec.id), spec.id);
            var result = recipe.assemble(grid, level.registryAccess());
            check(result.is(sushi) && result.getCount() == 2, "yield " + sushi);
            for (var candidate : ForgeRegistries.ITEMS.getValues()) {
                grid.setItem(0, new ItemStack(candidate));
                check(recipe.matches(grid, level) == (candidate == fish), "mixed " + candidate + " / " + sushi);
                grid.setItem(3, new ItemStack(candidate));
                check(recipe.matches(grid, level) == (candidate == fish), "wrong fish " + candidate + " / " + sushi);
                grid.setItem(3, new ItemStack(fish));
            }
            grid.setItem(0, new ItemStack(fish));
            grid.setItem(2, new ItemStack(RICE.get()));
            check(!recipe.matches(grid, level), "raw rice");
            batch(player, player.inventoryMenu, 4, fish, sushi);
            batch(player, new CraftingMenu(40, player.getInventory(),
                    net.minecraft.world.inventory.ContainerLevelAccess.create(level, player.blockPosition())), 9, fish, sushi);
        }
        LogUtils.getLogger().info("NIGIRI PASS | 19 new + 2 original, {} candidates, 2x2 and 3x3 shift batches",
                ForgeRegistries.ITEMS.getValues().size());
    }

    static void cook(ServerLevel level, Item raw, Item cooked, float xp, float campfireXp) {
        SkewerSmoke.cook(level, raw, cooked, RecipeType.SMELTING, 100, xp);
        SkewerSmoke.cook(level, raw, cooked, RecipeType.SMOKING, 50, xp);
        SkewerSmoke.cook(level, raw, cooked, RecipeType.CAMPFIRE_COOKING, 300, campfireXp);
    }

    static void batch(ServerPlayer player, AbstractContainerMenu menu, int last, Item fish, Item sushi) {
        var inv = player.getInventory();
        inv.clearContent();
        menu.getSlot(1).set(new ItemStack(fish, 4));
        menu.getSlot(last).set(new ItemStack(fish, 4));
        menu.getSlot(2).set(new ItemStack(COOKED_RICE.get(), 4));
        check(menu.getSlot(0).getItem().is(sushi), "preview " + last + " " + sushi);
        menu.clicked(0, 0, ClickType.QUICK_MOVE, player);
        check(inv.countItem(sushi) == 8 && inv.countItem(Items.BOWL) == 3
                && menu.getSlot(2).getItem().is(Items.BOWL) && menu.getSlot(2).getItem().getCount() == 1
                && !menu.getSlot(1).hasItem() && !menu.getSlot(last).hasItem()
                && !menu.getSlot(0).hasItem(), "shift batch " + sushi + " " + last);
        menu.getSlot(2).set(ItemStack.EMPTY);
        inv.clearContent();
    }

    private static Item item(String id) {
        var key = ResourceLocation.parse(id);
        check(ForgeRegistries.ITEMS.containsKey(key), id);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Nigiri test: " + message);
    }
}
