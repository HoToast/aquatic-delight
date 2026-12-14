package aquaticdelight.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** One rarity roll and one horizontal centre per patch, independent of the number of cave floors. */
public final class WildCropPatch extends Feature<WildCropPatch.Config> {
    public record Config(BlockState plant, TagKey<Biome> biomes, TagKey<Block> ground, IntProvider count,
                         int radius, int waterRadius, boolean underground) implements FeatureConfiguration {
        static final Codec<Config> CODEC = RecordCodecBuilder.create(b -> b.group(
                BlockState.CODEC.fieldOf("plant").forGetter(Config::plant),
                TagKey.hashedCodec(Registries.BIOME).fieldOf("biomes").forGetter(Config::biomes),
                TagKey.hashedCodec(Registries.BLOCK).fieldOf("ground").forGetter(Config::ground),
                IntProvider.codec(1, 64).fieldOf("count").forGetter(Config::count),
                Codec.intRange(1, 8).fieldOf("radius").forGetter(Config::radius),
                Codec.intRange(0, 4).optionalFieldOf("water_radius", 0).forGetter(Config::waterRadius),
                Codec.BOOL.optionalFieldOf("underground", false).forGetter(Config::underground)
        ).apply(b, Config::new));
    }

    public WildCropPatch() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int r = config.radius();
        int target = config.count().sample(context.random());
        int placed = 0;
        Integer floor = null;

        // betweenClosedStream reuses a mutable position, so freeze each column before shuffling.
        var columns = BlockPos.betweenClosedStream(origin.offset(-r, 0, -r), origin.offset(r, 0, r))
                .filter(p -> p.distSqr(origin) <= r * r).map(BlockPos::immutable);
        for (BlockPos column : Util.toShuffledList(columns, context.random())) {
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
            int start = top;
            int end = top;
            if (config.underground()) {
                // Search below the surface. Keep subsequent plants on the same cave floor.
                start = floor == null ? top - 2 : Math.min(top - 2, floor + 2);
                end = floor == null ? level.getMinBuildHeight() + 1 : floor - 2;
            }
            BlockPos.MutableBlockPos pos = column.mutable();
            for (int y = start; y >= end; --y) {
                pos.setY(y);
                if (!canPlace(level, pos, config)) continue;
                if (level.setBlock(pos, config.plant(), Block.UPDATE_CLIENTS)) {
                    if (floor == null) floor = y;
                    if (++placed == target) return true;
                }
                break;
            }
        }
        return placed != 0;
    }

    private static boolean canPlace(WorldGenLevel level, BlockPos pos, Config config) {
        if (!level.isEmptyBlock(pos) || !level.getBlockState(pos.below()).is(config.ground())) return false;
        if (!level.getBiome(pos).is(config.biomes()) || !config.plant().canSurvive(level, pos)) return false;
        int radius = config.waterRadius();
        if (radius == 0) return true;

        BlockPos soil = pos.below();
        for (BlockPos neighbor : BlockPos.betweenClosed(soil.offset(-radius, -1, -radius),
                soil.offset(radius, 1, radius))) {
            int dx = neighbor.getX() - pos.getX();
            int dz = neighbor.getZ() - pos.getZ();
            if (dx * dx + dz * dz > radius * radius) continue;
            BlockState water = level.getBlockState(neighbor);
            if (water.is(Blocks.WATER) && water.getFluidState().isSource()) return true;
        }
        return false;
    }
}
