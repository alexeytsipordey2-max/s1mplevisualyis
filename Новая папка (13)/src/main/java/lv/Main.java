package lv;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Main implements ClientModInitializer {
    public static LivingEntity target;
    private static long seen;

    @Override
    public void onInitializeClient() {
        Module.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "s1mplevisual меню", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("s1mplevisual", "main"))));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity l) select(l);
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            if (mc.targetedEntity instanceof LivingEntity l) select(l);
            if (target != null && (mc.world == null || target.getEntityWorld() != mc.world || !target.isAlive()
                    || target.isInvisible() || System.currentTimeMillis() - seen > 4000)) target = null;
        });
        HudElementRegistry.addLast(Identifier.of("s1mplevisual", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && !mc.options.hudHidden) Hud.render(ctx, mc);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(Esp::render);
    }

    private static void select(LivingEntity l) {
        if (l.isInvisible()) return;
        target = l;
        seen = System.currentTimeMillis();
    }
}
