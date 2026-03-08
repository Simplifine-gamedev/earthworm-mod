package com.giantworm.item;

import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class WormPickaxeItem extends Item {

    private static final float BASE_MINING_SPEED = 12.0F; // Faster than iron (6.0)

    public WormPickaxeItem(Settings settings) {
        super(settings.maxDamage(500).component(DataComponentTypes.TOOL, createToolComponent()));
    }

    private static ToolComponent createToolComponent() {
        return new ToolComponent(
            List.of(
                ToolComponent.Rule.ofAlwaysDropping(BlockTags.PICKAXE_MINEABLE, BASE_MINING_SPEED)
            ),
            1.0F,
            1
        );
    }

    @Override
    public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!world.isClient && state.getHardness(world, pos) != 0.0F) {
            stack.damage(1, miner, LivingEntity.getSlotForHand(Hand.MAIN_HAND));
        }
        return true;
    }
}

