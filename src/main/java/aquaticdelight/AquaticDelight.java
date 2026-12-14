package aquaticdelight;

import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import aquaticdelight.worldgen.WildCropPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(AquaticDelight.MOD_ID)
public final class AquaticDelight {
    public static final String MOD_ID = "aquatic_delight";
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MOD_ID);

    public AquaticDelight(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        aquaticdelight.basket.Baskets.register(bus);
        bus.addListener(aquaticdelight.recipe.SnowCrabCompat::addTagPack);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(aquaticdelight.recipe.FixedChanceResult::onReload);
        TABS.register("ingredients", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.aquatic_delight.ingredients"))
                .icon(() -> ModItems.MACKEREL_SLICE.get().getDefaultInstance())
                .displayItems((parameters, output) -> ModItems.ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                .build());
        TABS.register(bus);
        FEATURES.register("wild_crop_patch", WildCropPatch::new);
        FEATURES.register(bus);
        bus.addListener(this::setup);
        bus.addListener(this::creativeTabs);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ComposterBlock.COMPOSTABLES.put(ModItems.SCALLION.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.CHOPPED_SCALLIONS.get(), 0.30F);
            ComposterBlock.COMPOSTABLES.put(ModItems.WASABI.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.WASABI_PASTE.get(), 0.30F);
            ComposterBlock.COMPOSTABLES.put(ModItems.WILD_SCALLIONS.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.WILD_WASABI.get(), 0.65F);
        });
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.WILD_SCALLIONS);
            event.accept(ModItems.WILD_WASABI);
            event.accept(ModItems.SCALLION);
            event.accept(ModItems.WASABI);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.SCALLION);
            event.accept(ModItems.CHOPPED_SCALLIONS);
            ModItems.FISH_PORTIONS.forEach(event::accept);
            ModItems.COOKED_FISH_PORTIONS.forEach(event::accept);
            ModItems.SKEWERS.forEach(event::accept);
            ModItems.FISH_PRODUCTS.forEach(event::accept);
            event.accept(ModItems.TAKOYAKI);
            event.accept(ModItems.OYSTER_OMELETTE);
            event.accept(ModItems.FISH_AND_CHIPS);
            event.accept(ModItems.TUNA_SANDWICH);
            event.accept(ModItems.TUNA_SALAD);
            event.accept(ModItems.BOUILLABAISSE);
            event.accept(ModItems.ODEN);
            event.accept(ModItems.MARMITAKO);
            event.accept(ModItems.SEAFOOD_CHOWDER);
            event.accept(ModItems.STEAMED_GROUPER);
            event.accept(ModItems.SWEET_AND_SOUR_GROUPER);
            event.accept(ModItems.SCALLION_GROUPER);
            event.accept(ModItems.TAI_MESHI);
            event.accept(ModItems.BRAISED_SEA_BREAM);
            event.accept(ModItems.STEAMED_SEA_BREAM);
            event.accept(ModItems.BRAISED_HAIRTAIL);
            event.accept(ModItems.PAN_FRIED_TOOTHFISH);
            event.accept(ModItems.CREAMY_TOOTHFISH);
            event.accept(ModItems.SEARED_BLUEFIN_TUNA_STEAK);
            event.accept(ModItems.SEAFOOD_PASTA);
            event.accept(ModItems.TUNA_PASTA);
            event.accept(ModItems.CREAMY_SALMON_PASTA);
            event.accept(ModItems.RAMEN);
            event.accept(ModItems.FISH_BALL_SOUP);
            event.accept(ModItems.CURRY_FISH_BALLS);
            event.accept(ModItems.KOMBU_DASHI);
            ModItems.NIGIRI.forEach(event::accept);
            event.accept(ModItems.CRAB_LEG_SUSHI_ROLL);
            event.accept(ModItems.CRAB_LEG_SUSHI);
            event.accept(ModItems.BLUEFIN_TUNA_SUSHI_ROLL);
            event.accept(ModItems.BLUEFIN_TUNA_MAKI);
            event.accept(ModItems.NEGITORO);
            event.accept(ModItems.UNI_GUNKAN);
            event.accept(ModItems.CRAB_ROE_GUNKAN);
            event.accept(ModItems.NEGITORO_GUNKAN);
            event.accept(ModItems.SKIPJACK_TUNA_ONIGIRI);
            event.accept(ModItems.BONITO_FLAKES_ONIGIRI);
            event.accept(ModItems.CRAB_MEAT);
            event.accept(ModItems.COOKED_CRAB_MEAT);
            event.accept(ModItems.CRAB_ROE);
            event.accept(ModItems.SEA_URCHIN_ROE);
            event.accept(ModItems.CRAB_FRIED_RICE);
            event.accept(ModItems.CRAB_ROE_NOODLES);
            event.accept(ModItems.SEAFOOD_FRIED_RICE);
            event.accept(ModItems.SEAFOOD_PAELLA);
            event.accept(ModItems.ULTIMATE_UMAMI_FRIED_RICE);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FISH_BASKET);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.WASABI);
            event.accept(ModItems.WASABI_PASTE);
        }
    }
}
