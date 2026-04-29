package com.enhancer.mod.mixin;

import com.enhancer.mod.EnhancerMod;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin extends ForgingScreenHandler {

    public AnvilScreenHandlerMixin(ScreenHandlerType<?> type, int syncId, PlayerInventory playerInventory, ScreenHandlerContext context) {
        super(type, syncId, playerInventory, context);
    }

    @Inject(method = "updateResult", at = @At("TAIL"))
    private void enhancer_updateResult(CallbackInfo ci) {
        AnvilScreenHandler self = (AnvilScreenHandler) (Object) this;

        ItemStack inputLeft = self.slots.get(0).getStack();
        ItemStack inputRight = self.slots.get(1).getStack();
        ItemStack output = self.slots.get(2).getStack();

        if (inputLeft.isEmpty() || output.isEmpty()) return;

        // Check if the player has an Enhancer in their inventory
        boolean hasEnhancer = false;
        int enhancerSlot = -1;
        int enhancerCount = 0;

        for (int i = 0; i < this.player.getInventory().size(); i++) {
            ItemStack invStack = this.player.getInventory().getStack(i);
            if (invStack.getItem() == EnhancerMod.ENHANCER_ITEM) {
                hasEnhancer = true;
                enhancerSlot = i;
                enhancerCount = invStack.getCount();
                break;
            }
        }

        if (!hasEnhancer) return;

        // Check if the right slot has an enchanted book or enchanted item
        // and if combining would exceed normal max level
        Map<RegistryEntry<Enchantment>, Integer> leftEnchants = EnchantmentHelper.getEnchantments(inputLeft).getEnchantments();
        Map<RegistryEntry<Enchantment>, Integer> rightEnchants = EnchantmentHelper.getEnchantments(inputRight).getEnchantments();

        if (rightEnchants.isEmpty()) return;

        // Build enhanced enchantment map
        Map<RegistryEntry<Enchantment>, Integer> resultEnchants = new HashMap<>(leftEnchants);
        boolean didEnhance = false;

        for (Map.Entry<RegistryEntry<Enchantment>, Integer> entry : rightEnchants.entrySet()) {
            RegistryEntry<Enchantment> enchantment = entry.getKey();
            int rightLevel = entry.getValue();
            int leftLevel = resultEnchants.getOrDefault(enchantment, 0);
            int normalMax = enchantment.value().getMaxLevel();

            int newLevel;
            if (leftLevel == rightLevel) {
                newLevel = leftLevel + 1;
            } else {
                newLevel = Math.max(leftLevel, rightLevel);
            }

            // Cap at our enhanced maximum of 7
            newLevel = Math.min(newLevel, EnhancerMod.MAX_ENHANCER_ENCHANT_LEVEL);

            // Only mark as enhanced if we're going above the normal max
            if (newLevel > normalMax) {
                didEnhance = true;
            }

            resultEnchants.put(enchantment, newLevel);
        }

        if (!didEnhance) return;

        // Apply enhanced enchantments to output
        ItemStack enhancedOutput = output.copy();

        // Build new enchantment component
        net.minecraft.component.type.ItemEnchantmentsComponent.Builder builder =
                new net.minecraft.component.type.ItemEnchantmentsComponent.Builder(
                        EnchantmentHelper.getEnchantments(enhancedOutput));

        for (Map.Entry<RegistryEntry<Enchantment>, Integer> entry : resultEnchants.entrySet()) {
            builder.set(entry.getKey(), entry.getValue());
        }

        EnchantmentHelper.set(enhancedOutput, builder.build());
        self.slots.get(2).setStack(enhancedOutput);

        // Notify player
        if (!this.player.getWorld().isClient()) {
            this.player.sendMessage(
                    Text.literal("§5✦ Enhancer active! Enchantments boosted beyond max level!"),
                    true
            );
        }
    }

    @Shadow
    protected net.minecraft.entity.player.PlayerEntity player;
}
