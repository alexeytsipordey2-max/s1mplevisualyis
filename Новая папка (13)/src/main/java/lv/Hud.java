package lv;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Hud {
    private static float hpShown = 1f;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static void begin(DrawContext c, int x, int y, float s) {
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(x, y);
        c.getMatrices().scale(s, s);
    }

    public static void render(DrawContext c, MinecraftClient mc) {
        var f = mc.textRenderer;
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();

        Module m = Module.WATERMARK;
        if (m.on) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (e != null) ping = e.getLatency();
            }
            String title = "✦ s1mplevisual";
            String info = "  |  " + mc.getCurrentFps() + " fps  |  " + ping + " ms  |  "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            int tw = f.getWidth(title);
            begin(c, 6, 6, m.scale);
            Glass.panel(c, 0, 0, tw + f.getWidth(info) + 16, 19, 8, m.rgb());
            Glass.gradientText(c, f, title, 8, 6, m.rgb());
            c.drawText(f, info, 8 + tw, 6, 0xFFD0D4E0, false);
            c.getMatrices().popMatrix();
        }

        m = Module.INFO;
        if (m.on) {
            String a = String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            double dx = mc.player.getX() - mc.player.lastX, dz = mc.player.getZ() - mc.player.lastZ;
            String b = String.format("Скорость %.1f б/с", Math.sqrt(dx * dx + dz * dz) * 20);
            begin(c, 6, sh - (int) (34 * m.scale), m.scale);
            Glass.panel(c, 0, 0, Math.max(f.getWidth(a), f.getWidth(b)) + 14, 28, 7, m.rgb());
            c.drawText(f, a, 7, 5, 0xFFFFFFFF, true);
            c.drawText(f, b, 7, 16, 0xFF000000 | m.rgb(), true);
            c.getMatrices().popMatrix();
        }

        m = Module.ARMOR;
        if (m.on) {
            begin(c, sw / 2 + 98, sh - (int) (24 * m.scale), m.scale);
            Glass.panel(c, 0, 0, 80, 22, 7, m.rgb());
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.player.getEquippedStack(SLOTS[i]);
                c.drawItem(s, 4 + i * 18, 3);
                c.drawStackOverlay(f, s, 4 + i * 18, 3);
            }
            c.getMatrices().popMatrix();
        }

        m = Module.POTIONS;
        if (m.on && !mc.player.getStatusEffects().isEmpty()) {
            begin(c, 6, 32, m.scale);
            Glass.panel(c, 0, 0, 130, 8 + mc.player.getStatusEffects().size() * 11, 7, m.rgb());
            int y = 5;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                String name = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1);
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                c.drawText(f, f.trimToWidth(name, 90), 7, y, 0xFFFFFFFF, true);
                c.drawText(f, time, 123 - f.getWidth(time), y, 0xFF000000 | m.rgb(), true);
                y += 11;
            }
            c.getMatrices().popMatrix();
        }

        m = Module.TARGETHUD;
        LivingEntity t = Main.target;
        if (m.on && t != null) {
            float k = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            hpShown += (k - hpShown) * 0.1f;
            begin(c, sw / 2 + 20, sh / 2 + 20, m.scale);
            Glass.panel(c, 0, 0, 130, 38, 9, m.rgb());
            c.drawText(f, f.trimToWidth(t.getName().getString(), 114), 8, 7, 0xFFFFFFFF, true);
            c.drawText(f, String.format("%.1f HP", t.getHealth()), 8, 18, 0xFFD0D4E0, false);
            Glass.rect(c, 8, 29, 114, 4, 2, 0x60000000);
            Glass.rect(c, 8, 29, Math.max(4, (int) (114 * hpShown)), 4, 2, 0xFF000000 | m.rgb());
            c.getMatrices().popMatrix();
        }
    }
}
