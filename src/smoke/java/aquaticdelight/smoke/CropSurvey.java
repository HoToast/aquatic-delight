package aquaticdelight.smoke;

import aquaticdelight.registry.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Unit;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Read-only census of finished chunks, with no feature invocation or placement commands. */
final class CropSurvey {
    private static final Set<String> SCALLION_BIOMES = Set.of("plains", "sunflower_plains", "meadow",
            "forest", "birch_forest", "flower_forest", "cherry_grove", "taiga", "river");
    private static final Set<String> WASABI_BIOMES = Set.of("cherry_grove", "meadow", "taiga",
            "old_growth_pine_taiga", "old_growth_spruce_taiga", "lush_caves", "birch_forest", "forest", "river");
    private final ServerLevel level;
    private final Set<ChunkPos> seen = new HashSet<>();
    private final Map<String, Integer> counts = new TreeMap<>();
    private int onions, wasabi, cave, invalid;

    CropSurvey(ServerLevel level) {
        this.level = level;
    }

    void run(long expectedSeed) {
        if (level.getSeed() != expectedSeed) throw new IllegalStateException("Wrong survey world");
        sample("spawn", new ChunkPos(level.getSharedSpawnPos()), 10);
        sample("lush", locate(true), 9);
        sample("river", locate(false), 7);
        LogUtils.getLogger().info("CENSUS TOTAL seed={} chunks={} scallions={} wasabi={} underground={} invalid={} biomes={}",
                level.getSeed(), seen.size(), onions, wasabi, cave, invalid, counts);
        if (invalid != 0) throw new IllegalStateException("Invalid wild plant sites: " + invalid);
    }

    // Pick sites by biome noise only, before inspecting terrain or vegetation.
    private ChunkPos locate(boolean lush) {
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        int best = -1;
        ChunkPos result = null;
        for (int x = -144; x <= 144; x += 8) {
            for (int z = -144; z <= 144; z += 8) {
                int score = 0;
                for (int dx = -6; dx <= 6; dx += 3) {
                    for (int dz = -6; dz <= 6; dz += 3) {
                        var biome = source.getNoiseBiome((x + dx) * 4, lush ? 3 : 16, (z + dz) * 4, sampler);
                        if (lush) {
                            if (biome.is(Biomes.LUSH_CAVES)) score++;
                        } else if (biome.is(Biomes.RIVER)) {
                            score += 2;
                        } else if (biome.is(Biomes.PLAINS) || biome.is(Biomes.FOREST)) {
                            score++;
                        }
                    }
                }
                if (score > best) {
                    best = score;
                    result = new ChunkPos(x, z);
                }
            }
        }
        return result;
    }

    private void sample(String name, ChunkPos center, int radius) {
        int before = seen.size(), s = onions, w = wasabi, c = cave;
        var source = level.getChunkSource();
        LogUtils.getLogger().info("CENSUS start {} at {} radius={}", name, center, radius);
        source.addRegionTicket(TicketType.START, center, radius + 1, Unit.INSTANCE);
        try {
            ChunkPos.rangeClosed(center, radius).filter(seen::add).forEach(p ->
                    level.getChunk(p.x, p.z).findBlocks(state -> state.is(ModBlocks.WILD_SCALLIONS.get())
                            || state.is(ModBlocks.WILD_WASABI.get()), this::inspect));
        } finally {
            source.removeRegionTicket(TicketType.START, center, radius + 1, Unit.INSTANCE);
        }
        LogUtils.getLogger().info("CENSUS {} seed={} center={} chunks={} scallions={} wasabi={} underground={}",
                name, level.getSeed(), center, seen.size() - before, onions - s, wasabi - w, cave - c);
    }

    private void inspect(BlockPos pos, BlockState state) {
        String biome = level.getBiome(pos).unwrapKey().orElseThrow().location().getPath();
        boolean isWasabi = state.is(ModBlocks.WILD_WASABI.get());
        boolean valid = state.getFluidState().isEmpty() && state.canSurvive(level, pos);
        if (isWasabi) {
            wasabi++;
            var base = level.getBlockState(pos.below());
            valid &= WASABI_BIOMES.contains(biome) && (base.is(Blocks.GRASS_BLOCK) || base.is(Blocks.DIRT)
                    || base.is(Blocks.MOSS_BLOCK) || base.is(Blocks.CLAY));
            boolean water = false;
            for (int x = -2; x <= 2; ++x) for (int z = -2; z <= 2; ++z) {
                if (x * x + z * z > 4) continue;
                for (int y = -2; y <= 0; ++y) {
                    var bank = level.getBlockState(pos.offset(x, y, z));
                    water |= bank.is(Blocks.WATER) && bank.getFluidState().isSource();
                }
            }
            valid &= water;
            if (biome.equals("lush_caves")) {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                valid &= pos.getY() < top;
                cave++;
                LogUtils.getLogger().info("CENSUS cave plant={} top={} soil={} water={}", pos, top, base, water);
            }
        } else {
            onions++;
            valid &= SCALLION_BIOMES.contains(biome) && level.getBlockState(pos.below()).is(net.minecraft.tags.BlockTags.DIRT);
        }
        if (!valid) {
            invalid++;
            LogUtils.getLogger().error("CENSUS invalid {} at {} biome={}", state, pos, biome);
        }
        counts.merge((isWasabi ? "wasabi/" : "scallions/") + biome, 1, Integer::sum);
    }
}
