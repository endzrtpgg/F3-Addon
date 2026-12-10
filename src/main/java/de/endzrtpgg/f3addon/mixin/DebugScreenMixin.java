package de.endzrtpgg.f3addon.mixin;

import de.endzrtpgg.f3addon.F3AddonClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void f3addon$renderMinimalOverlay(GuiGraphics graphics, CallbackInfo ci) {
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
        y += 12;
        graphics.drawString(client.font, "Facing: " + facing, 4, y, 0xFFFFFFFF, true);
        y += 12;

        HitResult hit = client.hitResult;
        if (F3AddonClient.showEntities && client.level != null) {
            String entityStats = client.levelRenderer.getEntityStatistics();
            if (entityStats != null) {
                java.util.regex.Matcher counts = java.util.regex.Pattern
                        .compile("(\\d+\\s*/\\s*\\d+)")
                        .matcher(entityStats);
                if (counts.find()) {
                    graphics.drawString(client.font, "Entitys: " + counts.group(1).replace(" ", ""),
                            4, y, 0xFFFFFFFF, true);
                    y += 12;
                }
            }
        }

        if (F3AddonClient.showLookingAtBlock && hit instanceof BlockHitResult blockHit
                && client.level != null && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = client.level.getBlockState(pos);
            String blockName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            blockName = Character.toUpperCase(blockName.charAt(0)) + blockName.substring(1);
            graphics.drawString(client.font, "Block: " + blockName, 4, y, 0xFFFFFFFF, true);
            y += 12;
            graphics.drawString(client.font, "Block cords: " + pos.getX() + " " + pos.getY() + " " + pos.getZ(),
                    4, y, 0xFFFFFFFF, true);
        }

        // Keep vanilla's F3 + 1 profiler pie chart available with its normal navigation keys.
        if (F3AddonClient.showPieChart && overlay.showProfilerChart()) {
            overlay.getProfilerPieChart().render(graphics);
        }
    }
}
