package com.example.elementalmagic;

import com.example.elementalmagic.entity.ElementalMob;
import com.example.elementalmagic.entity.ModEntities;
import com.example.elementalmagic.magic.Element;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class ManaConcentratorBlockEntity extends BlockEntity {
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) return true;
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int progress = 0;
    private static final int MAX_PROGRESS = 2400; // 2 минуты

    public ManaConcentratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.MANA_CONCENTRATOR_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ManaConcentratorBlockEntity be) {
        if (level.isClientSide) return;

        ItemStack input = be.inventory.getStackInSlot(0);
        ItemStack output = be.inventory.getStackInSlot(1);

        if (!input.isEmpty() && output.isEmpty()) {
            // Проверяем, что предмет вообще можно переработать (мана или материал стихии)
            if (!isValidInput(input)) {
                be.progress = 0;
                return;
            }

            be.progress++;
            if (be.progress % 20 == 0) {
                level.sendBlockUpdated(pos, state, state, 3);
            }

            if (be.progress >= MAX_PROGRESS) {
                be.inventory.extractItem(0, 1, false);
                // ВСЕГДА выдаём нейтральную концентрированную ману
                ItemStack result = new ItemStack(ModRegistry.CONCENTRATED_MANA.get());
                be.inventory.setStackInSlot(1, result);
                be.progress = 0;
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, 3);
            }
        } else {
            if (be.progress > 0) {
                be.progress = 0;
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, 3);
            }
        }
    }

    /** Проверяет, является ли предмет допустимым для переработки (мана или любой материал стихии). */
    private static boolean isValidInput(ItemStack stack) {
        if (stack.is(ModRegistry.MANA_ITEM.get())) return true;
        for (Element e : Element.values()) {
            for (ElementalMob.Kind k : ElementalMob.Kind.values()) {
                var material = ModEntities.material(e, k);
                if (material != null && stack.is(material)) return true;
            }
        }
        return false;
    }

    public boolean tryInsert(ItemStack stack) {
        if (inventory.getStackInSlot(0).isEmpty() && isValidInput(stack)) {
            inventory.setStackInSlot(0, stack.copyWithCount(1));
            return true;
        }
        return false;
    }

    public ItemStack extractResult() {
        ItemStack result = inventory.getStackInSlot(1);
        if (!result.isEmpty()) {
            inventory.setStackInSlot(1, ItemStack.EMPTY);
            return result;
        }
        return ItemStack.EMPTY;
    }

    public boolean hasResult() {
        return !inventory.getStackInSlot(1).isEmpty();
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getProgress() {
        return progress;
    }

    public static int getMaxProgress() {
        return MAX_PROGRESS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("progress", progress);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            progress = tag.getInt("progress");
        }
    }
}
