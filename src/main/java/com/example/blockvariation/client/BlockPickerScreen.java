package com.example.blockvariation.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

/** Layar pemilih blok: kotak pencarian + grid semua blok yang bisa dipegang. */
public class BlockPickerScreen extends Screen {
    private static final int CELL = 20;
    private static final int COLS = 9;
    private static List<Block> ALL;

    private final Screen parent;
    private final Consumer<Block> onPick;
    private TextFieldWidget search;
    private String query = "";
    private List<Block> filtered = new ArrayList<>();
    private int scroll = 0;

    public BlockPickerScreen(Screen parent, Consumer<Block> onPick) {
        super(new TranslatableText("gui.blockvariation.picker.title"));
        this.parent = parent;
        this.onPick = onPick;
    }

    private int gridX() {
        return width / 2 - COLS * CELL / 2;
    }

    private int gridY() {
        return 52;
    }

    private int visibleRows() {
        return Math.max(1, (height - gridY() - 34) / CELL);
    }

    @Override
    protected void init() {
        client.keyboard.setRepeatEvents(true);
        search = new TextFieldWidget(textRenderer, width / 2 - 90, 28, 180, 16,
                new TranslatableText("gui.blockvariation.search"));
        search.setText(query);
        search.setChangedListener(s -> {
            query = s;
            scroll = 0;
            filter();
        });
        addDrawableChild(search);
        setInitialFocus(search);

        addDrawableChild(new ButtonWidget(width / 2 - 50, height - 26, 100, 20,
                new TranslatableText("gui.blockvariation.back"), b -> close()));
        filter();
    }

    private void filter() {
        if (ALL == null) {
            ALL = Registry.BLOCK.stream()
                    .filter(b -> b != Blocks.AIR && b.asItem() instanceof BlockItem)
                    .sorted(Comparator.comparing((Block b) -> b.getName().getString()))
                    .collect(Collectors.toList());
        }
        String q = query.toLowerCase(Locale.ROOT).trim();
        filtered = ALL.stream()
                .filter(b -> q.isEmpty()
                        || b.getName().getString().toLowerCase(Locale.ROOT).contains(q)
                        || Registry.BLOCK.getId(b).getPath().contains(q))
                .collect(Collectors.toList());
    }

    private int maxScroll() {
        int rows = (filtered.size() + COLS - 1) / COLS;
        return Math.max(0, rows - visibleRows());
    }

    @Override
    public void tick() {
        search.tick();
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float delta) {
        renderBackground(m);
        drawCenteredText(m, textRenderer, title, width / 2, 12, 0xFFFFFF);
        super.render(m, mouseX, mouseY, delta);

        int gx = gridX(), gy = gridY();
        Block hovered = null;
        for (int r = 0; r < visibleRows(); r++) {
            for (int col = 0; col < COLS; col++) {
                int idx = (scroll + r) * COLS + col;
                if (idx >= filtered.size()) break;
                int x = gx + col * CELL, y = gy + r * CELL;
                boolean hov = mouseX >= x && mouseX < x + CELL && mouseY >= y && mouseY < y + CELL;
                fill(m, x, y, x + CELL - 1, y + CELL - 1, hov ? 0xAAFFFFFF : 0x66000000);
                Block b = filtered.get(idx);
                itemRenderer.renderInGui(new ItemStack(b.asItem()), x + 2, y + 2);
                if (hov) hovered = b;
            }
        }
        if (hovered != null) {
            renderTooltip(m, hovered.getName(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int gx = gridX(), gy = gridY();
        if (mouseX >= gx && mouseX < gx + COLS * CELL && mouseY >= gy && mouseY < gy + visibleRows() * CELL) {
            int col = (int) ((mouseX - gx) / CELL);
            int row = (int) ((mouseY - gy) / CELL);
            int idx = (scroll + row) * COLS + col;
            if (idx >= 0 && idx < filtered.size()) {
                onPick.accept(filtered.get(idx));
                close();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(amount)));
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        client.keyboard.setRepeatEvents(false);
    }
}
