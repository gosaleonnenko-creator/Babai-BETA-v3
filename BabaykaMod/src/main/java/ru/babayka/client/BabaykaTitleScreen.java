package ru.babayka.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import ru.babayka.BabaykaMod;
import ru.babayka.registry.ModSounds;

/** Кастомное меню. Фоновый арт пользователя уже содержит логотип и надписи кнопок. */
public class BabaykaTitleScreen extends Screen {
    private static final ResourceLocation BACKGROUND = new ResourceLocation(BabaykaMod.MOD_ID, "textures/gui/title_bg.png");
    private static final int[][] BUTTONS = {
            {87, 287, 442, 338}, {87, 350, 442, 401}, {87, 413, 442, 464},
            {87, 476, 442, 527}, {87, 539, 442, 590}
    };
    private static final int REF_W = 1344, REF_H = 756;
    private int hovered = -1;
    private int lastHovered = -1;
    private float scale;
    private float bgX, bgY;

    public BabaykaTitleScreen() { super(Component.literal("БАБАЙКА")); }

    @Override
    protected void init() {
        super.init();
        // Низкий фоновый гул — короткая атмосферная заставка меню.
        playUi(ModSounds.AMBIENT.get(), 0.28F, 0.82F);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Небольшой overscan закрывает края при параллаксе; масштаб один и тот же
        // для картинки и координат клика, поэтому хитбоксы совпадают с кнопками.
        this.scale = Math.max(this.width / (float)REF_W, this.height / (float)REF_H)
                + 24.0F / Math.min(REF_W, REF_H);
        float drawW = REF_W * scale;
        float drawH = REF_H * scale;
        float parallaxX = (this.width / 2.0F - mouseX) / Math.max(1.0F, this.width) * 18.0F;
        float parallaxY = (this.height / 2.0F - mouseY) / Math.max(1.0F, this.height) * 12.0F;
        this.bgX = (this.width - drawW) / 2.0F + parallaxX;
        this.bgY = (this.height - drawH) / 2.0F + parallaxY;
        graphics.blit(BACKGROUND, (int)bgX, (int)bgY, (int)drawW, (int)drawH,
                0, 0, REF_W, REF_H, REF_W, REF_H);

        // Тонкие скан-линии и короткий редкий глитч поверх фоновой панорамы.
        long now = System.currentTimeMillis();
        for (int i = 0; i < 4; i++) {
            int lineY = (int)((now / 19L + i * 173L) % Math.max(1, this.height));
            graphics.fill(0, lineY, this.width, lineY + 1, 0x1838C9D4);
        }
        if (now % 4200L < 58L) {
            int glitchY = (int)((now / 7L) % Math.max(1, this.height - 4));
            graphics.fill(0, glitchY, this.width, glitchY + 3, 0x3526D5E2);
            graphics.fill(this.width / 3, glitchY + 1, this.width / 3 * 2, glitchY + 3, 0x28F0F5F5);
        }

        this.hovered = findHovered(mouseX, mouseY);
        if (hovered >= 0) {
            int[] b = BUTTONS[hovered];
            int x1 = px(b[0]), y1 = py(b[1]), x2 = px(b[2]), y2 = py(b[3]);
            graphics.fill(x1, y1, x2, y2, 0x263ADFEA);
            graphics.renderOutline(x1, y1, x2 - x1, y2 - y1, 0xFF72F7FF);
        }
        if (hovered != lastHovered && hovered >= 0) {
            playUi(ModSounds.HOVER.get(), 0.55F, 1.0F);
        }
        lastHovered = hovered;
    }

    private int px(int referenceX) { return Math.round(bgX + referenceX * scale); }
    private int py(int referenceY) { return Math.round(bgY + referenceY * scale); }

    private int findHovered(double mouseX, double mouseY) {
        if (scale <= 0.0F || Float.isNaN(scale) || Float.isInfinite(scale)) return -1;
        double x = (mouseX - bgX) / scale;
        double y = (mouseY - bgY) / scale;
        for (int i = 0; i < BUTTONS.length; i++) {
            int[] b = BUTTONS[i];
            if (x >= b[0] && x <= b[2] && y >= b[1] && y <= b[3]) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int selected = findHovered(mouseX, mouseY);
        if (selected < 0) return super.mouseClicked(mouseX, mouseY, button);
        if (this.minecraft == null) return true;
        playUi(ModSounds.CLICK.get(), 0.75F, 0.95F);
        switch (selected) {
            case 0 -> this.minecraft.setScreen(new SelectWorldScreen(this));
            case 1 -> this.minecraft.setScreen(new JoinMultiplayerScreen(this));
            case 2 -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
            case 3 -> this.minecraft.setScreen(new BabaykaInfoScreen());
            case 4 -> this.minecraft.stop();
            default -> { }
        }
        return true;
    }

    private void playUi(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (this.minecraft != null) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, volume, pitch));
    }

    @Override public boolean isPauseScreen() { return false; }
}
