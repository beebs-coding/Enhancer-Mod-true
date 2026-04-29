package com.enhancer.mod;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class EnhancerItem extends Item {

    public EnhancerItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient()) {
            // Open the enhancer GUI - handled by the EnhancerScreenHandler
            user.sendMessage(Text.literal("§5Place an item in an anvil to use Enhancers for level 7 enchantments!"), true);
        }

        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§dEnchant items beyond their maximum level"));
        tooltip.add(Text.literal("§7Max enchant level: §5VII"));
        tooltip.add(Text.literal("§7Kept on death • Killer receives one"));
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }
}
