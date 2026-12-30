package com.drypted.quicksearch.client.ui.components;

import com.drypted.quicksearch.client.core.blueprints.ItemsResultData;
import com.drypted.quicksearch.client.core.blueprints.ui.common.Color;
import com.drypted.quicksearch.client.core.blueprints.ui.common.MouseButtonClick;
import com.drypted.quicksearch.client.core.blueprints.ui.common.OutlinedSides;
import com.drypted.quicksearch.client.core.blueprints.ui.common.RoundedCorners;
import com.drypted.quicksearch.client.ui.renderer.RenderCommon;
import com.drypted.quicksearch.client.ui.styling.Styles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class HotbarSlotWidget extends AbstractWidget
{
    private final int hotbarIndex;
    private final String hotbarKey;
    private final int iconPadding;
    private final RoundedCorners roundedCorners;
    private final float outlineThickness;
    private final float hotbarKeyTextScale;
    private final Color backgroundColor;
    private final Color textColor;
    private final Color outlineColor;
    private final Color focusedColor;
    private final Color highlightedColor;
    private final Color clickedColor;

    private Consumer<MouseButtonClick> onClickStartCallback = (m) -> { };

    private ItemsResultData itemsResultData = ItemsResultData.EMPTY;
    private boolean showBind = false;
    private boolean highlighted = false;

    private boolean pressed = false;

    public HotbarSlotWidget(int hotbarIndex, int x, int y, int width, int height)
    {
        super(x, y, width, height, Component.empty());
        this.hotbarIndex = hotbarIndex;
        this.iconPadding = Styles.Hotbar.ICON_PADDING;
        this.roundedCorners = Styles.Hotbar.ROUNDED;
        this.outlineThickness = Styles.Hotbar.OUTLINE_THICKNESS;
        this.hotbarKeyTextScale = Styles.Hotbar.TEXT_SCALE;
        this.backgroundColor = Styles.Hotbar.SLOT_LABEL_BACKGROUND_COLOR;
        this.textColor = Styles.Hotbar.SLOT_LABEL_TEXT_COLOR;
        this.outlineColor = Styles.Hotbar.SLOT_LABEL_OUTLINE_COLOR;
        this.focusedColor = Styles.Hotbar.SLOT_FOCUSED_COLOR;
        this.highlightedColor = Styles.Hotbar.SLOT_HIGHLIGHTED_COLOR;
        this.clickedColor = Styles.Hotbar.SLOT_PRESSED_COLOR;

        this.hotbarKey = Minecraft.getInstance().options.keyHotbarSlots[hotbarIndex].getTranslatedKeyMessage()
                                                                                    .getString()
                                                                                    .toUpperCase();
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
        RenderCommon.drawRectangle(
                guiGraphics,
                this.getX(),
                this.getY(),
                this.getX() + this.getWidth(),
                this.getY() + this.getHeight(),
                this.roundedCorners,
                this.outlineThickness,
                true,
                this.backgroundColor,
                this.outlineColor
        );

        // show icon if search result data is available
        if (itemsResultData != null && !itemsResultData.isEmpty())
        {
            int iconSize = this.getHeight() - 2 * iconPadding;
            RenderCommon.drawScaledItemSize(
                    guiGraphics,
                    itemsResultData.getIcon(),
                    this.getX() + iconPadding,
                    this.getY() + iconPadding,
                    iconSize
            );
        }

        // show hotbar keybind if focused
        if (this.shouldShowBind())
        {
            final int padding = 4;

            RenderCommon.drawLabelWithScale(
                    guiGraphics,
                    hotbarKey,
                    hotbarKeyTextScale,
                    this.getX() + padding,
                    this.getY() - this.getWidth() + (padding * 2),
                    (this.getX() + this.getWidth()) - padding,
                    this.getY(),
                    RoundedCorners.fromVerticalSides(true, false),
                    this.outlineThickness,
                    OutlinedSides.from(true, true, true, false),
                    this.pressed ? this.clickedColor : this.highlighted ? highlightedColor : focusedColor,
                    this.outlineColor,
                    this.textColor
            );
        }
    }

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick)
    {
        if (isMouseOver(event.x(), event.y()))
        {
            if (onClickStartCallback != null)
            {
                onClickStartCallback.accept(MouseButtonClick.from(event));
            }
            super.mouseClicked(event, doubleClick);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        if (isMouseOver(mouseX, mouseY))
        {
            if (onClickStartCallback != null)
            {
                onClickStartCallback.accept(MouseButtonClick.from(mouseX, mouseY, button));
            }
            super.mouseClicked(mouseX, mouseY, button);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    *///?}

    /* Getters and Setters */

    public ItemsResultData getSearchResultData() { return itemsResultData; }

    public void setSearchResultData(ItemsResultData itemsResultData)
    {
        this.itemsResultData = itemsResultData;
    }

    public void setOnClickStart(Consumer<MouseButtonClick> action) { this.onClickStartCallback = action; }

    public boolean shouldShowBind() { return showBind; }

    public void setShowBind(boolean showBind)
    {
        this.showBind = showBind;
    }

    public boolean isPressed() { return pressed; }

    public void setPressed(boolean pressed)
    {
        this.pressed = pressed;
    }

    public boolean isHighlighted() { return highlighted; }

    public void setHighlighted(boolean highlighted)
    {
        this.highlighted = highlighted;
    }

    public int getHotbarIndex() { return hotbarIndex; }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput)
    {
    }
}
