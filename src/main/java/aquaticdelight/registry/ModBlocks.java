package aquaticdelight.registry;

import aquaticdelight.AquaticDelight;
import aquaticdelight.crop.IngredientCrop;
import aquaticdelight.crop.WildIngredientBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, AquaticDelight.MOD_ID);

    public static final RegistryObject<IngredientCrop> SCALLIONS =
            BLOCKS.register("scallions", IngredientCrop::new);
    public static final RegistryObject<IngredientCrop> WASABI =
            BLOCKS.register("wasabi", IngredientCrop::new);
    public static final RegistryObject<WildIngredientBlock> WILD_SCALLIONS =
            BLOCKS.register("wild_scallions", () -> new WildIngredientBlock(false));
    public static final RegistryObject<WildIngredientBlock> WILD_WASABI =
            BLOCKS.register("wild_wasabi", () -> new WildIngredientBlock(true));

    public static final RegistryObject<aquaticdelight.basket.BasketBlock> FISH_BASKET =
            BLOCKS.register("fish_basket", aquaticdelight.basket.BasketBlock::new);

    private ModBlocks() {}
}
