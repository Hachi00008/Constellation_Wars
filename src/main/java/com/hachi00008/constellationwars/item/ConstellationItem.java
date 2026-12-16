package com.hachi00008.constellationwars.item;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class ConstellationItem {
    public final static NamespacedKey skillItem = new NamespacedKey("constellation_was", "item.skillitem");

    public static final ItemStack SKILL_ITEM;
    static {
        ItemStack itemStack = new ItemStack(Material.NETHER_STAR);

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("スキル操作").decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("§f星の力を使うために必要なアイテム"),
                    Component.text("§f主にオフハンドに持って操作する"),
                    Component.empty(),
                    Component.text("§7[操作]"),
                    Component.text("§7 + [右クリック] - アクティブスキルの使用"),
                    Component.text("§7 + [アイテムスワップ(デフォルトF)] - 啓星スキルの使用")

            ));
            meta.getPersistentDataContainer().set(skillItem, PersistentDataType.BOOLEAN, true);
        }
        itemStack.setItemMeta(meta);

        SKILL_ITEM = itemStack.clone();
    }
}
