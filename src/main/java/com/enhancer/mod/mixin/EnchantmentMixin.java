package com.enhancer.mod.mixin;

import com.enhancer.mod.EnhancerMod;
import net.minecraft.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public class EnchantmentMixin {

    /**
     * This mixin is a placeholder. The actual level cap override is handled
     * in the AnvilScreenHandlerMixin when an Enhancer is detected in the player's inventory.
     *
     * Enchantment max level is enforced at the anvil/enchanting table level,
     * so we intercept there instead.
     */
}
