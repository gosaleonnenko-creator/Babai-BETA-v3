package ru.babayka.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import ru.babayka.registry.ModSounds;

public class BabaykaInfoScreen extends Screen {
    public BabaykaInfoScreen() { super(Component.literal("Измерение Бабайки")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xF0081118);
        g.renderOutline(width / 2 - 260, height / 2 - 170, 520, 340, 0xFF51DCE8);
        g.drawCenteredString(font, "ИЗМЕРЕНИЕ БАБАЙКИ", width / 2, height / 2 - 135, 0xFFBDFBFF);
        g.drawCenteredString(font, "Первое пробуждение после смерти перенесёт тебя сюда.", width / 2, height / 2 - 75, 0xFFE2E9EA);
        g.drawCenteredString(font, "Найди дверь в глубине особняка. У тебя будет ровно 10 минут.", width / 2, height / 2 - 48, 0xFFE2E9EA);
        g.drawCenteredString(font, "С каждым мгновением Бабайка становится быстрее и злее.", width / 2, height / 2 - 21, 0xFFE2E9EA);
        g.drawCenteredString(font, "СЛУШАЙ ШАГИ. НЕ СМОТРИ В ТЕМНОТУ СЛИШКОМ ДОЛГО.", width / 2, height / 2 + 38, 0xFF64E9EF);
        int x = width / 2 - 90, y = height / 2 + 100;
        g.fill(x, y, x + 180, y + 32, 0xD0122A32);
        g.renderOutline(x, y, 180, 32, 0xFF51DCE8);
        g.drawCenteredString(font, "НАЗАД", width / 2, y + 11, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = width / 2 - 90, y = height / 2 + 100;
        if (button == 0 && mouseX >= x && mouseX <= x + 180 && mouseY >= y && mouseY <= y + 32) {
            if (minecraft != null) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.CLICK.get(), 1.0F));
                minecraft.setScreen(new BabaykaTitleScreen());
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(new BabaykaTitleScreen());
    }

    @Override public boolean isPauseScreen() { return false; }
}
