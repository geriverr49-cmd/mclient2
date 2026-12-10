package dev.mclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class MClient implements ClientModInitializer {
    public static boolean fly, bright, sprint, killaura, xray, wasBright;
    
    // Ayarlanabilir Değişkenler
    public static double flySpeed = 0.4;
    public static double flyVertSpeed = 0.4;
    public static float killauraRange = 3.5f;
    public static int killauraCps = 10;
    public static long lastAttackTime = 0;

    public static MinecraftClient minecraft = MinecraftClient.getInstance();
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.mclient"
        ));

        ClientSendMessageEvents.ALLOW_CHAT.register(msg -> {
            if (!msg.startsWith(".")) return true;
            switch (msg.substring(1).trim().toLowerCase()) {
                case "fly" -> { fly = !fly; say("Fly: " + (fly ? "ACIK" : "KAPALI")); }
                case "bright" -> { bright = !bright; say("Bright: " + (bright ? "ACIK" : "KAPALI")); }
                case "sprint" -> { sprint = !sprint; say("Sprint: " + (sprint ? "ACIK" : "KAPALI")); }
                case "killaura" -> { killaura = !killaura; say("KillAura: " + (killaura ? "ACIK" : "KAPALI")); }
                case "xray" -> { xray = !xray; say("Xray: " + (xray ? "ACIK" : "KAPALI")); minecraft.worldRenderer.reload(); }
                default -> say("Komutlar: .fly .bright .sprint .killaura .xray");
            }
            return false;
        });
        ClientTickEvents.END_CLIENT_TICK.register(MClient::tick);
    }

    static void say(String s) {
        if (minecraft.inGameHud != null) {
            minecraft.inGameHud.getChatHud().addMessage(Text.literal("[MClient] " + s));
        }
    }

    static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) {
            mc.setScreen(new MenuScreen());
        }

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        if (fly) {
            Vec3d v = p.getVelocity();
            double y = 0;
            if (mc.options.jumpKey.isPressed()) y = flyVertSpeed;
            else if (mc.options.sneakKey.isPressed()) y = -flyVertSpeed;
            else if (p.age % 40 == 0) y = -0.04;
            
            double x = v.x;
            double z = v.z;
            if (mc.options.forwardKey.isPressed()) {
                x = -Math.sin(Math.toRadians(p.getYaw())) * flySpeed;
                z = Math.cos(Math.toRadians(p.getYaw())) * flySpeed;
            }
            
            p.setVelocity(x, y, z);
        }

        if (bright) {
            StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 300) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600, 0, false, false, false));
            }
            wasBright = true;
        } else if (wasBright) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            wasBright = false;
        }

        if (sprint && mc.options.forwardKey.isPressed() && !p.horizontalCollision && !p.isSneaking()) {
            p.setSprinting(true);
        }

        if (killaura) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastAttackTime >= (1000 / killauraCps)) {
                for (net.minecraft.entity.Entity entity : mc.world.getEntities()) {
                    if (entity instanceof LivingEntity && entity != p && p.distanceTo(entity) <= killauraRange) {
                        mc.interactionManager.attackEntity(p, entity);
                        p.swingHand(Hand.MAIN_HAND);
                        lastAttackTime = currentTime;
                        break;
                    }
                }
            }
        }
    }
}
