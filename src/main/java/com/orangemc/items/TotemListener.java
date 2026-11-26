package com.orangemc.items;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class TotemListener implements Listener {
    private final JavaPlugin plugin;
    private final ItemManager itemManager;

    public TotemListener(JavaPlugin plugin, ItemManager itemManager) {
        this.plugin = plugin;
        this.itemManager = itemManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityResurrect(EntityResurrectEvent event) {
        // This custom item is designed to work from the offhand only.
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        EquipmentSlot hand = event.getHand();
        if (hand != EquipmentSlot.OFF_HAND) {
            return;
        }

        ItemStack usedItem = player.getInventory().getItemInOffHand();
        if (!itemManager.isCustomItem(usedItem, ItemManager.TRIPLE_TOTEM_ID)) {
            return;
        }

        int before = itemManager.getRemainingUses(usedItem);
        if (before <= 0) {
            return;
        }

        // Vanilla consumes the totem during resurrection. Restore the updated custom
        // item on the next tick so that one activation consumes exactly one custom use.
        ItemStack updatedItem = usedItem.clone();
        itemManager.consumeTotemUse(updatedItem);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            player.getInventory().setItemInOffHand(updatedItem);
        });

        if (before == 1) {
            player.sendMessage(ChatColor.RED + "Your Triple Totem has used its final life and vanished!");
        } else {
            player.sendMessage(ChatColor.GOLD + "Triple Totem activated! "
                    + ChatColor.YELLOW + (before - 1) + " use(s) remaining.");
        }
    }
}
