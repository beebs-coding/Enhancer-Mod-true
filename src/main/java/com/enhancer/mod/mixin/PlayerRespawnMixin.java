package com.enhancer.mod.mixin;

import com.enhancer.mod.EnhancerMod;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.server.PlayerManager.class)
public class PlayerRespawnMixin {

    @Inject(method = "respawnPlayer", at = @At("RETURN"))
    private void enhancer_onRespawn(ServerPlayerEntity player, boolean alive, net.minecraft.world.TeleportTarget teleportTarget, CallbackInfo ci) {
        NbtCompound data = player.getCustomData();
        if (data.contains("enhancer_pending_restore")) {
            int count = data.getInt("enhancer_pending_restore");
            data.remove("enhancer_pending_restore");

            if (count > 0) {
                // Restore in stacks of 64
                while (count > 0) {
                    int stackSize = Math.min(count, 64);
                    ItemStack restoreStack = new ItemStack(EnhancerMod.ENHANCER_ITEM, stackSize);
                    if (!player.getInventory().insertStack(restoreStack)) {
                        player.dropItem(restoreStack, false);
                    }
                    count -= stackSize;
                }
                player.sendMessage(
                        net.minecraft.text.Text.literal("§5Your Enhancers have been returned to your inventory."),
                        false
                );
            }
        }
    }
}
