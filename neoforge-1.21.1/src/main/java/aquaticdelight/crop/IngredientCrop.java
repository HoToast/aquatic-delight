package aquaticdelight.crop;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

/** The planted BlockItem doubles as the harvest and the pick-block result. */
public final class IngredientCrop extends CropBlock {
    private static final MapCodec<IngredientCrop> CODEC = MapCodec.unit(IngredientCrop::new);

    @Override
    public MapCodec<IngredientCrop> codec() {
        return CODEC;
    }

    public IngredientCrop() {
        super(Properties.ofFullCopy(Blocks.CARROTS));
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return asItem();
    }
}
