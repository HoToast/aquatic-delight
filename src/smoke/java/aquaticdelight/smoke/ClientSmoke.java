package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import aquaticdelight.basket.client.BasketLidRenderer;
import aquaticdelight.registry.ModBlocks;
import aquaticdelight.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

/** Check the initial resource reload at the menu or in a quick-play world. */
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class ClientSmoke {
    private static boolean checked;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (checked || event.phase != TickEvent.Phase.END) return;
        var game = Minecraft.getInstance();
        if ((!(game.screen instanceof TitleScreen) && (game.level == null || game.player == null)) || game.getOverlay() != null) return;
        for (String mod : List.of("aquatic_expansion", "farmersdelight", AquaticDelight.MOD_ID)) {
            var info = ModList.get().getModContainerById(mod).orElseThrow().getModInfo();
            LogUtils.getLogger().info("Loaded {} {}", info.getModId(), info.getVersion());
        }
        for (String resource : List.of("aquatic_expansion:textures/item/raw_sea_bream.png",
                "farmersdelight:textures/item/fish_stew.png", "aquatic_delight:lang/zh_cn.json",
                "aquatic_delight:lang/en_us.json")) {
            game.getResourceManager().getResource(ResourceLocation.parse(resource)).orElseThrow();
        }
        checkModels(game);
        checked = true;
        LogUtils.getLogger().info("Aquatic Delight CLIENT PASS | resource reload, three mods, textures and languages");
    }

    private static void checkModels(Minecraft game) {
        expectTexture(game.getModelManager().getModel(BasketLidRenderer.MODEL), "block/fish_basket");
        var models = game.getItemRenderer().getItemModelShaper();
        for (var entry : ModItems.ITEMS.getEntries()) {
            var stack = new ItemStack(entry.get());
            String path = entry.getId().getPath();
            String texture = (path.startsWith("wild_") ? "block/" : "item/") + path;
            expectTexture(models.getItemModel(stack), texture);
            for (String lang : List.of("en_us", "zh_cn")) {
                var file = ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, "lang/" + lang + ".json");
                try (var reader = game.getResourceManager().openAsReader(file)) {
                    String name = GsonHelper.getAsString(GsonHelper.parse(reader), stack.getDescriptionId());
                    if (name.isBlank() || (lang.equals(game.options.languageCode)
                            && !name.equals(stack.getHoverName().getString()))) {
                        throw new IllegalStateException("Invalid name for " + path + " in " + lang);
                    }
                    LogUtils.getLogger().info("ITEM MODEL {} {} {}", entry.getId(), lang, name);
                } catch (IOException error) {
                    throw new UncheckedIOException(error);
                }
            }
        }
        for (var entry : ModBlocks.BLOCKS.getEntries()) {
            for (BlockState state : entry.get().getStateDefinition().getPossibleStates()) {
                var model = game.getBlockRenderer().getBlockModel(state);
                if (entry.get() == ModBlocks.FISH_BASKET.get()) {
                    expectTexture(model, "block/fish_basket");
                    continue;
                }
                String path = entry.getId().getPath();
                if (state.hasProperty(CropBlock.AGE)) path += "_stage" + (state.getValue(CropBlock.AGE) / 2);
                expectTexture(model, "block/" + path);
                if (!model.getRenderTypes(state, RandomSource.create(123), ModelData.EMPTY).contains(RenderType.cutout())) {
                    throw new IllegalStateException("Missing cutout for " + state);
                }
            }
        }
        LogUtils.getLogger().info("VISUALS PASS | {} items, two locales, {} block states, sprites and cutout",
                ModItems.ITEMS.getEntries().size(), ModBlocks.BLOCKS.getEntries().stream()
                        .mapToInt(entry -> entry.get().getStateDefinition().getPossibleStates().size()).sum());
    }

    private static void expectTexture(BakedModel model, String path) {
        var sprite = model.getParticleIcon(ModelData.EMPTY).contents().name();
        if (!sprite.equals(ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, path))) {
            throw new IllegalStateException("Expected " + path + ", got " + sprite);
        }
    }
}
