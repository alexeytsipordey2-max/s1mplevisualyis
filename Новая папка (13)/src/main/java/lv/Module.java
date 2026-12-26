package lv;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Module {
    public static final int[] COLORS = {0x7FD4FF, 0xB58CFF, 0xFF7AB6, 0x7CFFB2, 0xFFD166, 0xFF5C5C, 0xFFFFFF};
    public static final List<Module> ALL = new ArrayList<>();

    public final String id, name;
    public final boolean hud;
    public boolean on;
    public float scale = 1f;
    public int color = 0;

    private Module(String id, String name, boolean hud, boolean on) {
        this.id = id; this.name = name; this.hud = hud; this.on = on;
        ALL.add(this);
    }

    public int rgb() { return COLORS[Math.floorMod(color, COLORS.length)]; }

    public static final Module
            WATERMARK = new Module("watermark", "Watermark", true, true),
            INFO = new Module("info", "Инфо ХУД", true, true),
            TARGETHUD = new Module("targethud", "Таргет ХУД", true, true),
            ARMOR = new Module("armor", "Armor Status", true, true),
            POTIONS = new Module("potions", "Potions", true, true),
            SKULL = new Module("skull", "ESP Череп", false, true),
            SOULS = new Module("souls", "ESP Души", false, false),
            RING = new Module("ring", "ESP Кольцо", false, false),
            RHOMB = new Module("rhomb", "ESP Ромб", false, false),
            ROUND = new Module("round", "ESP Круглый ромб", false, false);

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("s1mplevisual.properties"); }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) { p.load(in); } catch (IOException e) { return; }
        for (Module m : ALL) {
            String v = p.getProperty(m.id);
            if (v == null) continue;
            try {
                String[] s = v.split(",");
                m.on = Boolean.parseBoolean(s[0]);
                m.scale = Float.parseFloat(s[1]);
                m.color = Integer.parseInt(s[2]);
            } catch (RuntimeException ignored) { }
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : ALL) p.setProperty(m.id, m.on + "," + m.scale + "," + m.color);
        try (OutputStream out = Files.newOutputStream(file())) { p.store(out, null); } catch (IOException ignored) { }
    }
}
