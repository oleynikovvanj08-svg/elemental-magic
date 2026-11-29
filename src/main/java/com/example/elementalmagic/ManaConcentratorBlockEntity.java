package com.example.elementalmagic;

import com.example.elementalmagic.entity.ElementalMob;
import com.example.elementalmagic.entity.ModEntities;
import com.example.elementalmagic.magic.Element;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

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
    private static final int MAX_PROGRESS = 2400; // 2 минуты (20 тиков * 120 секунд)

    public ManaConcentratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.MANA_CONCENTRATOR_BE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ManaConcentratorBlockEntity be) {
        if (level.isClientSide) return;

        ItemStack input = be.inventory.getStackInSlot(0);
        ItemStack output = be.inventory.getStackInSlot(1);

        if (!input.isEmpty() && output.isEmpty()) {
            Element element = getElementFromItem(input);
            if (element == null) {
                be.progress = 0;
                return;
            }

            be.progress++;
            if (be.progress >= MAX_PROGRESS) {
                be.inventory.extractItem(0, 1, false);
                ItemStack result = new ItemStack(ModRegistry.CONCENTRATED_MANAS.get(element).get());
                be.inventory.setStackInSlot(1, result);
                be.progress = 0;
                be.setChanged();
                level.sendBlockUpdated(pos, state, state, 3);
            }
        } else {
            if (be.progress > 0) {
                be.progress = 0;
                be.setChanged();
            }
        }
    }

    /** Попытаться положить предмет в слот 0. Возвращает true, если удалось. */
    public boolean tryInsert(ItemStack stack) {
        if (inventory.getStackInSlot(0).isEmpty()) {
            inventory.setStackInSlot(0, stack.copyWithCount(1));
            return true;
        }
        return false;
    }

    /** Забрать результат из слота 1. Возвращает ItemStack (или EMPTY). */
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

    private static Element getElementFromItem(ItemStack stack) {
        if (stack.is(ModRegistry.MANA_ITEM.get())) {
            return Element.LIGHT;
        }
        for (Element e : Element.values()) {
            for (ElementalMob.Kind k : ElementalMob.Kind.values()) {
                var material = ModEntities.material(e, k);
                if (material != null && stack.is(material)) {
                    return e;
                }
            }
        }
        return null;
    }

    public ItemStackHandler getInventory() {
        return inventory;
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
}
