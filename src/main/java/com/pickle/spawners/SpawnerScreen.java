package com.pickle.spawners;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Client-side "N Skeleton Spawners" screen. The number is editable; it is visual only. */
public class SpawnerScreen extends Screen {
    private static final Identifier TEX = Identifier.ofVanilla("textures/gui/container/generic_54.png");
    private static final int W = 176, H = 222, ROWS = 6;

    private int count;
    private int left, top;
    private TextFieldWidget field;

    public SpawnerScreen(int count) {
        super(Text.literal("Skeleton Spawners"));
        this.count = count;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        field = new TextFieldWidget(textRenderer, left + 8, top + 6, 28, 10, Text.empty());
        field.setDrawsBackground(false);
        field.setMaxLength(4);
        field.setEditableColor(0xFFFFFF);
        field.setTextPredicate(s -> s.matches("\\d{0,4}"));
        field.setText(String.valueOf(count));
        field.setChangedListener(s -> {
            try { count = s.isEmpty() ? 0 : Integer.parseInt(s); } catch (NumberFormatException e) { count = 0; }
        });
        addDrawableChild(field);
        setInitialFocus(field);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEX, left, top, 0, 0, W, ROWS * 18 + 17, 256, 256);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEX, left, top + ROWS * 18 + 17, 0, 126, W, 96, 256, 256);

        // Title text after the editable number
        int tx = left + 8 + 4 + textRenderer.getWidth(field.getText().isEmpty() ? "0" : field.getText());
        ctx.drawText(textRenderer, "Skeleton Spawners", Math.max(tx, left + 8 + 28 + 2) - 2 , top + 6, 0x404040, false);

        // Spawner items (rendered with the pickle -> spawner model)
        int shown = Math.min(count, ROWS * 9);
        for (int i = 0; i < shown; i++) {
            ctx.drawItem(new ItemStack(Items.SEA_PICKLE), left + 8 + (i % 9) * 18, top + 18 + (i / 9) * 18);
        }

        // Player inventory
        ctx.drawText(textRenderer, "Inventory", left + 8, top + H - 94, 0x404040, false);
        if (client != null && client.player != null) {
            var inv = client.player.getInventory();
            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 9; c++)
                    drawStack(ctx, inv.getStack(9 + r * 9 + c), left + 8 + c * 18, top + 139 + r * 18);
            for (int c = 0; c < 9; c++)
                drawStack(ctx, inv.getStack(c), left + 8 + c * 18, top + 197);
        }
    }

    private void drawStack(DrawContext ctx, ItemStack s, int x, int y) {
        if (s.isEmpty()) return;
        ctx.drawItem(s, x, y);
        ctx.drawStackOverlay(textRenderer, s, x, y);
    }

    @Override
    public boolean shouldPause() { return false; }
}
