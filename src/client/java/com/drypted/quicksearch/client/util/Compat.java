package com.drypted.quicksearch.client.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
//?}

/**
 * Small compatibility facade for Minecraft APIs that changed between versions.
 */
public final class Compat
{
    private Compat() { }

    /* Identifier / ResourceLocation */

    public static Identifier id(String namespace, String path)
    {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(namespace, path);
        //?} else {
        /*return new ResourceLocation(namespace, path);
        *///?}
    }

    /* Screen handling */

    public static void setScreen(Minecraft mc, Screen screen)
    {
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} else {
        /*mc.setScreen(screen);
        *///?}
    }

    /* Widget geometry helpers (setHeight / setPosition were added in 1.20.2) */

    public static void setWidgetHeight(net.minecraft.client.gui.components.AbstractWidget widget, int height)
    {
        //? if >=1.20.2 {
        widget.setHeight(height);
        //?} else {
        /*setField(widget, "height", height);
        *///?}
    }

    public static void setWidgetPosition(net.minecraft.client.gui.components.AbstractWidget widget, int x, int y)
    {
        widget.setX(x);
        widget.setY(y);
    }

    //? if <1.20.2 {
    /*private static void setField(Object target, String name, int value)
    {
        try
        {
            for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass())
            {
                try
                {
                    java.lang.reflect.Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    field.setInt(target, value);
                    return;
                }
                catch (NoSuchFieldException ignored) { }
            }
        }
        catch (Exception ignored) { }
    }
    *///?}

    /* Chat character check (moved from SharedConstants to StringUtil in 1.20.2) */

    public static boolean isAllowedChatCharacter(int codepoint)
    {
        //? if >=1.20.5 {
        return net.minecraft.util.StringUtil.isAllowedChatCharacter((char) codepoint);
        //?} else {
        /*return net.minecraft.SharedConstants.isAllowedChatCharacter((char) codepoint);
        *///?}
    }

    /* Shift key state (moved from Screen to Minecraft in 1.20.2) */

    public static boolean hasShiftDown()
    {
        //? if >=1.21.9 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    /* Clamp helpers (Math.clamp is Java 21+, Mth.clamp was removed in 26.4) */

    public static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    public static float clamp(float value, float min, float max)
    {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /* Player feedback message (displayClientMessage was replaced in 26.4) */

    public static void sendMessage(net.minecraft.world.entity.player.Player player,
                                   net.minecraft.network.chat.Component component, boolean actionBar)
    {
        //? if >=26.1 {
        if (actionBar) player.sendOverlayMessage(component);
        else player.sendSystemMessage(component);
        //?} else {
        /*player.displayClientMessage(component, actionBar);
        *///?}
    }

    /* Widget visibility (the field became protected in 26.4) */

    public static boolean isVisible(net.minecraft.client.gui.components.AbstractWidget widget)
    {
        //? if >=26.4 {
        return widget.isVisible();
        //?} else {
        /*return widget.visible;
        *///?}
    }

    public static void setWidgetVisible(net.minecraft.client.gui.components.AbstractWidget widget, boolean visible)
    {
        //? if >=26.4 {
        widget.setVisible(visible);
        //?} else {
        /*widget.visible = visible;
        *///?}
        widget.active = visible;
    }

    /* Key mapping input type (KEYSYM was renamed to KEYBOARD in 26.4) */

    public static com.mojang.blaze3d.platform.InputConstants.Type keyType()
    {
        //? if >=26.3 {
        return com.mojang.blaze3d.platform.InputConstants.Type.KEYBOARD;
        //?} else {
        /*return com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM;
        *///?}
    }

    /* Item stack codec that supports empty stacks on all versions */

    public static Codec<ItemStack> optionalStackCodec()
    {
        //? if >=1.20.5 {
        return ItemStack.OPTIONAL_CODEC;
        //?} else {
        /*return Codec.either(Codec.unit(ItemStack.EMPTY), ItemStack.CODEC).xmap(
                either -> either.map(empty -> empty, stack -> stack),
                stack -> stack.isEmpty() ? Either.left(ItemStack.EMPTY) : Either.right(stack)
        );
        *///?}
    }

    /* Key matching across event APIs */

    public static boolean keyMatches(KeyMapping mapping, int keyCode, int scanCode, int modifiers)
    {
        //? if >=26.4 {
        return mapping.matches(new KeyEvent(keyCode, scanCode, modifiers, false));
        //?} elif >=1.21.9 {
        /*return mapping.matches(new KeyEvent(keyCode, scanCode, modifiers));
        *///?} else {
        /*return mapping.matches(keyCode, scanCode);
        *///?}
    }
}
