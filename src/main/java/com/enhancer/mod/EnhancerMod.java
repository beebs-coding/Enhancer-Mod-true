package com.enhancer.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

public class EnhancerMod implements ModInitializer {
    public static final String MOD_ID = "enhancer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item ENHANCER_ITEM = new EnhancerItem(new Item.Settings()
            .maxCount(64));

    @Override
    public void onInitialize() {
        // Register the Enhancer item
        Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "enhancer"), ENHANCER_ITEM);

        // Register the crafting recipe (done via JSON in resources)

        // Register death event to keep enhancers and transfer one to killer
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayerEntity player) {
                handlePlayerDeath(player, damageSource);
            }
        });

        LOGGER.info("Enhancer Mod initialized!");
    }

    private void handlePlayerDeath(ServerPlayerEntity player, DamageSource damageSource) {
        // Count enhancers in the player's inventory
        int enhancerCount = 0;
        PlayerInventory inventory = player.getInventory();

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() == ENHANCER_ITEM) {
                enhancerCount += stack.getCount();
            }
        }

        if (enhancerCount == 0) return;

        // Check if killer is a player
        Entity attacker = damageSource.getAttacker();
        if (attacker instanceof ServerPlayerEntity killer) {
            // Give killer 1 enhancer
            ItemStack killerEnhancer = new ItemStack(ENHANCER_ITEM, 1);
            if (!killer.getInventory().insertStack(killerEnhancer)) {
                killer.dropItem(killerEnhancer, false);
            }
            killer.sendMessage(Text.literal("§5You received an Enhancer from defeating " + player.getName().getString() + "!"), false);
        }

        // Note: Keeping enhancers on death is handled via the keepInventory-style
        // approach in the mixin or via the KeepInventoryMixin
        // We schedule restoring enhancers after respawn via the ALLOW_DEATH event
        // Store count in player persistent data to restore on respawn
        NbtCompound persistentData = player.getCustomData();
        persistentData.putInt("enhancer_keep_count", enhancerCount);
    }

    /**
     * Creates a new Enhancer ItemStack with the correct display name and lore.
     */
    public static ItemStack createEnhancerStack(int count) {
        ItemStack stack = new ItemStack(ENHANCER_ITEM, count);
        return stack;
    }

    public static final int MAX_ENHANCER_ENCHANT_LEVEL = 7;
}
