package aquaticdelight.basket;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Array order is display order. A reload replaces the whole immutable server layout. */
public final class BasketCatalog {
    private static final ResourceLocation FILE = ResourceLocation.parse("aquatic_delight:fish_basket/categories.json");
    static final int PAGE_SIZE = 18;
    static volatile List<Page> current = List.of();

    public record Cell(Item item, int limit) {
        boolean accepts(ItemStack stack) {
            return limit > 0 && !stack.isEmpty() && stack.is(item)
                    && (!(item instanceof BlockItem) || item == aquaticexpansion.registry.ModItems.RAW_OYSTER.get())
                    && stack.isEdible() && !stack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent()
                    && item.canFitInsideContainerItems();
        }
    }

    public record Page(String name, Item icon, List<Cell> cells) {}

    static void reload(ResourceManager resources) {
        try (var reader = resources.openAsReader(FILE)) {
            current = parse(GsonHelper.parse(reader));
        } catch (IOException | com.google.gson.JsonParseException | IllegalArgumentException ex) {
            LogUtils.getLogger().warn("Cannot read {}, keeping previous basket layout", FILE, ex);
        }
    }

    static List<Page> parse(JsonObject root) {
        var pages = new ArrayList<Page>();
        Set<String> categories = new HashSet<>();
        Set<Item> seen = new HashSet<>();
        for (var element : GsonHelper.getAsJsonArray(root, "categories")) {
            var category = GsonHelper.convertToJsonObject(element, "category");
            String id = GsonHelper.getAsString(category, "id");
            String name = GsonHelper.getAsString(category, "name");
            if (!categories.add(id) || name.length() > 128) throw new IllegalArgumentException("Category " + id);
            var icon = lookup(GsonHelper.getAsString(category, "icon"));
            int defaultLimit = GsonHelper.getAsInt(category, "capacity", 64);
            var cells = new ArrayList<Cell>();
            for (var entry : GsonHelper.getAsJsonArray(category, "items")) {
                var info = entry.isJsonObject() ? entry.getAsJsonObject() : null;
                String itemId = info == null ? GsonHelper.convertToString(entry, "item") : GsonHelper.getAsString(info, "item");
                if (info != null && GsonHelper.getAsBoolean(info, "optional", false)
                        && !BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemId))) continue;
                var item = lookup(itemId);
                if (item == aquaticexpansion.registry.ModItems.RAW_KING_CRAB_LEG.get()
                        && !aquaticdelight.recipe.SnowCrabCompat.available()) continue;
                int limit = info == null ? defaultLimit : GsonHelper.getAsInt(info, "capacity", defaultLimit);
                var cell = new Cell(item, Math.min(Math.min(limit, 64), item.getDefaultInstance().getMaxStackSize()));
                if (item == Items.AIR || !cell.accepts(item.getDefaultInstance()) || !seen.add(item)) {
                    LogUtils.getLogger().warn("Skipping invalid or repeated basket entry {}", entry);
                    continue;
                }
                cells.add(cell);
            }
            split(pages, name, icon == Items.AIR ? Items.BARRIER : icon, cells);
        }
        if (pages.size() > 32) throw new IllegalArgumentException("Too many basket pages");
        return List.copyOf(pages);
    }

    static Item lookup(String id) {
        var key = ResourceLocation.tryParse(id);
        if (key == null || !BuiltInRegistries.ITEM.containsKey(key)) {
            LogUtils.getLogger().warn("Unknown basket item {}", id);
            return Items.AIR;
        }
        return BuiltInRegistries.ITEM.get(key);
    }

    static void split(List<Page> pages, String name, Item icon, List<Cell> cells) {
        for (int i = 0; i < cells.size(); i += PAGE_SIZE) {
            pages.add(new Page(name, icon, List.copyOf(cells.subList(i, Math.min(i + PAGE_SIZE, cells.size())))));
        }
    }

    static void write(FriendlyByteBuf buf, List<Page> pages) {
        buf.writeCollection(pages, (out, page) -> {
            out.writeUtf(page.name(), 128);
            out.writeVarInt(Item.getId(page.icon()));
            out.writeCollection(page.cells(), (data, cell) -> {
                data.writeVarInt(Item.getId(cell.item()));
                data.writeByte(cell.limit());
            });
        });
    }

    static List<Page> read(FriendlyByteBuf buf) {
        return buf.readList(in -> new Page(in.readUtf(128), Item.byId(in.readVarInt()),
                in.readList(data -> new Cell(Item.byId(data.readVarInt()), data.readUnsignedByte()))));
    }

    private BasketCatalog() {}
}
