package com.drypted.quicksearch.client.init;

import com.drypted.quicksearch.client.QuickSearchClient;
import com.drypted.quicksearch.client.core.handlers.SearchHandler;
import com.drypted.quicksearch.client.ui.QuickSearchScreen;
import com.drypted.quicksearch.client.util.Compat;
import com.drypted.quicksearch.client.util.GlfwKeys;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
import net.minecraft.client.KeyMapping;

import static com.drypted.quicksearch.client.QuickSearchClient.MOD_ID;

public class ModKeybinds
{
    //? if >=1.21.9 {
    private static final KeyMapping.Category QUICK_SEARCH_KEY_CATEGORY;
    //?} else {
    /*private static final String QUICK_SEARCH_KEY_CATEGORY = "key.categories.quicksearch";
    *///?}

    private static KeyMapping openKey;
    private static KeyMapping closeKey;
    private static KeyMapping openCommandKey;
    private static KeyMapping focusHotbarKey;

    // input
    private static KeyMapping inputSubmitKey;

    static
    {
        //? if >=1.21.9 {
        QUICK_SEARCH_KEY_CATEGORY = KeyMapping.Category.register(Compat.id(
                MOD_ID,
                "keymappings"
        ));
        //?}
    }

    public static void register()
    {
        // register keybind
        openKey = getKeyMapping("open", GlfwKeys.GLFW_KEY_Y);
        closeKey = getKeyMapping("close", GlfwKeys.GLFW_KEY_ESCAPE);
        openCommandKey = getKeyMapping("open_command", GlfwKeys.GLFW_KEY_U);
        focusHotbarKey = getKeyMapping("focus_hotbar", GlfwKeys.GLFW_KEY_GRAVE_ACCENT);
        inputSubmitKey = getKeyMapping("input_submit", GlfwKeys.GLFW_KEY_ENTER);

        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(openKey);
        KeyMappingHelper.registerKeyMapping(closeKey);
        KeyMappingHelper.registerKeyMapping(openCommandKey);
        KeyMappingHelper.registerKeyMapping(focusHotbarKey);
        KeyMappingHelper.registerKeyMapping(inputSubmitKey);
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(openKey);
        KeyBindingHelper.registerKeyBinding(closeKey);
        KeyBindingHelper.registerKeyBinding(openCommandKey);
        KeyBindingHelper.registerKeyBinding(focusHotbarKey);
        KeyBindingHelper.registerKeyBinding(inputSubmitKey);
        *///?}
    }

    private static KeyMapping getKeyMapping(String id, int glfwKey)
    {
        return new KeyMapping(
                "key.quicksearch." + id,
                Compat.keyType(),
                glfwKey,
                QUICK_SEARCH_KEY_CATEGORY
        );
    }

    public static void registerClientCallback()
    {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!QuickSearchClient.getConfig().enabled) return;

            while (openKey.consumeClick())
            {
                SearchHandler.requestCreativeTabRebuild();
                Compat.setScreen(client, new QuickSearchScreen(false));
            }
            while (openCommandKey.consumeClick())
            {
                SearchHandler.requestCreativeTabRebuild();
                Compat.setScreen(client, new QuickSearchScreen(true));
            }
        });
    }

    /* GETTERS & SETTERS */

    //? if >=1.21.9 {
    public static KeyMapping.Category getQuickSearchKeyCategory() { return QUICK_SEARCH_KEY_CATEGORY; }
    //?} else {
    /*public static String getQuickSearchKeyCategory() { return QUICK_SEARCH_KEY_CATEGORY; }
    *///?}

    public static KeyMapping getCloseKey() { return closeKey; }

    public static KeyMapping getOpenKey() { return openKey; }

    public static KeyMapping getOpenCommandKey() { return openCommandKey; }

    public static KeyMapping getFocusHotbarKey() { return focusHotbarKey; }

    public static KeyMapping getInputSubmitKey() { return inputSubmitKey; }
}
