package com.pickle.spawners;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

/** Client-side "N Skeleton Spawners" panel. The number is editable and remembered per placed block (until you quit the game). */
public class SpawnerScreen extends Screen {
    private static final Map<BlockPos, Integer> COUNTS = new HashMap<>();
    private static final int W = 176, H = 222, ROWS = 6;

    private final BlockPos pos;
    private int count;
    private int left, top;
    private TextFieldWidget field;

    public SpawnerScreen(BlockPos pos, int initial) {
        super(Text.literal("Skeleton Spawners"));
        this.pos = pos;
        this.count = pos != null ? COUNTS.getOrDefault(pos, initial) : initial;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        field = new TextFieldWidget(textRenderer, left + 8, top + 6, 28, 10, Text.empty());
        field.setDrawsBackground(false);
        field.setMaxLength(4);
        field.setEditableColor(0xFF8A8A8A);
        field.setTextPredicate(s -> s.matches("\\d{0,4}"));
        field.setText(String.valueOf(count));
        field.setChangedListener(s -> {
            try { count = s.isEmpty() ? 0 : Integer.parseInt(s); } catch (NumberFormatException e) { count = 0; }
            if (pos != null) COUNTS.put(pos, count);
        });
        addDrawableChild(field);
        setInitialFocus(field);
    }

    private void slot(DrawContext ctx, int x, int y) {
        ctx.fill(x, y, x + 18, y + 18, 0xFF2B2B2B);
        ctx.fill(x + 1, y + 1, x + 17, y + 17, 0xFF151515);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        super.renderBackground(ctx, mx, my, delta);

        // Dark panel
        ctx.fill(left - 3, top - 3, left + W + 3, top + H + 3, 0xFF0B0B0B);
        ctx.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF242424);
        ctx.fill(left, top, left + W, top + H, 0xFF1A1A1A);

        // Title text after the editable number
        String num = field.getText().isEmpty() ? "0" : field.getText();
        ctx.drawText(textRenderer, "Skeleton Spawners", left + 8 + textRenderer.getWidth(num) + 4, top + 6, 0xFF8A8A8A, false);

        // Grid: empty, with three items in the bottom row (like the server panel)
        ItemStack[] bottom = { new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.SKELETON_SKULL), new ItemStack(Items.SPAWNER) };
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < 9; c++) {
                int x = left + 7 + c * 18, y = top + 17 + r * 18;
                slot(ctx, x, y);
                if (r == ROWS - 1 && c >= 3 && c <= 5) ctx.drawItem(bottom[c - 3], x + 1, y + 1);
            }

        // Player inventory
        ctx.drawText(textRenderer, "Inventory", left + 8, top + H - 94, 0xFFFFFFFF, false);
        var inv = client != null && client.player != null ? client.player.getInventory() : null;
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) {
                int x = left + 7 + c * 18, y = top + 138 + r * 18;
                slot(ctx, x, y);
                if (inv != null) drawStack(ctx, inv.getStack(9 + r * 9 + c), x + 1, y + 1);
            }
        for (int c = 0; c < 9; c++) {
            int x = left + 7 + c * 18, y = top + 196;
            slot(ctx, x, y);
            if (inv != null) drawStack(ctx, inv.getStack(c), x + 1, y + 1);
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
