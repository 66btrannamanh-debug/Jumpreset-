package com.example.jumpreset;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class JumpResetClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean enabled = true;

    /** hurtTime của tick trước, dùng để phát hiện đúng thời điểm vừa bị đánh. */
    private int lastHurtTime = 0;
    /** true nếu mod đang giữ phím nhảy ở tick này (để nhả ra tick sau). */
    private boolean holdingJump = false;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jumpreset.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        // Nhả phím nhảy nếu tick trước mod đã nhấn
        if (holdingJump) {
            holdingJump = false;
            // Chỉ nhả nếu người chơi không thật sự đang giữ phím
            if (client.currentScreen == null && client.getWindow() != null) {
                client.options.jumpKey.setPressed(
                        InputUtil.isKeyPressed(client.getWindow(), client.options.jumpKey.getDefaultKey().getCode()));
            } else {
                client.options.jumpKey.setPressed(false);
            }
        }

        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (client.player != null) {
                client.player.sendMessage(
                        Text.literal("Jump Reset: " + (enabled ? "BẬT" : "TẮT")), true);
            }
        }

        PlayerEntity player = client.player;
        if (player == null || client.currentScreen != null) {
            lastHurtTime = 0;
            return;
        }

        int hurt = client.player.hurtTime;
        boolean justHurt = hurt > 0 && hurt > lastHurtTime;
        lastHurtTime = hurt;

        if (!enabled || !justHurt) return;
        if (!player.isOnGround() || player.isTouchingWater() || player.isInLava()
                || player.isClimbing() || player.hasVehicle()) return;

        // Chỉ phản ứng khi kẻ tấn công gần nhất là người chơi khác
        LivingEntity attacker = player.getAttacker();
        if (!(attacker instanceof PlayerEntity) || attacker == player) return;

        // Chỉ nhảy khi đối phương đang cầm kiếm hoặc rìu
        ItemStack weapon = attacker.getMainHandStack();
        if (!weapon.isIn(ItemTags.SWORDS) && !weapon.isIn(ItemTags.AXES)) return;

        client.options.jumpKey.setPressed(true);
        holdingJump = true;
    }
}
