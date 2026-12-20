package com.hachi00008.constellationwars.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Equippable;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class ConstellationItem {
    public final static NamespacedKey skillItem = new NamespacedKey("constellation_wars", "item.skillitem");

    public static final ItemStack SKILL_ITEM;
    static {
        ItemStack itemStack = new ItemStack(Material.NETHER_STAR);

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text("スキル操作").decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(
                    Component.text("星の力を使うために必要なアイテム", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false),
                    Component.text("主にオフハンドに持って操作する", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false),
                    Component.empty(),
                    Component.text("[操作]", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text(" + [右クリック] - アクティブスキルの使用", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text(" + [アイテムスワップ(デフォルトF)] - 啓星スキルの使用", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)

            ));
            meta.getPersistentDataContainer().set(skillItem, PersistentDataType.BOOLEAN, true);
        }
        itemStack.setItemMeta(meta);

        SKILL_ITEM = itemStack.clone();
    }

    public static final NamespacedKey flyingItem = new NamespacedKey("constellation_wars", "item.flyingitem");

    public static final ItemStack FLYING_ITEM;
    static {
        ItemStack itemStack = new ItemStack(Material.ELYTRA);
        ItemMeta meta = itemStack.getItemMeta();
        Equippable equippable = Equippable.equippable(EquipmentSlot.CHEST)
                .assetId(Key.key("notexture", "chest"))
                .damageOnHurt(false)
                .build();

        if (meta != null) {
            meta.displayName(Component.text(""));
            meta.setItemModel(NamespacedKey.minecraft("air"));
            meta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(new NamespacedKey("constellation_wars", "attribute.nonarmor"), 0, AttributeModifier.Operation.ADD_SCALAR));
            meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
            meta.setUnbreakable(true);
            meta.getPersistentDataContainer().set(flyingItem, PersistentDataType.BOOLEAN, true);
        }
        itemStack.setItemMeta(meta);
        itemStack.setData(DataComponentTypes.EQUIPPABLE, equippable);

        FLYING_ITEM = itemStack.clone();
    }
}
