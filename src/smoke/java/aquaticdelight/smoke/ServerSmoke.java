package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import net.minecraftforge.registries.ForgeRegistries;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.RiceBlock;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.common.registry.ModRecipeSerializers;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

/** Runs only with runServer -Psmoke. No test objects are registered. */
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID)
public final class ServerSmoke {
    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        var server = event.getServer();
        if (!server.isDedicatedServer()) return;
        var recipes = server.getRecipeManager();
        var level = server.overworld();
        if (Boolean.getBoolean("aquaticdelight.finaleOnly")) {
            FinaleSmoke.run(level);
            server.halt(false);
            return;
        }
        if (Boolean.getBoolean("aquaticdelight.bluefinOnly")) {
            BluefinSmoke.run(level);
            server.halt(false);
            return;
        }
        var registries = server.registryAccess();

        Item bream = aquaticexpansion.registry.ModItems.RAW_SEA_BREAM.get();
        check(ForgeRegistries.ITEMS.getValue(id("aquatic_expansion:raw_sea_bream")) == bream, "bream ID");
        TagKey<Item> fish = TagKey.create(Registries.ITEM, id("aquatic_expansion:fish_food_raw_fish"));
        check(new ItemStack(bream).is(fish) && new ItemStack(aquaticexpansion.registry.ModItems.RAW_MACKEREL.get()).is(fish),
                "Aquatic Expansion fish tag");
        check(new ItemStack(bream).is(TagKey.create(Registries.ITEM, id("forge:raw_fishes"))), "shared fish tag");
        var furnace = new SimpleContainer(new ItemStack(bream));
        var smelting = recipes.getRecipeFor(RecipeType.SMELTING, furnace, level).orElseThrow();
        check(smelting.assemble(furnace, registries).is(aquaticexpansion.registry.ModItems.COOKED_SEA_BREAM.get()),
                "sea bream smelting");

        var cutting = (CuttingBoardRecipe) recipes.byKey(id("farmersdelight:cutting/salmon")).orElseThrow();
        var board = new RecipeWrapper(new ItemStackHandler(1));
        board.setItem(0, new ItemStack(Items.SALMON));
        check(cutting.getType() == ModRecipeTypes.CUTTING.get()
                && cutting.getSerializer() == ModRecipeSerializers.CUTTING.get()
                && cutting.matches(board, level)
                && cutting.getResults().stream().anyMatch(s -> s.is(ModItems.SALMON_SLICE.get()) && s.getCount() == 2),
                "salmon cutting");

        var cooking = (CookingPotRecipe) recipes.byKey(id("farmersdelight:cooking/fish_stew")).orElseThrow();
        var pot = new RecipeWrapper(new ItemStackHandler(CookingPotRecipe.INPUT_SLOTS));
        pot.setItem(0, new ItemStack(bream));
        pot.setItem(1, new ItemStack(ModItems.TOMATO_SAUCE.get()));
        pot.setItem(2, new ItemStack(ModItems.ONION.get()));
        check(cooking.getType() == ModRecipeTypes.COOKING.get()
                && cooking.getSerializer() == ModRecipeSerializers.COOKING.get()
                && cooking.matches(pot, level), "fish stew with sea bream");
        var stew = cooking.assemble(pot, registries);
        check(stew.is(ModItems.FISH_STEW.get()) && stew.is(ModTags.Items.MEALS), "meal output and tag");

        var feast = (FeastBlock) ModBlocks.ROAST_CHICKEN_BLOCK.get();
        check(feast.getMaxServings() > 0 && feast.getServingItem(feast.defaultBlockState()).is(ModItems.ROAST_CHICKEN.get())
                && new ItemStack(feast).is(ModTags.Items.FEASTS), "roast chicken feast");
        check(ModBlocks.RICE_CROP.get() instanceof RiceBlock, "rice crop");
        check(FoodValues.nourishment(100).getEffect() == ModEffects.NOURISHMENT.get()
                && ForgeRegistries.MOB_EFFECTS.getValue(id("farmersdelight:comfort")) == ModEffects.COMFORT.get(),
                "food effects");
        LogUtils.getLogger().info("Aquatic Delight SERVER PASS | bream smelting, fish tags, salmon cutting, "
                + "fish stew with sea bream, meals, roast chicken feast, rice, nourishment, comfort");
        Long seed = Long.getLong("aquaticdelight.surveySeed");
        if (seed != null) new CropSurvey(level).run(seed);
        else {
            new CropSmoke(level).run();
            FishSmoke.run(level);
            KnifeSmoke.run(level);
            SkewerSmoke.run(level);
            MalletSmoke.run(level);
        }
        if (seed == null) new BonitoSmoke(level).run(System.getProperty("aquaticdelight.bonitoPhase", "normal"));
        if (seed == null) MealSmoke.run(level);
        if (seed == null) CrabSmoke.run(level);
        if (seed == null) TakoyakiSmoke.run(level);
        if (seed == null) StreetFoodSmoke.run(level);
        if (seed == null) BreamGrouperSmoke.run(level);
        if (seed == null) SushiSmoke.run(level);
        if (seed == null) NigiriSmoke.run(level);
        if (seed == null) CuriosSmoke.run(level);
        if (seed == null) aquaticdelight.basket.BasketSmoke.run(level);
        server.halt(false);
    }

    private static ResourceLocation id(String value) {
        return ResourceLocation.parse(value);
    }

    private static void check(boolean ok, String description) {
        if (!ok) throw new IllegalStateException("Aquatic Delight smoke check failed: " + description);
    }
}
