package aquaticdelight.crop;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;

/** The planted BlockItem doubles as the harvest and the pick-block result. */
public final class IngredientCrop extends CropBlock {
    public IngredientCrop() {
        super(Properties.copy(Blocks.CARROTS));
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return asItem();
    }
}
