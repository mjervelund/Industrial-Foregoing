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

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.hrznstudio.titanium.network.locator.LocatorInstance;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * The menu of an item in the inventory. The off hand has no slot in it, so the client is told what is there separately: the id a backpack gets when it is
 * opened for the first time, a button that was pressed, and what is really there after the off hand key was refused.
 */
public class InfinityItemContainer extends BasicAddonContainer {

    private final Inventory inventory;
    private ItemStack sentOffHand;

    public InfinityItemContainer(Object provider, LocatorInstance locatorInstance, ContainerLevelAccess worldPosCallable, Inventory inventory, int containerId) {
        super(provider, locatorInstance, worldPosCallable, inventory, containerId);
        this.inventory = inventory;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        ItemStack offHand = inventory.getItem(Inventory.SLOT_OFFHAND);
        if (inventory.player instanceof ServerPlayer player && (sentOffHand == null || !ItemStack.matches(sentOffHand, offHand))) {
            sentOffHand = offHand.copy();
            player.connection.send(new ClientboundSetPlayerInventoryPacket(Inventory.SLOT_OFFHAND, sentOffHand.copy()));
        }
    }

    @Override
    public void clicked(int slotId, int dragType, ContainerInput clickTypeIn, Player player) {
        if (clickTypeIn == ContainerInput.SWAP && dragType == Inventory.SLOT_OFFHAND) sentOffHand = null;
        if (mayClick(dragType, clickTypeIn, player)) super.clicked(slotId, dragType, clickTypeIn, player);
    }

    protected boolean mayClick(int dragType, ContainerInput clickTypeIn, Player player) {
        return true;
    }
}
