package com.drypted.quicksearch.client.util;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentPatch;
//?}
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Compatibility facade for {@link ItemInput}, whose constructor, stack creation and serialization
 * APIs changed across Minecraft versions (NBT in 1.20.x, data components in 1.20.5+, record in 26.4).
 */
public final class ItemCompat
{
    private ItemCompat() { }

    public static ItemInput build(ItemStack stack)
    {
        if (stack == null || stack.isEmpty() || stack.getItem() == net.minecraft.world.item.Items.AIR) return null;

        ResourceKey<Item> itemKey = BuiltInRegistries.ITEM.getResourceKey(stack.getItem()).orElseThrow();
        //? if >=1.21.2 {
        Holder<Item> holder = BuiltInRegistries.ITEM.getOrThrow(itemKey);
        //?} else {
        /*Holder<Item> holder = BuiltInRegistries.ITEM.getHolderOrThrow(itemKey);
        *///?}
        //? if >=1.21 {
        DataComponentPatch patch = stack.getComponentsPatch();
        return new ItemInput(holder, patch);
        //?} elif >=1.20.5 {
        /*return new ItemInput(holder, stack.getComponents());
        *///?} else {
        /*return new ItemInput(holder, stack.getTag());
        *///?}
    }

    public static ItemStack createItemStack(ItemInput input, int maxStackSize, boolean checkSize)
            throws CommandSyntaxException
    {
        //? if >=26.1 {
        return input.createItemStack(maxStackSize);
        //?} else {
        /*return input.createItemStack(maxStackSize, checkSize);
        *///?}
    }

    public static String serialize(ItemInput input, HolderLookup.Provider provider)
    {
        if (input == null) return "";
        //? if >=26.1 {
        String base = BuiltInRegistries.ITEM.getKey(input.item().value()).toString();
        if (input.components().isEmpty()) return base;
        String components = input.components().toString();
        if (components.startsWith("{") && components.endsWith("}"))
        {
            components = components.substring(1, components.length() - 1);
        }
        return base + "[" + components + "]";
        //?} elif >=1.20.5 {
        /*return input.serialize(provider);
        *///?} else {
        /*return input.serialize();
        *///?}
    }
}
