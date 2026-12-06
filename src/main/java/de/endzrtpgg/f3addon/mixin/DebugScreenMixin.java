package de.endzrtpgg.f3addon.mixin;

import de.endzrtpgg.f3addon.F3AddonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void f3addon$renderMinimalOverlay(GuiGraphics graphics, CallbackInfo ci) {
        // DebugScreenOverlay.render can be called while the overlay is hidden.
        // Never draw anything unless the player has actually pressed F3.
        DebugScreenOverlay overlay = (DebugScreenOverlay) (Object) this;
        if (!overlay.showDebugScreen() || !F3AddonClient.enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null) {
            ci.cancel();
            return;
        }

        ci.cancel();

        int y = 4;
        if (F3AddonClient.showFps) {
            graphics.drawString(client.font, "FPS: " + client.getFps(), 4, y, 0xFFFFFFFF, true);
            y += 12;
        }

        String coordinates = String.format(
                "Cords: %d %d %d",
                (int) Math.floor(player.getX()),
                (int) Math.floor(player.getY()),
                (int) Math.floor(player.getZ())
        );

        Direction direction = player.getDirection();
        String facing = direction.getName();
        facing = Character.toUpperCase(facing.charAt(0)) + facing.substring(1);

        graphics.drawString(client.font, coordinates, 4, y, 0xFFFFFFFF, true);
        graphics.drawString(client.font, "Facing: " + facing, 4, y + 12, 0xFFFFFFFF, true);
    }
}
