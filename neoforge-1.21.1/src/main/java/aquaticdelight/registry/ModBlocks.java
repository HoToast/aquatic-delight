package aquaticdelight.registry;

import aquaticdelight.AquaticDelight;
import aquaticdelight.crop.IngredientCrop;
import aquaticdelight.crop.WildIngredientBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, AquaticDelight.MOD_ID);

    public static final DeferredHolder<Block, IngredientCrop> SCALLIONS =
            BLOCKS.register("scallions", IngredientCrop::new);
    public static final DeferredHolder<Block, IngredientCrop> WASABI =
            BLOCKS.register("wasabi", IngredientCrop::new);
    public static final DeferredHolder<Block, WildIngredientBlock> WILD_SCALLIONS =
            BLOCKS.register("wild_scallions", () -> new WildIngredientBlock(false));
    public static final DeferredHolder<Block, WildIngredientBlock> WILD_WASABI =
            BLOCKS.register("wild_wasabi", () -> new WildIngredientBlock(true));

    public static final DeferredHolder<Block, aquaticdelight.basket.BasketBlock> FISH_BASKET =
            BLOCKS.register("fish_basket", aquaticdelight.basket.BasketBlock::new);

    private ModBlocks() {}
}
