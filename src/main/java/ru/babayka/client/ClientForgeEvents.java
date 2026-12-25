package ru.babayka.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.babayka.BabaykaMod;
import ru.babayka.world.BabaykaDimension;

@Mod.EventBusSubscriber(modid = BabaykaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    @SubscribeEvent
    public static void replaceTitleScreen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof TitleScreen && !(event.getNewScreen() instanceof BabaykaTitleScreen)) {
            event.setNewScreen(new BabaykaTitleScreen());
        }
    }

    @SubscribeEvent
    public static void renderTimer(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null
                || !minecraft.level.dimension().equals(BabaykaDimension.NIGHTMARE)) return;
        int seconds = ClientTimer.getRemainingSeconds();
        if (seconds <= 0) return;
        GuiGraphics g = event.getGuiGraphics();
        String time = String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
        int x = minecraft.getWindow().getGuiScaledWidth() - 112;
        g.fill(x - 8, 8, x + 96, 38, 0xA808171D);
        g.renderOutline(x - 8, 8, 104, 30, seconds <= 60 ? 0xFFFF4141 : 0xFF55DCE7);
        g.drawString(minecraft.font, "ВЫХОД", x, 12, 0xFFBFEFF1, false);
        g.drawString(minecraft.font, time, x + 45, 12, seconds <= 60 ? 0xFFFF5555 : 0xFFFFFFFF, false);
    }

    @SubscribeEvent
    public static void denseFog(ViewportEvent.RenderFog event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.level.dimension().equals(BabaykaDimension.NIGHTMARE)) {
            event.setNearPlaneDistance(0.0F);
            event.setFarPlaneDistance(26.0F);
            event.setCanceled(true);
        }
    }

    private ClientForgeEvents() {}
}
