/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.container;

import com.buuz135.industrial.item.infinity.item.ItemInfinityBackpack;
import com.buuz135.industrial.utils.IFAttachments;
import com.buuz135.industrial.worlddata.BackpackDataManager;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.hrznstudio.titanium.container.impl.DisableableSlot;
import com.hrznstudio.titanium.network.locator.PlayerInventoryFinder;
import com.hrznstudio.titanium.network.locator.instance.InventoryStackLocatorInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BackpackContainer extends BasicAddonContainer {

    private final String id;
    private final PlayerInventoryFinder.Target target;

    public BackpackContainer(Object provider, PlayerInventoryFinder.Target target, ContainerLevelAccess worldPosCallable, Inventory playerInventory, int containerId, String id) {
        super(provider, new InventoryStackLocatorInstance(target.getName(), target.getSlot()), worldPosCallable, playerInventory, containerId);
        this.id = id;
        this.target = target;
        if (PlayerInventoryFinder.MAIN.equals(target.getName())) {
            for (Slot slot : this.slots) {
                if (slot.getSlotIndex() == target.getSlot() && slot instanceof DisableableSlot disableableSlot) {
                    disableableSlot.setIsDisabled(() -> true);
                }
            }
        }
    }

    /**
     * The backpack this menu was opened for, empty once it is no longer where it was.
     */
    public ItemStack getBackpack(Player player) {
        ItemStack stack = target.getFinder().getStackGetter().apply(player, target.getSlot());
        return stack.getItem() instanceof ItemInfinityBackpack && id.equals(stack.get(IFAttachments.INFINITY_BACKPACK_ID)) ? stack : ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !getBackpack(player).isEmpty() && super.stillValid(player);
    }

    @Override
    public void clicked(int slotId, int dragType, ContainerInput clickTypeIn, Player player) {
        // A number key or the off hand key takes the item out of that slot without asking the slot: the open backpack stays where it is
        if (clickTypeIn == ContainerInput.SWAP && dragType >= 0 && dragType < player.getInventory().getContainerSize()) {
            ItemStack backpack = getBackpack(player);
            if (!backpack.isEmpty() && player.getInventory().getItem(dragType) == backpack) return;
        }
        super.clicked(slotId, dragType, clickTypeIn, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (player instanceof ServerPlayer serverPlayer && slot.hasItem()) {
            BackpackDataManager.BackpackItemHandler handler = BackpackDataManager.getData(player.level()).getBackpack(id);
            ItemStack stack = slot.getItem();
            if (handler != null) {
                for (int pos = 0; pos < handler.getSlots(); pos++) {
                    if (!handler.getStackInSlot(pos).isEmpty() && handler.isItemValid(pos, stack)) {
                        slot.set(handler.insertItem(pos, stack, false));
                        ItemInfinityBackpack.sync(player.level(), id, serverPlayer);
                        broadcastChanges();
                        break;
                    }
                }
            }
        }
        return super.quickMoveStack(player, index);
    }
}
