package com.drypted.quicksearch.client.ui.components;

import com.drypted.quicksearch.client.core.blueprints.ui.ScrollBoxWidgetEntry;
import com.drypted.quicksearch.client.core.blueprints.ui.common.Color;
import com.drypted.quicksearch.client.core.blueprints.ui.common.Colors;
import com.drypted.quicksearch.client.core.blueprints.ui.common.RoundedCorners;
import com.drypted.quicksearch.client.ui.renderer.RenderCommon;
import com.drypted.quicksearch.client.ui.styling.Styles;
import com.drypted.quicksearch.client.util.GlfwKeys;
//? if >=1.21.9 {
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScrollBoxWidget extends AbstractWidget
{
    private RoundedCorners rounded;

    private final List<WidgetEntry> children = new ArrayList<>();
    private final int margin;
    private final int spacing;
    private final float outlineThickness;
    private boolean showScrollerAlways;
    private final Color bgColor;
    private final Color outlineColor;
    private final Color scrollbarColor;
    private final Color scrollerColor;
    private final int scrollbarWidth;

    private double scrollAmount;
    private boolean scrolling;

    private int lastId = 0;
    private int selectedIndex = 0;

    private Consumer<Boolean> onFocus;

    public ScrollBoxWidget(int x, int y, int width, int height)
    {
        super(x, y, width, height, Component.empty());
        this.margin = Styles.ScrollBox.MARGIN;
        this.spacing = Styles.ScrollBox.SPACING;
        this.outlineThickness = Styles.ScrollBox.OUTLINE_THICKNESS;
        this.rounded = Styles.ScrollBox.ROUNDED;
        this.scrollbarWidth = Styles.ScrollBox.SCROLLBAR_WIDTH;
        this.showScrollerAlways = false;
        this.bgColor = Styles.ScrollBox.BACKGROUND_COLOR;
        this.outlineColor = Styles.ScrollBox.OUTLINE_COLOR;
        this.scrollbarColor = Styles.ScrollBox.SCROLLBAR_COLOR;
        this.scrollerColor = Styles.ScrollBox.SCROLLER_COLOR;
    }

    /* Children */

    public int addChildRow(AbstractWidget widget)
    {
        int id = lastId++;
        this.children.add(new WidgetEntry(widget, id));
        return id;
    }

    @Nullable
    public AbstractWidget getChild(int id)
    {
        for (WidgetEntry entry : children)
        {
            if (entry.id == id)
            {
                return entry.widget;
            }
        }
        return null;
    }

    @Nullable
    public AbstractWidget getChildByIndex(int index)
    {
        if (index < 0 || index >= children.size()) return null;
        return children.get(index).widget;
    }

    public List<AbstractWidget> getAllChildren()
    {
        List<AbstractWidget> widgets = new ArrayList<>();
        for (WidgetEntry entry : children)
        {
            widgets.add(entry.widget);
        }
        return widgets;
    }

    public void removeAllChildren()
    {
        selectedIndex = -1;
        children.clear();
        setScrollAmount(0.0);
    }

    /* Meta (Scroll Logic) */

    private int contentHeight()
    {
        // outlineThickness is included on both top and bottom, mirroring how layoutChildren positions children
        int height = (int) (margin + outlineThickness);

        for (int i = 0; i < children.size(); i++)
        {
            height += children.get(i).widget.getHeight();
            // spacing is between items only, not after the last one
            if (i < children.size() - 1) height += spacing;
        }

        return (int) (height + margin + outlineThickness);
    }

    private double scrollRate() { return 10.0; }

    private int maxScrollAmount() { return Math.max(0, contentHeight() - height); }

    private boolean scrollbarVisible()
    {
        if (showScrollerAlways) return true;
        return (maxScrollAmount() > 0);
    }

    private float scrollerHeight()
    {
        // viewport and content are both measured in the inner space (inside the outline border)
        final float viewportHeight = height - outlineThickness * 2;
        final int totalContentHeight = contentHeight();

        final float rawScrollerHeight = (viewportHeight * viewportHeight) / (float) totalContentHeight;

        final int minScrollerHeight = 32;

        // max scroller height is viewport height
        return com.drypted.quicksearch.client.util.Compat.clamp(rawScrollerHeight, minScrollerHeight, viewportHeight);
    }

    private float scrollBarX()
    {
        // inset by outlineThickness so the scrollbar sits inside the border, not on top of it
        return (getX() + getWidth()) - outlineThickness - scrollbarWidth;
    }

    private float scrollBarY()
    {
        final int maxScrollAmount = maxScrollAmount();
        // scrollbar track starts inside the outline border
        final float topY = getY() + outlineThickness;

        if (maxScrollAmount <= 0)
        {
            return topY;
        }

        final float availableTrackHeight = (height - outlineThickness * 2) - scrollerHeight();
        final double scrollRatio = scrollAmount / maxScrollAmount;
        final double scrollerOffset = scrollRatio * availableTrackHeight;

        return (float) (topY + scrollerOffset);
    }

    private void setScrollAmount(double amount)
    {
        this.scrollAmount = com.drypted.quicksearch.client.util.Compat.clamp(amount, 0.0, (double) maxScrollAmount());
    }

    private boolean isOverScrollbar(double mouseX, double mouseY)
    {
        return mouseX >= scrollBarX() && mouseX <= scrollBarX() + scrollbarWidth && mouseY >= getY() &&
                mouseY < (getY() + getHeight());
    }

    private void updateScrollPosition(double mouseY)
    {
        final int topY = getY();
        final int bottomY = (getY() + getHeight());

        if (mouseY < topY)
        {
            setScrollAmount(0.0);
        }
        else if (mouseY > bottomY)
        {
            setScrollAmount(maxScrollAmount());
        }
        else
        {
            final float scrollerHeight = scrollerHeight();
            // track height is the inner viewport height (inside outline), not the full widget height
            final int trackHeight = (int) ((height - outlineThickness * 2) - scrollerHeight);

            // This centers the scroller thumb on the mouse cursor
            final double mouseOffset = mouseY - getY() - outlineThickness - scrollerHeight / 2.0;
            final double scrollRatio = com.drypted.quicksearch.client.util.Compat.clamp(mouseOffset / trackHeight, 0.0, 1.0);

            setScrollAmount(scrollRatio * maxScrollAmount());
        }
    }

    /* Mouse Scroll Input */

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent mEv, boolean doubleClick)
    {
        // Check scrollbar first
        if (scrollbarVisible() && isValidClickButton(mEv.buttonInfo()) && isOverScrollbar(mEv.x(), mEv.y()))
        {
            this.scrolling = true;

            updateScrollPosition(mEv.y());

            return true;
        }

        // Check children (in reverse order for proper z-order)
        if (isMouseOver(mEv.x(), mEv.y()))
        {
            for (int i = children.size() - 1; i >= 0; i--)
            {
                AbstractWidget w = children.get(i).widget;
                if (w.mouseClicked(mEv, doubleClick)) return true;
            }
        }

        return false;
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent mEv)
    {
        this.scrolling = false;

        for (int i = 0; i < children.size(); i++)
        {
            AbstractWidget entry = children.get(i).widget;
            entry.mouseReleased(mEv);
            if (entry.isMouseOver(mEv.x(), mEv.y())) selectChildByIndex(i);
        }
        return false;
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent mEv, double deltaX, double deltaY)
    {
        if (scrolling)
        {
            updateScrollPosition(mEv.y());
            return true;
        }

        return super.mouseDragged(mEv, deltaX, deltaY);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        if (scrollbarVisible() && isValidClickButton(button) && isOverScrollbar(mouseX, mouseY))
        {
            this.scrolling = true;

            updateScrollPosition(mouseY);

            return true;
        }

        if (isMouseOver(mouseX, mouseY))
        {
            for (int i = children.size() - 1; i >= 0; i--)
            {
                AbstractWidget w = children.get(i).widget;
                if (w.mouseClicked(mouseX, mouseY, button)) return true;
            }
        }

        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        this.scrolling = false;

        for (int i = 0; i < children.size(); i++)
        {
            AbstractWidget entry = children.get(i).widget;
            entry.mouseReleased(mouseX, mouseY, button);
            if (entry.isMouseOver(mouseX, mouseY)) selectChildByIndex(i);
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        if (scrolling)
        {
            updateScrollPosition(mouseY);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    *///?}

    //? if >=1.20.2 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        return handleMouseScrolled(mouseX, mouseY, scrollY);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY)
    {
        return handleMouseScrolled(mouseX, mouseY, scrollY);
    }
    *///?}

    private boolean handleMouseScrolled(double mouseX, double mouseY, double scrollY)
    {
        if (!visible || !isMouseOver(mouseX, mouseY))
        {
            return false;
        }

        this.scrolling = true;

        setScrollAmount(scrollAmount - scrollY * scrollRate());
        return true;
    }

    public int getChildWidth()
    {
        // left inset:  outlineThickness + margin
        // right inset: outlineThickness + margin + scrollbar (when visible); scrollbar itself sits inset by outlineThickness
        int inset = (int) ((margin + outlineThickness) * 2);
        if (scrollbarVisible()) inset += scrollbarWidth;
        return this.width - inset;
    }

    /* Render */

    //? if >=26.4 {
    @Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g)
    {
        renderCompat(g, g.mouseX(), g.mouseY(), g.partialTicks());
    }

    private void renderCompat(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float delta)
    //?} elif >=26.1 {
    /*@Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float delta)
    {
        renderCompat(g, mouseX, mouseY, delta);
    }

    private void renderCompat(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float delta)
    *///?} else {
    /*@Override
    public void renderWidget(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float delta)
    *///?}
    {
        layoutChildren();

        final int x1 = getX();
        final int y1 = getY();
        final int x2 = x1 + width;
        final int y2 = y1 + height;

        drawBackground(g, x1, y1, x2, y2);
        drawChildren(g, mouseX, mouseY, delta, x1, y1, x2, y2);
        renderCustomScrollbar(g);

        //? if >=1.21.9 {
        if (isOverScrollbar(mouseX, mouseY))
        {
            g.requestCursor(this.scrolling ? CursorTypes.RESIZE_NS : CursorTypes.POINTING_HAND);
        }
        //?}
    }

    private void layoutChildren()
    {
        int scroll = (int) scrollAmount;
        // children start after both the outline border and the margin on the top
        int yOffset = (int) (outlineThickness + margin);

        for (WidgetEntry entry : children)
        {
            AbstractWidget widget = entry.widget;

            // x: respect outline border + margin; keep children clear of the scrollbar on the right
            com.drypted.quicksearch.client.util.Compat.setWidgetPosition(widget, (int) (getX() + outlineThickness + margin), getY() + yOffset - scroll);
            widget.setWidth(getChildWidth());

            yOffset += widget.getHeight() + spacing;
        }
    }

    private void drawBackground(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2)
    {
        RenderCommon.drawRectangle(g, x1, y1, x2, y2, rounded, outlineThickness, true, bgColor, outlineColor);
    }

    private void drawChildren(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, int x1, int y1, int x2, int y2)
    {
        // Clip to the inner content area, keeping children behind the outline and clear of the scrollbar
        g.enableScissor(
                (int) (x1 + outlineThickness),
                (int) (y1 + outlineThickness),
                (int) (x2 - outlineThickness - (scrollbarVisible() ? scrollbarWidth : 0)),
                (int) (y2 - outlineThickness)
        );

        for (WidgetEntry e : children)
        {
            AbstractWidget child = e.widget;
            if (!com.drypted.quicksearch.client.util.Compat.isVisible(child)) continue;
            //? if >=26.4 {
            child.extractRenderState(g);
            //?} elif >=26.1 {
            /*child.extractRenderState(g, mouseX, mouseY, delta);
            *///?} else {
            /*child.render(g, mouseX, mouseY, delta);
            *///?}
        }

        g.disableScissor();
    }

    private void renderCustomScrollbar(GuiGraphicsExtractor g)
    {
        if (!scrollbarVisible())
        {
            return;
        }

        // scrollbar background
        RenderCommon.drawRectangle(
                g,
                scrollBarX(),
                getY() + outlineThickness,
                scrollBarX() + scrollbarWidth,
                (getY() + getHeight()) - outlineThickness,
                RoundedCorners.none(),
                0,
                false,
                scrollbarColor,
                outlineColor
        );
        // scroller
        RenderCommon.drawRectangle(
                g,
                scrollBarX(),
                scrollBarY(),
                scrollBarX() + scrollbarWidth,
                scrollBarY() + scrollerHeight(),
                RoundedCorners.none(),
                outlineThickness,
                true,
                scrollerColor,
                scrollerColor
        );
        // line
        RenderCommon.drawRectangle(
                g,
                scrollBarX(),
                getY() + outlineThickness,
                scrollBarX() + outlineThickness,
                (getY() + getHeight()) - outlineThickness,
                RoundedCorners.none(),
                0,
                false,
                outlineColor,
                Colors.CLEAR
        );
    }

    /* Select Element with keys */

    @Override
    public void setFocused(boolean focused)
    {
        super.setFocused(focused);
        if (onFocus != null)
        {
            onFocus.accept(focused);
        }

        // select
        if (selectedIndex < 0 && !children.isEmpty())
        {
            selectedIndex = 0;
        }
        // handles null state inside
        updateSelectionState(selectedIndex, focused);
    }

    //? if >=1.21.9 {
    @Override
    public boolean keyPressed(@NonNull KeyEvent kEv)
    {
        if (children.isEmpty()) return super.keyPressed(kEv);
        return handleKeyPressed(kEv.key(), kEv);
    }

    private boolean handleKeyPressed(int key, KeyEvent kEv)
    {
        switch (key)
        {
            case GlfwKeys.GLFW_KEY_UP ->
            {
                unpressAllChildren();
                changeSelection(-1);
                return true;
            }
            case GlfwKeys.GLFW_KEY_DOWN ->
            {
                unpressAllChildren();
                changeSelection(1);
                return true;
            }
            case GlfwKeys.GLFW_KEY_SPACE, GlfwKeys.GLFW_KEY_ENTER, GlfwKeys.GLFW_KEY_KP_ENTER ->
            {
                if (getChildByIndex(selectedIndex) instanceof ScrollBoxWidgetEntry pressable)
                {
                    pressable.press();
                    return true;
                }
            }
        }

        return super.keyPressed(kEv);
    }

    @Override
    public boolean keyReleased(@NonNull KeyEvent kEv)
    {
        if (children.isEmpty()) return super.keyPressed(kEv);

        // unpress all on any key release; if specified, it breaks when moving up and down while holding pressing key
        unpressAllChildren();

        return super.keyReleased(kEv);
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (children.isEmpty()) return super.keyPressed(keyCode, scanCode, modifiers);

        switch (keyCode)
        {
            case GlfwKeys.GLFW_KEY_UP ->
            {
                unpressAllChildren();
                changeSelection(-1);
                return true;
            }
            case GlfwKeys.GLFW_KEY_DOWN ->
            {
                unpressAllChildren();
                changeSelection(1);
                return true;
            }
            case GlfwKeys.GLFW_KEY_SPACE, GlfwKeys.GLFW_KEY_ENTER, GlfwKeys.GLFW_KEY_KP_ENTER ->
            {
                if (getChildByIndex(selectedIndex) instanceof ScrollBoxWidgetEntry pressable)
                {
                    pressable.press();
                    return true;
                }
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        if (children.isEmpty()) return super.keyPressed(keyCode, scanCode, modifiers);

        unpressAllChildren();

        return super.keyReleased(keyCode, scanCode, modifiers);
    }
    *///?}

    private void unpressAllChildren()
    {
        if (getChildByIndex(selectedIndex) instanceof ScrollBoxWidgetEntry pressable)
        {
            pressable.unpress();
        }
    }

    /**
     * Moves the selection by a relative amount (e.g., +1 or -1) and wraps if necessary.
     */
    private void changeSelection(int delta)
    {
        int oldIndex = selectedIndex;

        // Calculate new index with wrapping
        int newIndex = selectedIndex + delta;
        // wrap around
        if (newIndex < 0) newIndex = children.size() - 1;
        else if (newIndex >= children.size()) newIndex = 0;

        if (oldIndex != newIndex)
        {
            updateSelectionState(oldIndex, false); // Deselect old
        }

        selectedIndex = newIndex;
        updateSelectionState(selectedIndex, true); // Select new
        scrollChildToView(selectedIndex);
    }

    /**
     * Updates a specific child's selection state if it implements ScrollBoxWidgetEntry.
     */
    private void updateSelectionState(int index, boolean isSelected)
    {
        AbstractWidget widget = getChildByIndex(index);
        if (widget instanceof ScrollBoxWidgetEntry selectable)
        {
            selectable.select(isSelected);
        }
    }

    /**
     * Selects a child by index and deselects all others.
     */
    public void selectChildByIndex(int index)
    {
        if (index < 0 || index >= children.size()) return;

        // Deselect all children
        for (int i = 0; i < children.size(); i++)
        {
            updateSelectionState(i, false);
        }

        // Select the target child
        updateSelectionState(index, true);
        selectedIndex = index;
        scrollChildToView(index);
    }

    private void scrollChildToView(int index)
    {
        final int paddingTop = 8, paddingBottom = 8;

        if (index < 0 || index >= children.size()) return;

        // compute child top in content space; must match the layout origin used in layoutChildren
        int childTop = (int) (outlineThickness + margin);

        for (int i = 0; i < index; i++)
        {
            AbstractWidget w = children.get(i).widget;
            childTop += w.getHeight() + spacing;
        }

        AbstractWidget child = children.get(index).widget;
        int childBottom = childTop + child.getHeight();

        // viewport in content space
        int viewTop = (int) scrollAmount + paddingTop;
        int viewBottom = (int) scrollAmount + height - paddingBottom;

        // scroll moveUp
        if (childTop < viewTop)
        {
            setScrollAmount(childTop - paddingTop);
        }
        // scroll down
        else if (childBottom > viewBottom)
        {
            setScrollAmount(childBottom - height + paddingBottom);
        }
    }

    private void validateSelectedIndex()
    {
        if (selectedIndex < 0) selectedIndex = children.size() - 1;

        if (selectedIndex >= children.size()) selectedIndex = 0;
    }


    /* Getters And Setters */

    public void setShowScrollerAlways(boolean showScrollerAlways)
    {
        this.showScrollerAlways = showScrollerAlways;
    }

    public void setOnFocusCallback(Consumer<Boolean> onFocus)
    {
        this.onFocus = onFocus;
    }

    private record WidgetEntry(AbstractWidget widget, int id)
    {
        @Override
        public boolean equals(Object obj)
        {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            WidgetEntry other = (WidgetEntry) obj;
            return this.id == other.id;
        }
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput narration)
    {
    }
}