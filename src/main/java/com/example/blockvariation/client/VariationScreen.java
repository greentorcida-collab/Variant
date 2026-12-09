package com.example.blockvariation.client;

import net.minecraft.block.Block;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class VariationScreen extends Screen {
    private final Screen parent;
    private ButtonWidget toggleBtn, block1Btn, block2Btn, modeBtn;
    private ChanceSlider slider;
    private int left, top;

    public VariationScreen(Screen parent) {
        super(new TranslatableText("gui.blockvariation.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        VariationConfig c = VariationConfig.get();
        left = width / 2 - 100;
        top = height / 2 - 84;

        toggleBtn = addDrawableChild(new ButtonWidget(left, top, 200, 20, LiteralText.EMPTY, b -> {
            c.enabled = !c.enabled;
            refresh();
        }));

        block1Btn = addDrawableChild(new ButtonWidget(left + 22, top + 28, 120, 20, LiteralText.EMPTY,
                b -> client.setScreen(new BlockPickerScreen(this, blk -> c.block1 = idOf(blk)))));
        addDrawableChild(new ButtonWidget(left + 146, top + 28, 54, 20,
                new TranslatableText("gui.blockvariation.from_hand"), b -> fromHand(true)));

        block2Btn = addDrawableChild(new ButtonWidget(left + 22, top + 56, 120, 20, LiteralText.EMPTY,
                b -> client.setScreen(new BlockPickerScreen(this, blk -> c.block2 = idOf(blk)))));
        addDrawableChild(new ButtonWidget(left + 146, top + 56, 54, 20,
                new TranslatableText("gui.blockvariation.from_hand"), b -> fromHand(false)));

        modeBtn = addDrawableChild(new ButtonWidget(left, top + 84, 200, 20, LiteralText.EMPTY, b -> {
            c.mode = c.mode == 0 ? 1 : 0;
            refresh();
        }));

        slider = addDrawableChild(new ChanceSlider(left, top + 112, 200, 20, c.chance));

        addDrawableChild(new ButtonWidget(left, top + 144, 200, 20,
                new TranslatableText("gui.blockvariation.done"), b -> close()));

        refresh();
    }

    private void refresh() {
        VariationConfig c = VariationConfig.get();
        toggleBtn.setMessage(new TranslatableText(c.enabled ? "gui.blockvariation.on" : "gui.blockvariation.off"));
        block1Btn.setMessage(new TranslatableText("gui.blockvariation.block1", shortName(c.block1)));
        block2Btn.setMessage(new TranslatableText("gui.blockvariation.block2", shortName(c.block2)));
        modeBtn.setMessage(new TranslatableText(c.mode == 0
                ? "gui.blockvariation.mode.random" : "gui.blockvariation.mode.alternate"));
        slider.active = c.mode == 0;
    }

    private String shortName(String id) {
        Identifier i = Identifier.tryParse(id);
        Block b = i == null ? net.minecraft.block.Blocks.AIR : Registry.BLOCK.get(i);
        return textRenderer.trimToWidth(b.getName().getString(), 70);
    }

    private static String idOf(Block b) {
        return Registry.BLOCK.getId(b).toString();
    }

    private static ItemStack stackOf(String id) {
        Identifier i = Identifier.tryParse(id);
        return i == null ? ItemStack.EMPTY : new ItemStack(Registry.BLOCK.get(i).asItem());
    }

    private void fromHand(boolean first) {
        if (client == null || client.player == null) return;
        ItemStack st = client.player.getMainHandStack();
        if (st.getItem() instanceof BlockItem bi) {
            VariationConfig c = VariationConfig.get();
            if (first) c.block1 = idOf(bi.getBlock());
            else c.block2 = idOf(bi.getBlock());
            refresh();
        }
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float delta) {
        renderBackground(m);
        drawCenteredText(m, textRenderer, title, width / 2, top - 22, 0xFFFFFF);
        super.render(m, mouseX, mouseY, delta);

        VariationConfig c = VariationConfig.get();
        itemRenderer.renderInGui(stackOf(c.block1), left + 2, top + 30);
        itemRenderer.renderInGui(stackOf(c.block2), left + 2, top + 58);

        drawCenteredText(m, textRenderer, new TranslatableText("gui.blockvariation.hint1"), width / 2, top + 172, 0xAAAAAA);
        drawCenteredText(m, textRenderer, new TranslatableText("gui.blockvariation.hint2"), width / 2, top + 184, 0xAAAAAA);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (BlockVariationClient.openMenuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        VariationConfig.save();
        ClientNetworking.sendSettings();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class ChanceSlider extends SliderWidget {
        ChanceSlider(int x, int y, int w, int h, int percent) {
            super(x, y, w, h, LiteralText.EMPTY, percent / 100.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(new TranslatableText("gui.blockvariation.chance", (int) Math.round(value * 100)));
        }

        @Override
        protected void applyValue() {
            VariationConfig.get().chance = (int) Math.round(value * 100);
        }
    }
}
