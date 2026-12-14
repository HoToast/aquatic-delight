package aquaticdelight.crop;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Farmer's Delight style spread without flower or suspicious-stew behavior. */
public final class WildIngredientBlock extends BushBlock implements BonemealableBlock {
    private static final MapCodec<WildIngredientBlock> CODEC = com.mojang.serialization.Codec.BOOL.fieldOf("grows_on_clay")
            .xmap(WildIngredientBlock::new, plant -> plant.growsOnClay);

    @Override
    protected MapCodec<WildIngredientBlock> codec() {
        return CODEC;
    }

    private final boolean growsOnClay;

    public WildIngredientBlock(boolean growsOnClay) {
        super(Properties.ofFullCopy(Blocks.DANDELION));
        this.growsOnClay = growsOnClay;
    }

    @Override
    protected boolean mayPlaceOn(BlockState soil, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(soil, level, pos) || (growsOnClay && soil.is(Blocks.CLAY));
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.8F;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int remaining = 10;
        for (BlockPos nearby : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(nearby).is(this) && --remaining == 0) return;
        }

        // A short random walk creates at most one new plant. Water is a worldgen constraint only.
        BlockPos target = pos;
        for (int step = 0; step < 4; step++) {
            BlockPos next = target.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2),
                    random.nextInt(3) - 1);
            if (level.isEmptyBlock(next) && state.canSurvive(level, next)) target = next;
        }
        if (!target.equals(pos)) level.setBlock(target, state, UPDATE_CLIENTS);
    }
}
