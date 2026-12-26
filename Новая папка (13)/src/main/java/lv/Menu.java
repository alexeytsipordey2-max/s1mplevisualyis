package lv;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class Menu extends Screen {
    private static final String[] CATS = {"☰ Все", "▣ ХУД", "✦ Визуалы"};
    private static int cat = 0;
    private int px, py, pw, ph, cw, scroll;
    private String search = "";
    private Module drag;

    public Menu() { super(Text.literal("s1mplevisual")); }

    private void layout() {
        pw = Math.min(520, width - 16);
        ph = Math.min(300, height - 16);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        cw = (pw - 100 - 18) / 3;
    }

    private List<Module> shown() {
        return Module.ALL.stream()
                .filter(m -> cat == 0 || (cat == 1) == m.hud)
                .filter(m -> m.name.toLowerCase().contains(search.toLowerCase()))
                .toList();
    }

    private int cardX(int i) { return px + 100 + (i % 3) * (cw + 6); }
    private int cardY(int i) { return py + 34 + (i / 3) * 70 - scroll; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        applyBlur(c);
        c.fill(0, 0, width, height, 0x40000010);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        var f = textRenderer;
        Glass.panel(c, px, py, pw, ph, 14, 0x7FD4FF);
        Glass.gradientText(c, f, "✦ s1mplevisual", px + 9, py + 11, 0x7FD4FF);
        c.drawText(f, "Категории", px + 10, py + 34, 0xFF8890A4, false);
        for (int i = 0; i < CATS.length; i++) {
            if (i == cat) Glass.rect(c, px + 6, py + 46 + i * 18, 86, 16, 6, 0x40FFFFFF);
            c.drawText(f, CATS[i], px + 12, py + 50 + i * 18, 0xFFFFFFFF, false);
        }
        c.drawText(f, f.trimToWidth(client.getSession().getUsername(), 88), px + 9, py + ph - 14, 0xFFD0D4E0, false);
        Glass.rect(c, px + 100, py + 7, pw - 110, 18, 7, 0x40000000);
        c.drawText(f, search.isEmpty() ? "Поиск модулей..." : search + "_", px + 108, py + 12, 0xFFB0B6C6, false);

        c.enableScissor(px + 96, py + 30, px + pw - 2, py + ph - 4);
        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cardX(i), y = cardY(i);
            Glass.panel(c, x, y, cw, 64, 9, m.on ? m.rgb() : 0xFFFFFF);
            c.drawText(f, f.trimToWidth(m.name, cw - 36), x + 7, y + 8, 0xFFFFFFFF, false);
            Glass.rect(c, x + cw - 27, y + 6, 20, 11, 5, m.on ? 0xFF000000 | m.rgb() : 0x60FFFFFF);
            Glass.rect(c, x + cw - (m.on ? 16 : 26), y + 7, 9, 9, 4, m.on ? 0xFF10141F : 0xFFD0D4E0);
            c.drawText(f, "Масштаб", x + 7, y + 25, 0xFFB0B6C6, false);
            String v = String.format("%.1f", m.scale);
            c.drawText(f, v, x + cw - 7 - f.getWidth(v), y + 25, 0xFFFFFFFF, false);
            int bar = cw - 14, fill = (int) ((m.scale - 0.5f) * bar);
            Glass.rect(c, x + 7, y + 37, bar, 3, 1, 0x50FFFFFF);
            Glass.rect(c, x + 7, y + 37, Math.max(2, fill), 3, 1, 0xFFFFFFFF);
            Glass.rect(c, x + 4 + fill, y + 35, 7, 7, 3, 0xFFFFFFFF);
            c.drawText(f, "Цвет", x + 7, y + 49, 0xFFB0B6C6, false);
            Glass.rect(c, x + cw - 27, y + 48, 20, 10, 4, 0xFF000000 | m.rgb());
        }
        c.disableScissor();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        layout();
        for (int i = 0; i < CATS.length; i++)
            if (mx >= px + 6 && mx < px + 92 && my >= py + 46 + i * 18 && my < py + 62 + i * 18) {
                cat = i; scroll = 0; return true;
            }
        if (my < py + 30 || my > py + ph - 4) return false;
        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cardX(i), y = cardY(i);
            if (mx < x || mx >= x + cw || my < y || my >= y + 64) continue;
            if (my < y + 21) m.on = !m.on;
            else if (my >= y + 32 && my < y + 46) { drag = m; slide(mx, x); }
            else if (my >= y + 46) m.color = (m.color + 1) % Module.COLORS.length;
            return true;
        }
        return false;
    }

    private void slide(double mx, int x) {
        float k = (float) Math.max(0, Math.min(1, (mx - x - 7) / (cw - 14)));
        drag.scale = Math.round((0.5f + k) * 10) / 10f;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (drag != null) slide(click.x(), cardX(shown().indexOf(drag)));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { drag = null; return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        layout();
        int max = Math.max(0, (shown().size() + 2) / 3 * 70 - (ph - 40));
        scroll = (int) Math.max(0, Math.min(max, scroll - v * 20));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) { search += input.asString(); scroll = 0; return true; }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        if (key == 344) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public void removed() { Module.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
