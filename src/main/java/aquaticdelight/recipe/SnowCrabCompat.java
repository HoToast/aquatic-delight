package aquaticdelight.recipe;

import aquaticdelight.AquaticDelight;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.resource.PathPackResources;

public final class SnowCrabCompat {
    private SnowCrabCompat() {}

    // The snow crab rebuild kept the leg ID but retired the body. The old release must not add its leg.
    public static boolean available() {
        return ForgeRegistries.ITEMS.containsKey(ResourceLocation.parse("aquatic_expansion:raw_king_crab_leg"))
                && !ForgeRegistries.ITEMS.containsKey(ResourceLocation.parse("aquatic_expansion:raw_king_crab_body"));
    }

    public static void addTagPack(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        event.addRepositorySource(out -> {
            if (!available()) return;
            var path = ModList.get().getModFileById(AquaticDelight.MOD_ID).getFile().findResource("snow_crab");
            var pack = Pack.readMetaAndCreate("aquatic_delight:snow_crab", Component.literal("Aquatic Delight · Snow Crab"),
                    true, id -> new PathPackResources(id, true, path), PackType.SERVER_DATA, Pack.Position.BOTTOM, PackSource.BUILT_IN);
            if (pack != null) out.accept(pack);
        });
    }
}
