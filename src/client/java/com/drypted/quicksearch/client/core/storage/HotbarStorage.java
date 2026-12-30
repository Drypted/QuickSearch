package com.drypted.quicksearch.client.core.storage;

import com.drypted.quicksearch.client.util.Compat;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class HotbarStorage extends PresetStorage<NonNullList<ItemStack>>
{
    public static final HotbarStorage INSTANCE = new HotbarStorage();

    private static final Codec<ItemStack> STACK_CODEC = Compat.optionalStackCodec();
    private static final Codec<NonNullList<ItemStack>> CODEC = STACK_CODEC.listOf().xmap(
            list -> {
                NonNullList<ItemStack> result = NonNullList.withSize(9, ItemStack.EMPTY);
                for (int i = 0; i < Math.min(list.size(), result.size()); i++)
                {
                    result.set(i, list.get(i));
                }
                return result;
            }, List::copyOf
    );

    private HotbarStorage() { }

    @Override
    protected String getFileName() { return "hotbars.json"; }

    @Override
    protected Codec<NonNullList<ItemStack>> getCodec() { return CODEC; }

    public void saveFrom(String name, Inventory inventory, RegistryAccess registryAccess) throws IOException
    {
        NonNullList<ItemStack> hotbar = NonNullList.withSize(9, ItemStack.EMPTY);
        for (int i = 0; i < hotbar.size(); i++)
        {
            hotbar.set(i, inventory.getItem(i));
        }
        save(name, hotbar);
    }

    public Optional<List<ItemStack>> loadStacks(String name, HolderLookup.Provider provider) throws IOException
    {
        return load(name).map(hotbar -> (List<ItemStack>) hotbar);
    }
}
