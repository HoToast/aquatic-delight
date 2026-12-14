package aquaticdelight;

import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import aquaticdelight.worldgen.WildCropPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(AquaticDelight.MOD_ID)
public final class AquaticDelight {
    public static final String MOD_ID = "aquatic_delight";
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MOD_ID);

    public AquaticDelight(IEventBus bus) {
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        aquaticdelight.basket.Baskets.register(bus);
        TABS.register("ingredients", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.aquatic_delight.ingredients"))
                .icon(() -> ModItems.MACKEREL_SLICE.get().getDefaultInstance())
                .displayItems((parameters, output) -> ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                .build());
        TABS.register(bus);
        FEATURES.register("wild_crop_patch", WildCropPatch::new);
        FEATURES.register(bus);
        bus.addListener(this::creativeTabs);
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.WILD_SCALLIONS.get());
            event.accept(ModItems.WILD_WASABI.get());
            event.accept(ModItems.SCALLION.get());
            event.accept(ModItems.WASABI.get());
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.SCALLION.get());
            event.accept(ModItems.CHOPPED_SCALLIONS.get());
            ModItems.FISH_PORTIONS.forEach(item -> event.accept(item.get()));
            ModItems.COOKED_FISH_PORTIONS.forEach(item -> event.accept(item.get()));
            ModItems.SKEWERS.forEach(item -> event.accept(item.get()));
            ModItems.FISH_PRODUCTS.forEach(item -> event.accept(item.get()));
            event.accept(ModItems.TAKOYAKI.get());
            event.accept(ModItems.OYSTER_OMELETTE.get());
            event.accept(ModItems.FISH_AND_CHIPS.get());
            event.accept(ModItems.TUNA_SANDWICH.get());
            event.accept(ModItems.TUNA_SALAD.get());
            event.accept(ModItems.BOUILLABAISSE.get());
            event.accept(ModItems.ODEN.get());
            event.accept(ModItems.MARMITAKO.get());
            event.accept(ModItems.SEAFOOD_CHOWDER.get());
            event.accept(ModItems.STEAMED_GROUPER.get());
            event.accept(ModItems.SWEET_AND_SOUR_GROUPER.get());
            event.accept(ModItems.SCALLION_GROUPER.get());
            event.accept(ModItems.TAI_MESHI.get());
            event.accept(ModItems.BRAISED_SEA_BREAM.get());
            event.accept(ModItems.STEAMED_SEA_BREAM.get());
            event.accept(ModItems.BRAISED_HAIRTAIL.get());
            event.accept(ModItems.PAN_FRIED_TOOTHFISH.get());
            event.accept(ModItems.CREAMY_TOOTHFISH.get());
            event.accept(ModItems.SEARED_BLUEFIN_TUNA_STEAK.get());
            event.accept(ModItems.SEAFOOD_PASTA.get());
            event.accept(ModItems.TUNA_PASTA.get());
            event.accept(ModItems.CREAMY_SALMON_PASTA.get());
            event.accept(ModItems.RAMEN.get());
            event.accept(ModItems.FISH_BALL_SOUP.get());
            event.accept(ModItems.CURRY_FISH_BALLS.get());
            event.accept(ModItems.KOMBU_DASHI.get());
            ModItems.NIGIRI.forEach(item -> event.accept(item.get()));
            event.accept(ModItems.CRAB_LEG_SUSHI_ROLL.get());
            event.accept(ModItems.CRAB_LEG_SUSHI.get());
            event.accept(ModItems.BLUEFIN_TUNA_SUSHI_ROLL.get());
            event.accept(ModItems.BLUEFIN_TUNA_MAKI.get());
            event.accept(ModItems.NEGITORO.get());
            event.accept(ModItems.UNI_GUNKAN.get());
            event.accept(ModItems.CRAB_ROE_GUNKAN.get());
            event.accept(ModItems.NEGITORO_GUNKAN.get());
            event.accept(ModItems.SKIPJACK_TUNA_ONIGIRI.get());
            event.accept(ModItems.BONITO_FLAKES_ONIGIRI.get());
            event.accept(ModItems.CRAB_MEAT.get());
            event.accept(ModItems.COOKED_CRAB_MEAT.get());
            event.accept(ModItems.CRAB_ROE.get());
            event.accept(ModItems.SEA_URCHIN_ROE.get());
            event.accept(ModItems.CRAB_FRIED_RICE.get());
            event.accept(ModItems.CRAB_ROE_NOODLES.get());
            event.accept(ModItems.SEAFOOD_FRIED_RICE.get());
            event.accept(ModItems.SEAFOOD_PAELLA.get());
            event.accept(ModItems.ULTIMATE_UMAMI_FRIED_RICE.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FISH_BASKET.get());
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.WASABI.get());
            event.accept(ModItems.WASABI_PASTE.get());
        }
    }
}
