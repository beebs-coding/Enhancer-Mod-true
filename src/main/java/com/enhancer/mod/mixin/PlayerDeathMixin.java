package com.enhancer.mod.mixin;

import com.enhancer.mod.EnhancerMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This mixin prevents Enhancers from being dropped on death.
 * It removes them before the death drop logic runs and stores the count,
 * then the main mod restores them after respawn.
 */
@Mixin(ServerPlayerEntity.class)
public class PlayerDeathMixin {

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void enhancer_onDeath(net.minecraft.entity.damage.DamageSource damageSource, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        PlayerInventory inventory = self.getInventory();

        // Count enhancers
        int totalEnhancers = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() == EnhancerMod.ENHANCER_ITEM) {
                totalEnhancers += stack.getCount();
                inventory.setStack(i, ItemStack.EMPTY);
            }
        }

        if (totalEnhancers > 0) {
            // Store count in persistent data to be restored on respawn
            net.minecraft.nbt.NbtCompound data = self.getCustomData();
            data.putInt("enhancer_pending_restore", totalEnhancers);
        }
    }
}
