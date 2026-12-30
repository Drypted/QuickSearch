package com.drypted.quicksearch.client.ui.components;

import com.drypted.quicksearch.client.QuickSearchClient;
import com.drypted.quicksearch.client.config.ModConfig.CompletionType;
import com.drypted.quicksearch.client.core.blueprints.feedback.InputError;
import com.drypted.quicksearch.client.core.blueprints.ui.common.Color;
import com.drypted.quicksearch.client.core.blueprints.ui.common.RoundedCorners;
import com.drypted.quicksearch.client.init.ModKeybinds;
import com.drypted.quicksearch.client.ui.renderer.RenderCommon;
import com.drypted.quicksearch.client.ui.styling.Styles;
import com.drypted.quicksearch.client.ui.styling.Styles.Input;
import com.drypted.quicksearch.client.util.Compat;
import com.drypted.quicksearch.client.util.GlfwKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class InputWidget extends AbstractWidget
{
    private static final Font FONT = Minecraft.getInstance().font;
    private static final String TAB_INDICATOR_LABEL = "Tab";

    // Visual configuration
    private final float outlineThickness;
    private final Color backgroundColor;
    private final Color outlineColor;
    private final Color caretColor;
    private final Color normalTextColor;
    private final Color disabledTextColor;
    private final Color selectionBackgroundColor;
    private final Color selectionTextColor;
    private final Color placeholderColor;
    private final Color ghostTextColor;
    private final Color ghostTextDimColor;
    private final Color tabIndicatorBackgroundColor;
    private final Color tabIndicatorOutlineColor;
    private final Color tabIndicatorTextColor;
    private final float tabIndicatorScale;
    private final int tabIndicatorPaddingX;

    private RoundedCorners rounded;

    // Text state
    private String text = "";
    private int maxLength = 256;
    private String placeholder = "";
    private String suggestion = "";

    // Caret and selection
    private int cursorPos = 0;
    private int selectionStart = -1;
    private int selectionEnd = -1;
    private long caretTime = 0;

    // Scrolling
    private int scrollOffset = 0;

    // Widget states
    private SearchStatus searchStatus = SearchStatus.IDLE;
    private boolean isDisabled = false;
    private boolean isReadOnly = false;
    private boolean hasError = false;
    private @Nullable InputError error;

    // Mouse selection
    private boolean isDragging = false;
    private int dragStartPos = -1;

    // Callbacks
    private final ArrayList<Consumer<String>> onTextChangeCallbacks = new ArrayList<>();
    private final ArrayList<Consumer<String>> onSubmitCallbacks = new ArrayList<>();
    private final ArrayList<Consumer<Boolean>> onFocusChangeCallbacks = new ArrayList<>();
    private Predicate<String> validator = null;

    private final Color LoaderColor = Styles.Input.LOADER_COLOR;

    private final int textPaddingX;
    private final int textPaddingY;
    private final int indicatorPaddingRight;
    private final int caretBlinkTime;
    private final int errorTooltipHeight;
    private final int errorTooltipPadding;
    private final int errorTooltipSpacing;

    public InputWidget(int x, int y, int width, int height)
    {
        super(x, y, width, height, Component.empty());
        this.rounded = Styles.Input.ROUNDED;
        this.outlineThickness = Styles.Input.OUTLINE_THICKNESS;
        this.backgroundColor = Styles.Input.BACKGROUND_COLOR;
        this.outlineColor = Styles.Input.OUTLINE_COLOR;
        this.caretColor = Styles.Input.CARET_COLOR;
        this.normalTextColor = Styles.Input.TEXT_COLOR;
        this.disabledTextColor = Styles.Input.DISABLED_TEXT;
        this.selectionBackgroundColor = Styles.Input.SELECTION_BACKGROUND;
        this.selectionTextColor = Styles.Input.SELECTION_TEXT;
        this.placeholderColor = Styles.Input.PLACEHOLDER_TEXT;
        this.ghostTextColor = Styles.Input.GHOST_TEXT_COLOR;
        this.ghostTextDimColor = Styles.Input.GHOST_TEXT_DIM_COLOR;
        this.tabIndicatorBackgroundColor = Styles.Input.TAB_INDICATOR_BACKGROUND;
        this.tabIndicatorOutlineColor = Styles.Input.TAB_INDICATOR_OUTLINE;
        this.tabIndicatorTextColor = Styles.Input.TAB_INDICATOR_TEXT;
        this.tabIndicatorScale = Styles.Input.TAB_INDICATOR_SCALE;
        this.tabIndicatorPaddingX = Styles.Input.TAB_INDICATOR_PADDING_X;
        this.textPaddingX = Styles.Input.TEXT_PADDING_X;
        this.textPaddingY = Styles.Input.TEXT_PADDING_Y;
        this.indicatorPaddingRight = Styles.Input.INDICATOR_PADDING_RIGHT;
        this.caretBlinkTime = Styles.Input.CARET_BLINK_TIME;
        this.errorTooltipHeight = Styles.Input.ERROR_TOOLTIP_HEIGHT;
        this.errorTooltipPadding = Input.ERROR_TOOLTIP_PADDING;
        this.errorTooltipSpacing = Styles.Input.ERROR_TOOLTIP_SPACING;
    }

    //? if >=26.4 {
    @Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor guiGraphics)
    {
        renderCompat(guiGraphics, guiGraphics.mouseX(), guiGraphics.mouseY(), guiGraphics.partialTicks());
    }

    private void renderCompat(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    //?} elif >=26.1 {
    /*@Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        renderCompat(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderCompat(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    *///?} else {
    /*@Override
    public void renderWidget(@NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick)
    *///?}
    {
        // Determine outline color based on state
        Color currentOutlineColor = shouldShowError()
                                    ? Objects.requireNonNull(this.error).getColor()
                                    : this.outlineColor;

        // Background
        RenderCommon.drawRectangle(
                guiGraphics,
                this.getX(),
                this.getY(),
                this.getX() + this.getWidth(),
                this.getY() + this.getHeight(),
                this.rounded,
                this.outlineThickness,
                true,
                this.backgroundColor,
                currentOutlineColor
        );

        // Calculate text rendering area
        int textX = getTextX();
        int textY = getTextY();
        int textAreaWidth = getTextAreaWidth();
        int textAreaHeight = this.getHeight();

        // Enable scissor for clipping
        guiGraphics.enableScissor(textX, this.getY(), textX + textAreaWidth, this.getY() + textAreaHeight);

        // Render text or placeholder
        if (this.text.isEmpty() && this.suggestion.isEmpty() && !this.placeholder.isEmpty())
        {
            // Render placeholder
            RenderCommon.drawText(guiGraphics, FONT, this.placeholder, textX, textY, placeholderColor.asInt(), false);
        }
        else
        {
            // Render selection highlight
            if (hasSelection())
            {
                drawSelection(guiGraphics, textX, textY);
            }

            // separate text into three parts: before selection, selection, after selection
            String beforeSelection;
            String selection;
            String afterSelection;
            try
            {
                final int start = Math.min(selectionStart, selectionEnd);
                final int end = Math.max(selectionStart, selectionEnd);

                beforeSelection = this.text.substring(0, start);
                selection = this.text.substring(start, end);
                afterSelection = this.text.substring(end);
            }
            catch (Exception e)
            {
                beforeSelection = this.text;
                selection = "";
                afterSelection = "";
            }

            if (shouldShowSuggestion())
            {
                // independent ghost text completes wholly; completion ghost trims the typed prefix
                String ghostText = suggestionIsCompletion() ? suggestion.substring(this.text.length()) : suggestion;

                // the leading part the next Tab press would insert keeps full contrast; the
                // remainder (e.g. words past the first when doing single-word completion) is dimmed
                int completableLength = com.drypted.quicksearch.client.util.Compat.clamp(getCompletableGhostLength(ghostText), 0, ghostText.length());
                String completablePart = ghostText.substring(0, completableLength);
                String remainderPart = ghostText.substring(completableLength);

                int ghostX = textX + FONT.width(this.text) - scrollOffset;
                RenderCommon.drawText(guiGraphics, FONT, completablePart, ghostX, textY, ghostTextColor.asInt(), false);
                RenderCommon.drawText(
                        guiGraphics,
                        FONT,
                        remainderPart,
                        ghostX + FONT.width(completablePart),
                        textY,
                        ghostTextDimColor.asInt(),
                        false
                );
            }

            // Render text
            // Priority: disabled > message > normal
            Color textColor = isDisabled ? disabledTextColor : normalTextColor;
            RenderCommon.drawText(guiGraphics, FONT, beforeSelection, textX - scrollOffset, textY, textColor.asInt(), false);

            RenderCommon.drawText(
                    guiGraphics,
                    FONT,
                    selection,
                    (textX + FONT.width(beforeSelection)) - scrollOffset,
                    textY,
                    selectionTextColor.asInt(),
                    false
            );

            RenderCommon.drawText(
                    guiGraphics,
                    FONT,
                    afterSelection,
                    (textX + FONT.width(beforeSelection) + FONT.width(selection)) - scrollOffset,
                    textY,
                    textColor.asInt(),
                    false
            );
        }

        // Render caret
        if (this.isFocused() && !isReadOnly && shouldDrawCaret())
        {
            drawCaret(guiGraphics, textX, textY);
        }

        // Disable scissor
        guiGraphics.disableScissor();

        // Render status indicators
        switch (this.searchStatus)
        {
            case SEARCHING:
                drawLoadingAtEnd(guiGraphics);
                break;
            case IDLE:
            default:
                break;
        }

        // When idle, hint Tab-completion in the same spot the loader would occupy
        if (shouldShowTabIndicator())
        {
            drawTabIndicator(guiGraphics);
        }

        // Render message
        if (shouldShowError())
        {
            assert this.error != null; // checked in shouldShowError()
            RenderCommon.drawLabelWithScale(
                    guiGraphics,
                    error.getMessage(),
                    0.75f,
                    this.getX(),
                    this.getY() - errorTooltipHeight - errorTooltipSpacing,
                    this.getX() + this.getWidth(),
                    this.getY() - errorTooltipSpacing,
                    RoundedCorners.all(),
                    this.outlineThickness,
                    this.backgroundColor,
                    this.error.getColor(),
                    this.error.getColor()
            );
        }
    }

    /* Drawing Methods */

    private void drawCaret(GuiGraphicsExtractor guiGraphics, int textX, int textY)
    {
        String textBeforeCursor = this.text.substring(0, cursorPos);
        int caretX = textX + FONT.width(textBeforeCursor) - scrollOffset;

        // Only draw if caret is within visible area
        int textAreaWidth = getTextAreaWidth();
        if (caretX >= textX && caretX < textX + textAreaWidth)
        {
            guiGraphics.fill(caretX, textY, caretX + 1, textY + FONT.lineHeight, caretColor.asInt());
        }
    }

    private void drawSelection(GuiGraphicsExtractor guiGraphics, int textX, int textY)
    {
        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);

        String textBeforeStart = this.text.substring(0, start);
        String selectedText = this.text.substring(start, end);

        int selectionX = textX + FONT.width(textBeforeStart) - scrollOffset;
        int selectionWidth = FONT.width(selectedText);

        // Clip selection to visible area
        int textAreaWidth = getTextAreaWidth();
        int visibleSelectionX = Math.max(selectionX, textX);
        int visibleSelectionEnd = Math.min(selectionX + selectionWidth, textX + textAreaWidth);
        int visibleSelectionWidth = visibleSelectionEnd - visibleSelectionX;

        if (visibleSelectionWidth > 0)
        {
            guiGraphics.fill(
                    visibleSelectionX,
                    textY,
                    visibleSelectionX + visibleSelectionWidth,
                    textY + FONT.lineHeight,
                    selectionBackgroundColor.asInt()
            );
        }
    }

    private void drawLoadingAtEnd(GuiGraphicsExtractor guiGraphics)
    {
        int size = this.height - (2 * indicatorPaddingRight);
        int loadingX = this.getX() + this.getWidth() - indicatorPaddingRight - size;
        int loadingY = this.getY() + indicatorPaddingRight;

        RenderCommon.drawThreeDotPulseSpinner(
                guiGraphics,
                loadingX,
                loadingY,
                size,
                LoaderColor,
                System.currentTimeMillis()
        );
    }

    private int tabIndicatorWidth()
    {
        int textWidth = (int) (FONT.width(TAB_INDICATOR_LABEL) * tabIndicatorScale);
        return textWidth + (tabIndicatorPaddingX * 2);
    }

    private void drawTabIndicator(GuiGraphicsExtractor guiGraphics)
    {
        int badgeWidth = tabIndicatorWidth();
        int badgeHeight = this.height - (2 * indicatorPaddingRight);
        int endX = this.getX() + this.getWidth() - indicatorPaddingRight;
        int startX = endX - badgeWidth;
        int startY = this.getY() + indicatorPaddingRight;
        int endY = startY + badgeHeight;

        RenderCommon.drawLabelWithScale(
                guiGraphics,
                TAB_INDICATOR_LABEL,
                tabIndicatorScale,
                startX,
                startY,
                endX,
                endY,
                RoundedCorners.all(),
                1,
                tabIndicatorBackgroundColor,
                tabIndicatorOutlineColor,
                tabIndicatorTextColor,
                false
        );
    }

    /* Helper Methods */

    private int getTextX() { return this.getX() + textPaddingX; }

    private int getTextY() { return this.getY() + (this.height - FONT.lineHeight) / 2 + textPaddingY; }

    private int getTextAreaWidth()
    {
        int indicatorSpace = 0;
        if (searchStatus == SearchStatus.SEARCHING)
        {
            indicatorSpace = this.height;
        }
        else if (shouldShowTabIndicator())
        {
            indicatorSpace = tabIndicatorWidth() + (indicatorPaddingRight * 2);
        }
        return this.getWidth() - (textPaddingX * 2) - indicatorSpace;
    }

    private boolean shouldDrawCaret()
    {
        long elapsed = System.currentTimeMillis() - caretTime;
        return (elapsed / caretBlinkTime) % 2 == 0;
    }

    /* Text Editing */


    //? if >=1.21.9 {
    @Override
    public boolean charTyped(@NonNull CharacterEvent chEv)
    {
        if (!this.isFocused() || isDisabled || isReadOnly) return false;

        if (Compat.isAllowedChatCharacter(chEv.codepoint()))
        {
            insertText(chEv.codepointAsString());
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent keyEvent)
    {
        return handleKeyPressed(keyEvent.key(), keyEvent.modifiers());
    }
    //?} else {
    /*@Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (!this.isFocused() || isDisabled || isReadOnly) return false;

        if (Compat.isAllowedChatCharacter(chr))
        {
            insertText(String.valueOf(chr));
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        return handleKeyPressed(keyCode, modifiers);
    }
    *///?}

    private boolean handleKeyPressed(int key, int modifiers)
    {
        if (!this.isFocused() || isDisabled) return false;

        boolean ctrl = (modifiers & GlfwKeys.GLFW_MOD_CONTROL) != 0 ||
                (modifiers & GlfwKeys.GLFW_MOD_SUPER) != 0;
        boolean shift = (modifiers & GlfwKeys.GLFW_MOD_SHIFT) != 0;

        // Accept suggestion with Tab (only if cursor is at end and no selection)
        if (key == GlfwKeys.GLFW_KEY_TAB && shouldShowSuggestion())
        {
            if (!suggestionIsCompletion())
            {
                // if ghost text, one press completes entire suggestion
                setText(suggestion);
                return true;
            }

            if (shift) switch (QuickSearchClient.getConfig().search.shiftCompletionType)
            {
                case NONE -> { }
                case SINGLE_WORD ->
                {
                    String remaining = suggestion.substring(text.length());
                    if (!remaining.isEmpty())
                    {
                        // insert the next word + space (if any word after this one)
                        insertText(remaining.contains(" ")
                                   ? remaining.substring(0, remaining.indexOf(" ") + 1)
                                   : remaining);
                    }
                }
                case WHOLE_QUERY ->
                {
                    // Complete the entire suggestion
                    setText(suggestion);
                }
            }
            else switch (QuickSearchClient.getConfig().search.normalCompletionType)
            {
                case NONE -> { }
                case SINGLE_WORD ->
                {
                    String remaining = suggestion.substring(text.length());
                    if (!remaining.isEmpty())
                    {
                        // insert the next word + space (if any word after this one)
                        insertText(remaining.contains(" ")
                                   ? remaining.substring(0, remaining.indexOf(" ") + 1)
                                   : remaining);
                    }
                }
                case WHOLE_QUERY ->
                {
                    // Complete the entire suggestion
                    setText(suggestion);
                }
            }

            clearSuggestion(); // Clear suggestion after accepting
            return true;
        }

        // Clipboard operations
        if (ctrl)
        {
            switch (key)
            {
                case GlfwKeys.GLFW_KEY_C:
                    copyToClipboard();
                    return true;
                case GlfwKeys.GLFW_KEY_X:
                    if (!isReadOnly)
                    {
                        cutToClipboard();
                    }
                    return true;
                case GlfwKeys.GLFW_KEY_V:
                    if (!isReadOnly)
                    {
                        pasteFromClipboard();
                    }
                    return true;
                case GlfwKeys.GLFW_KEY_A:
                    selectAll();
                    return true;
            }
        }

        if (isReadOnly && (key == GlfwKeys.GLFW_KEY_BACKSPACE || key == GlfwKeys.GLFW_KEY_DELETE))
            return false;

        if (Compat.keyMatches(ModKeybinds.getInputSubmitKey(), key, 0, modifiers))
        {
            submit();
            return true;
        }

        // Movement and editing
        return switch (key)
        {
            case GlfwKeys.GLFW_KEY_LEFT ->
            {
                moveCursorLeft(ctrl, shift);
                yield true;
            }
            case GlfwKeys.GLFW_KEY_RIGHT ->
            {
                moveCursorRight(ctrl, shift);
                yield true;
            }
            case GlfwKeys.GLFW_KEY_HOME ->
            {
                moveCursorToStart(shift);
                yield true;
            }
            case GlfwKeys.GLFW_KEY_END ->
            {
                moveCursorToEnd(shift);
                yield true;
            }
            case GlfwKeys.GLFW_KEY_BACKSPACE ->
            {
                // Ctrl/Cmd + Backspace clears the entire field
                if (ctrl) clearText();
                else handleBackspace();
                yield true;
            }
            case GlfwKeys.GLFW_KEY_DELETE ->
            {
                handleDelete(ctrl);
                yield true;
            }
            default -> false;
        };
    }

    private boolean suggestionIsCompletion()
    {
        return !text.isEmpty() && suggestion.toLowerCase().startsWith(text.toLowerCase()) &&
                !suggestion.equalsIgnoreCase(text);
    }

    /* Cursor Movement */

    private void moveCursorLeft(boolean byWord, boolean selecting)
    {
        if (byWord)
        {
            moveCursorByWord(-1, selecting);
        }
        else
        {
            int newPos = Math.max(0, cursorPos - 1);
            setCursorPosition(newPos, selecting);
        }
    }

    private void moveCursorRight(boolean byWord, boolean selecting)
    {
        if (byWord)
        {
            moveCursorByWord(1, selecting);
        }
        else
        {
            int newPos = Math.min(text.length(), cursorPos + 1);
            setCursorPosition(newPos, selecting);
        }
    }

    private void moveCursorByWord(int direction)
    {
        moveCursorByWord(direction, false);
    }

    private void moveCursorByWord(int direction, boolean selecting)
    {
        int newPos;

        if (direction < 0)
        {
            // Move left by word
            newPos = findPreviousWordBoundary(cursorPos);
        }
        else
        {
            // Move right by word
            newPos = findNextWordBoundary(cursorPos);
        }

        setCursorPosition(newPos, selecting);
    }

    private void moveCursorToStart(boolean selecting)
    {
        setCursorPosition(0, selecting);
    }

    private void moveCursorToEnd(boolean selecting)
    {
        setCursorPosition(text.length(), selecting);
    }

    private void setCursorPosition(int pos, boolean selecting)
    {
        pos = com.drypted.quicksearch.client.util.Compat.clamp(pos, 0, text.length());

        if (selecting)
        {
            if (selectionStart == -1)
            {
                selectionStart = cursorPos;
            }
            selectionEnd = pos;
        }
        else
        {
            clearSelection();
        }

        cursorPos = pos;
        updateScrollOffset();
        resetCaretBlink();
    }

    /* Word Boundaries */

    private int findPreviousWordBoundary(int from)
    {
        if (from <= 0) return 0;

        int pos = from - 1;

        // Skip whitespace
        while (pos > 0 && Character.isWhitespace(text.charAt(pos)))
        {
            pos--;
        }

        // Skip word characters
        while (pos > 0 && !Character.isWhitespace(text.charAt(pos - 1)))
        {
            pos--;
        }

        return pos;
    }

    private int findNextWordBoundary(int from)
    {
        if (from >= text.length()) return text.length();

        int pos = from;

        // Skip current word
        while (pos < text.length() && !Character.isWhitespace(text.charAt(pos)))
        {
            pos++;
        }

        // Skip whitespace
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos)))
        {
            pos++;
        }

        return pos;
    }

    /* Selection */

    private boolean hasSelection()
    {
        return selectionStart != -1 && selectionEnd != -1 && selectionStart != selectionEnd;
    }

    private void clearSelection()
    {
        selectionStart = -1;
        selectionEnd = -1;
    }

    private void selectAll()
    {
        selectionStart = 0;
        selectionEnd = text.length();
        cursorPos = text.length();
        updateScrollOffset();
    }

    private String getSelectedText()
    {
        if (!hasSelection()) return "";

        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);
        return text.substring(start, end);
    }

    private void deleteSelection()
    {
        if (!hasSelection()) return;

        int start = Math.min(selectionStart, selectionEnd);
        int end = Math.max(selectionStart, selectionEnd);

        text = text.substring(0, start) + text.substring(end);
        cursorPos = start;
        clearSelection();
        notifyTextChanged();
    }

    /* Text Insertion and Deletion */

    private void insertText(String str)
    {
        if (hasSelection())
        {
            deleteSelection();
        }

        // Check max length
        if (text.length() + str.length() > maxLength)
        {
            str = str.substring(0, maxLength - text.length());
            if (str.isEmpty()) return;
        }

        text = text.substring(0, cursorPos) + str + text.substring(cursorPos);
        cursorPos += str.length();
        clearSelection();
        updateScrollOffset();
        resetCaretBlink();
        notifyTextChanged();
    }

    private void handleBackspace()
    {
        if (hasSelection())
        {
            deleteSelection();
            updateScrollOffset();
            resetCaretBlink();
            return;
        }

        if (cursorPos == 0) return;

        text = text.substring(0, cursorPos - 1) + text.substring(cursorPos);
        cursorPos--;

        updateScrollOffset();
        resetCaretBlink();
        notifyTextChanged();
    }

    private void handleDelete(boolean byWord)
    {
        if (hasSelection())
        {
            deleteSelection();
            updateScrollOffset();
            resetCaretBlink();
            return;
        }

        if (cursorPos >= text.length()) return;

        if (byWord)
        {
            int newPos = findNextWordBoundary(cursorPos);
            text = text.substring(0, cursorPos) + text.substring(newPos);
        }
        else
        {
            text = text.substring(0, cursorPos) + text.substring(cursorPos + 1);
        }

        updateScrollOffset();
        resetCaretBlink();
        notifyTextChanged();
    }

    /* Clipboard */

    private void copyToClipboard()
    {
        if (!hasSelection()) return;

        String selected = getSelectedText();
        Minecraft.getInstance().keyboardHandler.setClipboard(selected);
    }

    private void cutToClipboard()
    {
        if (!hasSelection()) return;

        copyToClipboard();
        deleteSelection();
        updateScrollOffset();
        resetCaretBlink();
    }

    private void pasteFromClipboard()
    {
        String clipboard = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (clipboard.isEmpty()) return;

        // Filter allowed characters
        StringBuilder filtered = new StringBuilder();
        for (char c : clipboard.toCharArray())
        {
            if (Compat.isAllowedChatCharacter(c))
            {
                filtered.append(c);
            }
        }

        if (!filtered.isEmpty())
        {
            insertText(filtered.toString());
        }
    }

    /* Scrolling */

    private void updateScrollOffset()
    {
        String textBeforeCursor = text.substring(0, cursorPos);
        int caretPixelPos = FONT.width(textBeforeCursor);
        int textAreaWidth = getTextAreaWidth();

        // Scroll right if caret is beyond visible area
        if (caretPixelPos - scrollOffset > textAreaWidth - 5)
        {
            scrollOffset = caretPixelPos - textAreaWidth + 5;
        }

        // Scroll left if caret is before visible area
        if (caretPixelPos - scrollOffset < 5)
        {
            scrollOffset = Math.max(0, caretPixelPos - 5);
        }

        // Clamp scroll offset
        int maxScroll = Math.max(0, FONT.width(text) - textAreaWidth);
        scrollOffset = com.drypted.quicksearch.client.util.Compat.clamp(scrollOffset, 0, maxScroll);
    }

    private void resetCaretBlink()
    {
        caretTime = System.currentTimeMillis();
    }

    /* Mouse Interaction */

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent mEv, boolean doubleClick)
    {
        return handleMouseClicked(mEv.x(), mEv.y(), mEv.button());
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent mEv, double dragX, double dragY)
    {
        return handleMouseDragged(mEv.x());
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent mEv)
    {
        return handleMouseReleased(mEv.button());
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        return handleMouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
    {
        return handleMouseDragged(mouseX);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        return handleMouseReleased(button);
    }
    *///?}

    private boolean handleMouseClicked(double mouseX, double mouseY, int button)
    {
        if (!this.isMouseOver(mouseX, mouseY))
        {
            if (this.isFocused())
            {
                setFocused(false);
            }

            return false;
        }

        if (isDisabled) return false;

        // Left click
        if (button == 0)
        {
            setFocused(true);

            // Single click - place caret
            int clickPos = getCharacterIndexAt(mouseX);
            setCursorPosition(clickPos, false);
            updateScrollOffset();
            isDragging = true;
            dragStartPos = clickPos;

            return true;
        }

        return false;
    }

    private boolean handleMouseDragged(double mouseX)
    {
        if (!isDragging || isDisabled) return false;

        double clampedX = Math.max(getTextX(), mouseX);
        int currentPos = getCharacterIndexAt(clampedX);
        selectionStart = dragStartPos;
        selectionEnd = currentPos;
        cursorPos = currentPos;
        updateScrollOffset();

        return true;
    }

    private boolean handleMouseReleased(int button)
    {
        if (button == 0 && isDragging)
        {
            isDragging = false;
            return true;
        }
        return false;
    }

    private int getCharacterIndexAt(double mouseX)
    {
        int textX = getTextX();
        int relativeX = (int) mouseX - textX + scrollOffset;

        if (relativeX <= 0) return 0;

        int width = 0;
        for (int i = 0; i < text.length(); i++)
        {
            int charWidth = FONT.width(String.valueOf(text.charAt(i)));
            if (relativeX < width + charWidth)
            {
                return i;
            }
            width += charWidth;
        }

        return text.length();
    }

    private void selectWordAt(int pos)
    {
        if (text.isEmpty()) return;

        pos = com.drypted.quicksearch.client.util.Compat.clamp(pos, 0, text.length() - 1);

        int start = pos;
        int end = pos;

        // Expand to word boundaries
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1)))
        {
            start--;
        }

        while (end < text.length() && !Character.isWhitespace(text.charAt(end)))
        {
            end++;
        }

        selectionStart = start;
        selectionEnd = end;
        cursorPos = end;
        updateScrollOffset();
    }

    /* Focus */

    @Override
    public void setFocused(boolean focused)
    {
        boolean wasFocused = this.isFocused();
        super.setFocused(focused);

        if (focused && !wasFocused)
        {
            resetCaretBlink();
        }

        if (wasFocused != focused)
        {
            if (!focused)
            {
                clearSelection();
            }

            for (Consumer<Boolean> callback : onFocusChangeCallbacks)
            {
                callback.accept(focused);
            }
        }
    }

    /* Submission */

    private void submit()
    {
        for (Consumer<String> callback : onSubmitCallbacks)
        {
            callback.accept(text);
        }
    }

    /* Validation */

    private void notifyTextChanged()
    {
        // Clear suggestion when text changes
        clearSuggestion();

        // Validate
        if (validator != null)
        {
            hasError = !validator.test(text);
        }

        // Notify callbacks
        for (Consumer<String> callback : onTextChangeCallbacks)
        {
            callback.accept(text);
        }
    }

    /* Accessibility */

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output)
    {
        if (isDisabled)
        {
            output.add(NarratedElementType.TITLE, Component.literal("Search input (disabled)"));
        }
        else if (isReadOnly)
        {
            output.add(NarratedElementType.TITLE, Component.literal("Search input (read-only): " + text));
        }
        else
        {
            String narration = "Search input";

            if (!text.isEmpty())
            {
                narration += ": " + text;
            }
            else if (!placeholder.isEmpty())
            {
                narration += " (placeholder: " + placeholder + ")";
            }

            if (hasSelection())
            {
                narration += ". Selected: " + getSelectedText();
            }
            else
            {
                narration += ". Cursor at position " + cursorPos;
            }

            if (hasError)
            {
                narration += ". Invalid input";
            }

            if (Objects.requireNonNull(searchStatus) == SearchStatus.SEARCHING)
            {
                narration += ". Searching";
            }

            output.add(NarratedElementType.TITLE, Component.literal(narration));
        }
    }

    /* Getters and Setters */

    public String getText() { return text; }

    public void setText(String text)
    {
        this.text = text == null ? "" : text.substring(0, Math.min(text.length(), maxLength));
        this.cursorPos = Math.max(cursorPos, this.text.length());
        clearSelection();
        updateScrollOffset();
        notifyTextChanged();
    }

    public String getSuggestion() { return suggestion; }

    public boolean hasSuggestion() { return this.shouldShowSuggestion(); }

    public void setSuggestion(String suggestion)
    {
        this.suggestion = suggestion;
    }

    public void clearSuggestion()
    {
        suggestion = "";
    }

    public SearchStatus getSearchStatus() { return searchStatus; }

    public void setSearchStatus(SearchStatus searchStatus)
    {
        this.searchStatus = searchStatus;
    }

    public boolean isDisabled() { return isDisabled; }

    public void setDisabled(boolean disabled)
    {
        this.isDisabled = disabled;
        if (disabled && this.isFocused())
        {
            setFocused(false);
        }
    }

    public boolean isReadOnly() { return isReadOnly; }

    public void setReadOnly(boolean readOnly)
    {
        this.isReadOnly = readOnly;
    }

    public String getPlaceholder() { return placeholder; }

    public void setPlaceholder(String placeholder)
    {
        this.placeholder = placeholder == null ? "" : placeholder;
    }

    public int getMaxLength() { return maxLength; }

    public void setMaxLength(int maxLength)
    {
        this.maxLength = Math.max(1, maxLength);
        if (text.length() > this.maxLength)
        {
            setText(text.substring(0, this.maxLength));
        }
    }

    public void setValidator(Predicate<String> validator)
    {
        this.validator = validator;
        notifyTextChanged(); // Re-validate current text
    }

    public float getOutlineThickness() { return outlineThickness; }

    public RoundedCorners getRounded() { return rounded; }

    public void setRounded(RoundedCorners rounded)
    {
        this.rounded = rounded;
    }

    /* ERROR */

    public Predicate<String> getValidator() { return validator; }

    public boolean hasError() { return hasError; }

    public void showError(InputError error)
    {
        this.error = error;
        this.hasError = true;
    }

    public void clearError()
    {
        this.error = null;
        this.hasError = false;
    }

    public @Nullable InputError getError() { return error; }

    private boolean shouldShowError()
    {
        return this.hasError && this.error != null && this.error.getMessage() != null &&
                !this.error.getMessage().isEmpty();
    }

    /* Public Methods */

    public void clearText()
    {
        this.text = "";
        this.cursorPos = 0;
        clearSelection();
        scrollOffset = 0;
        notifyTextChanged();
    }

    public boolean hasText() { return !this.text.isEmpty(); }

    /* Utils */

    private boolean shouldShowSuggestion()
    {
        return QuickSearchClient.getConfig().search.normalCompletionType != CompletionType.NONE
                // not disabled
                && !suggestion.isEmpty() // not empty
                && cursorPos == text.length() // cursor at end
                && !hasSelection()  // not selecting
                ;
    }

    private boolean shouldShowTabIndicator()
    {
        return QuickSearchClient.getConfig().search.showCompletionIndicator && this.searchStatus == SearchStatus.IDLE &&
                this.isFocused() && shouldShowSuggestion();
    }

    /**
     * Length of the leading slice of {@code ghostText} that the next Tab press would actually insert, given the
     * currently held modifiers. The remainder is rendered dimmed as a preview.
     */
    private int getCompletableGhostLength(String ghostText)
    {
        // independent ghost text (not a prefix completion) is inserted in full on Tab
        if (!suggestionIsCompletion()) return ghostText.length();

        CompletionType activeType = Compat.hasShiftDown()
                                    ? QuickSearchClient.getConfig().search.shiftCompletionType
                                    : QuickSearchClient.getConfig().search.normalCompletionType;

        return switch (activeType)
        {
            case NONE -> 0;
            case WHOLE_QUERY -> ghostText.length();
            case SINGLE_WORD -> ghostText.contains(" ") ? ghostText.indexOf(" ") + 1 : ghostText.length();
        };
    }

    /* Callbacks */

    public void addTextChangeListener(Consumer<String> listener)
    {
        this.onTextChangeCallbacks.add(listener);
    }

    public void addSubmitListener(Consumer<String> listener)
    {
        this.onSubmitCallbacks.add(listener);
    }

    public void addFocusChangeListener(Consumer<Boolean> listener)
    {
        this.onFocusChangeCallbacks.add(listener);
    }

    /* Inner Classes */

    public enum SearchStatus
    {
        IDLE,
        SEARCHING
    }
}
