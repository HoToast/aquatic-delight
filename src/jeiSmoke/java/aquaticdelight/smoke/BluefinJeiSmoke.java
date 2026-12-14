package aquaticdelight.smoke;

import aquaticdelight.AquaticDelight;
import aquaticdelight.basket.BasketMenu;
import com.mojang.logging.LogUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.integration.jei.FDRecipeTypes;

import java.util.List;

import static aquaticdelight.registry.ModItems.*;

@JeiPlugin
@Mod.EventBusSubscriber(modid = AquaticDelight.MOD_ID, value = Dist.CLIENT)
public final class BluefinJeiSmoke implements IModPlugin {
    private static IJeiRuntime runtime;
    private static int stage;
    private static int frames;

    @Override public ResourceLocation getPluginUid() { return id("bluefin_smoke"); }
    @Override public void onRuntimeAvailable(IJeiRuntime jei) { runtime = jei; }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AquaticDelight.MOD_ID, path);
    }

    @SubscribeEvent
    public static void afterLoad(TickEvent.ClientTickEvent event) throws java.io.IOException {
        var game = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || runtime == null || game.level == null || game.player == null
                || game.getOverlay() != null || game.player.tickCount < 25) return;
        if (stage == 0) {
            CreativeModeTabs.tryRebuildTabContents(game.level.enabledFeatures(), false, game.level.registryAccess());
            var tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(id("ingredients"));
            var ordered = tab.getDisplayItems().stream().map(ItemStack::getItem).toList();
            var entries = List.of(BLUEFIN_TUNA_SLICE, COOKED_BLUEFIN_TUNA_SLICE, BLUEFIN_TUNA_NIGIRI, ABURI_BLUEFIN_TUNA_NIGIRI);
            var prior = List.of(SKIPJACK_TUNA_SLICE, COOKED_SKIPJACK_TUNA_SLICE, SKIPJACK_TUNA_NIGIRI, ABURI_SKIPJACK_TUNA_NIGIRI);
            for (int i = 0; i < entries.size(); i++) {
                var entry = entries.get(i);
                var stack = new ItemStack(entry.get());
                check(ordered.indexOf(entry.get()) == ordered.indexOf(prior.get(i).get()) + 1, "order");
                var model = game.getItemRenderer().getItemModelShaper().getItemModel(stack);
                check(model.getParticleIcon(ModelData.EMPTY).contents().name().equals(id("item/" + entry.getId().getPath())), "sprite");
                for (String lang : List.of("zh_cn", "en_us")) {
                    try (var reader = game.getResourceManager().openAsReader(id("lang/" + lang + ".json"))) {
                        String name = GsonHelper.getAsString(GsonHelper.parse(reader), stack.getDescriptionId());
                        check(name.contains(lang.equals("en_us") ? "Bluefin Tuna" : "蓝鳍金枪鱼"), name);
                        if (lang.equals(game.options.languageCode)) check(name.equals(stack.getHoverName().getString()), name);
                        LogUtils.getLogger().info("BLUEFIN MODEL {} {}", entry.getId(), name);
                    }
                }
            }
            var raw = BuiltInRegistries.ITEM.get(ResourceLocation.parse("aquatic_expansion:raw_tuna_steak"));
            var steak = BuiltInRegistries.ITEM.get(ResourceLocation.parse("aquatic_expansion:cooked_tuna_steak"));
            var slice = BLUEFIN_TUNA_SLICE.get();
            var cooked = COOKED_BLUEFIN_TUNA_SLICE.get();
            layout(FDRecipeTypes.CUTTING, "cutting/raw_tuna_steak", raw, slice, 2);
            layout(FDRecipeTypes.CUTTING, "cutting/cooked_tuna_steak", steak, cooked, 2);
            layout(FDRecipeTypes.CUTTING, "cutting/mallet/raw_tuna_steak", raw, FISH_PASTE.get(), 2);
            layout(FDRecipeTypes.CUTTING, "cutting/mallet/raw_fish_slices", slice, FISH_PASTE.get(), 1);
            layout(RecipeTypes.SMELTING, "cooked_bluefin_tuna_slice_from_smelting", slice, cooked, 1);
            layout(RecipeTypes.SMOKING, "cooked_bluefin_tuna_slice_from_smoking", slice, cooked, 1);
            layout(RecipeTypes.CAMPFIRE_COOKING, "cooked_bluefin_tuna_slice_from_campfire_cooking", slice, cooked, 1);
            layout(RecipeTypes.CRAFTING, "bluefin_tuna_nigiri", slice, BLUEFIN_TUNA_NIGIRI.get(), 2);
            layout(RecipeTypes.CRAFTING, "aburi_bluefin_tuna_nigiri", cooked, ABURI_BLUEFIN_TUNA_NIGIRI.get(), 2);
            for (var input : List.of(slice, raw)) {
                layout(FDRecipeTypes.COOKING, "cooking/bouillabaisse", input, BOUILLABAISSE.get(), 1);
                layout(FDRecipeTypes.COOKING, "cooking/seafood_fried_rice", input, SEAFOOD_FRIED_RICE.get(), 1);
            }
            layout(FDRecipeTypes.COOKING, "cooking/seafood_paella", slice, SEAFOOD_PAELLA.get(), 1);
            var server = game.getSingleplayerServer();
            var uuid = game.player.getUUID();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var stack = new ItemStack(FISH_BASKET.get());
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                for (int i = 0; i < entries.size(); i++) player.getInventory().setItem(11 + i, new ItemStack(entries.get(i).get()));
                stack.use(player.level(), player, InteractionHand.MAIN_HAND);
                player.containerMenu.broadcastChanges();
            });
            stage = 1;
        } else if (game.screen instanceof AbstractContainerScreen<?> screen && screen.getMenu() instanceof BasketMenu menu) {
            if (stage == 1) {
                int x = screen.getGuiLeft() - 10, y = screen.getGuiTop() + 48;
                screen.mouseClicked(x, y, 0);
                screen.mouseReleased(x, y, 0);
                stage = 2;
            } else if (menu.page() == 1 && ++frames == 25) {
                check(menu.size() == 43 && menu.pages().size() == 6 && menu.pages().get(1).cells().size() == 14, "basket");
                check(menu.cell(21).item() == BLUEFIN_TUNA_SLICE.get() && BuiltInRegistries.ITEM.getKey(menu.cell(20).item())
                        .toString().equals("aquatic_expansion:raw_tuna_steak"), "icons");
                for (int i = 0; i < menu.size(); i++) {
                    var slot = menu.getSlot(i);
                    check(slot.isActive() == (i >= 8 && i < 22), "index");
                    if (!slot.isActive()) continue;
                    check(slot.x >= 0 && slot.x + 16 <= screen.getXSize() && slot.y >= 0
                            && slot.y + 16 <= menu.getSlot(menu.size()).y, "bounds");
                    for (int j = 8; j < i; j++) {
                        var other = menu.getSlot(j);
                        check(Math.abs(slot.x-other.x) >= 16 || Math.abs(slot.y-other.y) >= 16, "overlap");
                    }
                }
                Screenshot.grab(game.gameDirectory, "bluefin-pelagic.png", game.getMainRenderTarget(), msg -> {});
                LogUtils.getLogger().info("BLUEFIN JEI PASS | layouts, focus, sprites, locales, creative and pelagic slots");
                runtime = null;
            }
        }
    }

    private static <T extends Recipe<?>> void layout(RecipeType<T> type, String path, Item input, Item output, int count) {
        var manager = runtime.getRecipeManager();
        var factory = runtime.getJeiHelpers().getFocusFactory();
        var focus = factory.createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, new ItemStack(input));
        var recipe = manager.createRecipeLookup(type).limitFocus(List.of(focus)).get()
                .filter(r -> r.getId().equals(id(path))).findFirst().orElseThrow(() -> new IllegalStateException(path));
        var slots = manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe, factory.getEmptyFocusGroup())
                .orElseThrow().getRecipeSlotsView();
        check(slots.getSlotViews(RecipeIngredientRole.INPUT).stream().flatMap(s -> s.getItemStacks())
                .anyMatch(s -> s.is(input)), "input " + path);
        check(slots.getSlotViews(RecipeIngredientRole.OUTPUT).stream().flatMap(s -> s.getItemStacks())
                .anyMatch(s -> s.is(output) && s.getCount() == count), "output " + path);
        if (path.startsWith("cutting/")) {
            var tool = path.startsWith("cutting/mallet/") ? MEAT_MALLET : SEA_PLATINUM_KNIFE;
            check(slots.getSlotViews().stream().flatMap(s -> s.getItemStacks()).anyMatch(s -> s.is(tool.get())), "tool");
        }
        LogUtils.getLogger().info("BLUEFIN JEI layout {} {} -> {} x{}", path, input, output, count);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException("Bluefin " + message);
    }
}
