package com.buuz135.industrial.api;

import com.hrznstudio.titanium.api.filter.IFilter;
import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.hrznstudio.titanium.util.ItemStackSerialization;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface IMachineSettings {

    public static CompoundTag writeInventory(RegistryAccess registryAccess, InventoryComponent component) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < component.getSlots(); i++) {
            var stack = component.getStackInSlot(i);
            if (!stack.isEmpty()) {
                tag.put(i + "", ItemStackSerialization.save(registryAccess, stack));
            }
        }
        return tag;
    }

    public static List<ItemStack> readInventory(RegistryAccess registryAccess, CompoundTag tag) {
        List<ItemStack> stacks = new ArrayList<>();
        for (String allKey : tag.keySet()) {
            stacks.add(ItemStackSerialization.load(registryAccess, tag.getCompoundOrEmpty(allKey)));
        }
        return stacks;
    }

    /**
     * If this is a saved filter without more slots than the given one. Several machines name their filter "filter", with
     * another number of slots.
     */
    static boolean fits(CompoundTag saved, IFilter<?> filter) {
        return saved.contains("Type") && fits(saved.getCompoundOrEmpty("Filter"), filter.getFilterSlots().length);
    }

    /**
     * If every slot number in the tag is one of that many slots.
     */
    static boolean fits(CompoundTag slots, int size) {
        for (String slot : slots.keySet()) {
            if (Integer.parseInt(slot) >= size) return false;
        }
        return true;
    }

    void loadSettings(Player player, CompoundTag tag);

    void saveSettings(Player player, CompoundTag tag);
}
