package com.drypted.quicksearch.client.ui;

import com.drypted.quicksearch.client.QuickSearchClient;
import com.drypted.quicksearch.client.core.input.CommandInputParser;
import com.drypted.quicksearch.client.init.ModKeybinds;
import com.drypted.quicksearch.client.ui.components.HotbarCollectionWidget;
import com.drypted.quicksearch.client.ui.components.HotbarSlotWidget;
import com.drypted.quicksearch.client.ui.components.InputWidget;
import com.drypted.quicksearch.client.ui.components.ScrollBoxWidget;
import com.drypted.quicksearch.client.ui.handlers.SubmitHandler;
import com.drypted.quicksearch.client.ui.handlers.mode.CommandsModeHandler;
import com.drypted.quicksearch.client.ui.handlers.mode.ItemModeHandler;
import com.drypted.quicksearch.client.ui.handlers.mode.ModeSelector;
import com.drypted.quicksearch.client.ui.state.ResultPresenter;
import com.drypted.quicksearch.client.ui.state.VisibilityController;
import com.drypted.quicksearch.client.util.Compat;
import com.drypted.quicksearch.client.util.GlfwKeys;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class QuickSearchScreen extends Screen
{
    private static final int SEARCH_BAR_HEIGHT = 22;
    private static final int DISTANCE_FROM_CENTER = 20;
    private static final int HOTBAR_SLOTS = 9;

    // widgets
    private InputWidget inputWidget;
    private ScrollBoxWidget searchResultsWidget;
    private @Nullable HotbarCollectionWidget hotbarCollectionWidget;

    private VisibilityController visibilityController;
    private ResultPresenter resultPresenter;
    private ModeSelector modeSelector;
    private SubmitHandler submitHandler;

    /// When the focus-hotbar key (a printable char, e.g. backtick) is consumed in keyPressed,
    /// GLFW still sends the matching charTyped right after. This flag swallows that one char
    /// event so the key isn't typed into the input widget.
    private boolean suppressNextCharInput = false;

    private final boolean showCommandOnStartup;

    /// Keep track of the last query
    private static String lastQuery = "";

    public QuickSearchScreen(boolean showCommandOnStartup)
    {
        super(Component.literal("Spotlight Menu"));
        this.showCommandOnStartup = showCommandOnStartup;
    }

    @Override
    public void onClose()
    {
        if (QuickSearchClient.getConfig().search.rememberLastQuery) { lastQuery = this.inputWidget.getText(); }
        else { lastQuery = ""; }
        super.onClose();
    }

    //? if >=26.4 {
    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor guiGraphics)
    {
        super.extractRenderState(guiGraphics);
    }
    //?} elif >=26.1 {
    /*@Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public void render(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    *///?}

    @Override
    protected void init()
    {
        final int searchBarWidth = QuickSearchClient.getConfig().ui.searchBarWidth;
        final int resultsHeight = QuickSearchClient.getConfig().ui.resultsBoxHeight;

        final int searchBarX = (this.width - searchBarWidth) / 2;
        final int searchBarY = (this.height - SEARCH_BAR_HEIGHT) / 2 - DISTANCE_FROM_CENTER;

        this.inputWidget = new InputWidget(searchBarX, searchBarY, searchBarWidth, SEARCH_BAR_HEIGHT);
        this.inputWidget.setPlaceholder("Search items or blocks ...");
        // set validator for no symbols
        this.inputWidget.setValidator(text -> text.matches("[/a-zA-Z0-9 -_\"]*"));

        this.searchResultsWidget = new ScrollBoxWidget(
                searchBarX,
                (int) (inputWidget.getY() + SEARCH_BAR_HEIGHT - inputWidget.getOutlineThickness()),
                inputWidget.getWidth(),
                resultsHeight
        );
        this.searchResultsWidget.setShowScrollerAlways(true);

        if (isHotbarEnabledInConfig())
        {
            this.hotbarCollectionWidget = HotbarCollectionWidget.create(
                    searchBarX + (searchBarWidth / 2),
                    searchBarY,
                    searchBarWidth
            );
            this.addRenderableWidget(hotbarCollectionWidget);
        }

        // state and controllers
        this.visibilityController = new VisibilityController(
                inputWidget, searchResultsWidget, hotbarCollectionWidget, //
                this::isHotbarEnabledInConfig
        );

        this.resultPresenter = new ResultPresenter(inputWidget, searchResultsWidget, visibilityController);

        CommandsModeHandler commandsModeHandler = new CommandsModeHandler(inputWidget, resultPresenter);
        ItemModeHandler itemModeHandler = new ItemModeHandler(resultPresenter);

        this.modeSelector = new ModeSelector(inputWidget, resultPresenter, commandsModeHandler, itemModeHandler);

        this.submitHandler = new SubmitHandler(inputWidget, resultPresenter, this::onClose);

        this.inputWidget.addTextChangeListener(this::onTextChanged);
        this.inputWidget.addSubmitListener((text) -> submitHandler.submit(text, isUserInputCommand()));

        this.addRenderableWidget(searchResultsWidget);
        this.addRenderableWidget(inputWidget);

        // show search on open
        visibilityController.setItemResultsVisible(false);

        this.setFocused(inputWidget);

        if (lastQuery.equals("/") || lastQuery.isEmpty()) lastQuery = ""; // empty or just "/" doesn't count as a query

        boolean isLastQueryCommand = lastQuery.startsWith("/");

        if (showCommandOnStartup)
        {
            if (isLastQueryCommand) inputWidget.setSuggestion(lastQuery);
            else inputWidget.setText("/"); // reset
        }
        else
        {
            if (isLastQueryCommand) inputWidget.setText(""); // reset
            else inputWidget.setSuggestion(lastQuery);
        }

        // focus on input widget
        this.inputWidget.setFocused(true);
    }

    /* Input */

    private void onTextChanged(String text)
    {
        modeSelector.onTextChanged(text);
    }

    //? if >=1.21.9 {
    @Override
    public boolean keyPressed(@NonNull KeyEvent kEv)
    {
        if (handleKeyPressed(kEv.key(), 0, kEv.modifiers())) return true;
        return super.keyPressed(kEv);
    }

    @Override
    public boolean charTyped(@NonNull CharacterEvent chEv)
    {
        // Eat the char event generated by the focus-hotbar key (see suppressNextCharInput)
        if (this.suppressNextCharInput)
        {
            this.suppressNextCharInput = false;
            return true;
        }

        return super.charTyped(chEv);
    }

    @Override
    public boolean keyReleased(@NonNull KeyEvent kEv)
    {
        if (isHotbarEnabledInConfig() && this.hotbarCollectionWidget != null)
            this.hotbarCollectionWidget.unpressAllSlots();

        return super.keyReleased(kEv);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent mEv, boolean doubleClick)
    {
        final boolean consumed = super.mouseClicked(mEv, doubleClick);
        if (!consumed)
        {
            // click outside, close spotlight
            this.onClose();
            return true;
        }

        return true;
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (handleKeyPressed(keyCode, scanCode, modifiers)) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        // Eat the char event generated by the focus-hotbar key (see suppressNextCharInput)
        if (this.suppressNextCharInput)
        {
            this.suppressNextCharInput = false;
            return true;
        }

        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        if (isHotbarEnabledInConfig() && this.hotbarCollectionWidget != null)
            this.hotbarCollectionWidget.unpressAllSlots();

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        final boolean consumed = super.mouseClicked(mouseX, mouseY, button);
        if (!consumed)
        {
            // click outside, close spotlight
            this.onClose();
            return true;
        }

        return true;
    }
    *///?}

    private boolean handleKeyPressed(int key, int scanCode, int modifiers)
    {
        // Clear any stale suppression left by a previous (non-printable) focus-key press
        this.suppressNextCharInput = false;

        if (Compat.keyMatches(ModKeybinds.getCloseKey(), key, scanCode, modifiers))
        {
            // remove suggestion on close if config is set to not remember last query
            if (inputWidget.hasSuggestion() && !QuickSearchClient.getConfig().search.rememberLastQuery)
            {
                inputWidget.clearSuggestion();
                return true;
            }

            // clear text if focused and has text
            if (inputWidget.isFocused() && inputWidget.hasText())
            {
                inputWidget.clearText();
                resultPresenter.clearResults();
                visibilityController.setItemResultsVisible(false);
                return true;
            }

            // close by default
            this.onClose();
            return true;
        }

        if (Compat.keyMatches(ModKeybinds.getFocusHotbarKey(), key, scanCode, modifiers) && isHotbarEnabledInConfig() &&
                this.hotbarCollectionWidget != null && Compat.isVisible(this.hotbarCollectionWidget))
        {
            if (this.hotbarCollectionWidget.isFocused())
            {
                this.setFocused(this.inputWidget);
                this.inputWidget.setFocused(true);
            }
            else
            {
                this.setFocused(this.hotbarCollectionWidget);
                this.hotbarCollectionWidget.setFocused(true);
            }

            // the focus key is itself a printable char (e.g. backtick); swallow the
            // charTyped GLFW sends next so it isn't inserted into the input widget
            this.suppressNextCharInput = true;
            return true;
        }

        final boolean inputFocused = this.inputWidget != null && this.inputWidget.isFocused();
        if (!inputFocused && isAlphaNumericKey(key) && !isModifierKey(key) &&
                !isHotbarKey(key, scanCode, modifiers))
        {
            this.setFocused(this.inputWidget);
            this.inputWidget.setFocused(true);
            // stops hotbar route; since focus transferred
        }

        // hotbar route; requires focus
        if (isHotbarEnabledInConfig() && this.hotbarCollectionWidget != null && hotbarCollectionWidget.isFocused())
        {
            for (int i = 0; i < HOTBAR_SLOTS; i++)
            {
                HotbarSlotWidget hotbarWidget = this.hotbarCollectionWidget.getWidgets().get(i);
                if (hotbarWidget != null &&
                        Compat.keyMatches(this.minecraft.options.keyHotbarSlots[i], key, scanCode, modifiers))
                {
                    this.hotbarCollectionWidget.onHotbarKeyPressed(hotbarWidget, modifiers);
                    return true;
                }
            }
        }

        return false;
    }

    /* Overrides for settings */

    //? if >=26.4 {
    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor guiGraphics)
    {
    } // don't render any background
    //?} elif >=26.1 {
    /*@Override
    public void extractBackground(@NonNull GuiGraphicsExtractor guiGraphics, int i, int j, float f)
    {
    } // don't render any background
    *///?} elif >=1.20.2 {
    /*@Override
    public void renderBackground(@NonNull GuiGraphicsExtractor guiGraphics, int i, int j, float f)
    {
    } // don't render any background
    *///?} else {
    /*@Override
    public void renderBackground(@NonNull GuiGraphicsExtractor guiGraphics)
    {
    } // don't render any background
    *///?}

    @Override
    public boolean isPauseScreen() { return false; }

    /* Helpers */

    private boolean isHotbarEnabledInConfig() { return QuickSearchClient.getConfig().hotbar.showHotbarSlots; }

    private boolean isHotbarKey(int key, int scanCode, int modifiers)
    {
        for (int i = 0; i < HOTBAR_SLOTS; i++)
        {
            if (Compat.keyMatches(this.minecraft.options.keyHotbarSlots[i], key, scanCode, modifiers))
            {
                return true;
            }
        }
        return false;
    }

    private static boolean isAlphaNumericKey(int key)
    {
        // A-Z: 65-90
        // a-z: 97-122 (but GLFW uses same codes)
        // 0-9: 48-57
        return (key >= 48 && key <= 57) || (key >= 65 && key <= 90);
    }

    private static boolean isModifierKey(int key)
    {
        return key == GlfwKeys.GLFW_KEY_LEFT_SHIFT || key == GlfwKeys.GLFW_KEY_RIGHT_SHIFT ||
                key == GlfwKeys.GLFW_KEY_LEFT_CONTROL || key == GlfwKeys.GLFW_KEY_RIGHT_CONTROL ||
                key == GlfwKeys.GLFW_KEY_LEFT_ALT || key == GlfwKeys.GLFW_KEY_RIGHT_ALT;
    }

    private boolean isUserInputCommand() { return CommandInputParser.isCommandInput(inputWidget.getText()); }
}
