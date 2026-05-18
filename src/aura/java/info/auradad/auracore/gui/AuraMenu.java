package info.auradad.auracore.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class AuraMenu {
    private final Inventory inventory;
    private final Map<Integer, Consumer<InventoryClickEvent>> clicks = new HashMap<>();

    public AuraMenu(Component title, int rows) {
        this.inventory = Bukkit.createInventory(new MenuHolder(this), Math.max(1, Math.min(6, rows)) * 9, title);
    }

    public void set(int slot, ItemStack item, Consumer<InventoryClickEvent> click) {
        inventory.setItem(slot, item);
        if (click != null) clicks.put(slot, click);
    }

    public void fillBorder() {
        ItemStack dark = item(Material.BLACK_STAINED_GLASS_PANE, Component.empty(), List.of());
        ItemStack accent = item(Material.BLUE_STAINED_GLASS_PANE, Component.empty(), List.of());
        int size = inventory.getSize();
        for (int i = 0; i < size; i++) {
            boolean border = i < 9 || i >= size - 9 || i % 9 == 0 || i % 9 == 8;
            if (!border || inventory.getItem(i) != null) continue;
            inventory.setItem(i, i % 2 == 0 ? dark : accent);
        }
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    void click(InventoryClickEvent event) {
        Consumer<InventoryClickEvent> action = clicks.get(event.getRawSlot());
        if (action != null) action.accept(event);
    }

    public static ItemStack item(Material material, Component name, List<Component> lore) {
        return item(material, name, lore, false);
    }

    public static ItemStack item(Material material, Component name, List<Component> lore, boolean glow) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(name);
        meta.lore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        if (glow) meta.setEnchantmentGlintOverride(true);
        stack.setItemMeta(meta);
        return stack;
    }
}
