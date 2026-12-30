package com.aiplayer;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

public class GatherSystem {
    private final AiPlayerEntity bot;
    private final Set<BlockPos> skipped = new HashSet<>();
    private BlockPos target;
    private int time;

    GatherSystem(AiPlayerEntity bot) {
        this.bot = bot;
    }

    void tick() {
        craft();
        boolean wantStone = bot.stage == 1 && bot.stone < 5;
        if (target == null || !matches(bot.world.getBlockState(target), wantStone)) {
            target = find(wantStone);
            time = 0;
        }
        if (target == null) {
            explore(wantStone);
            return;
        }
        if (bot.squaredDistanceTo(Vec3d.ofCenter(target)) < 16) {
            bot.swingHand(Hand.MAIN_HAND);
            if (++time >= 8) {
                bot.world.breakBlock(target, false);
                if (wantStone) bot.stone++; else bot.logs++;
                target = null;
            }
        } else {
            bot.getNavigation().startMovingTo(
                target.getX(), target.getY(), target.getZ(), 1.0);
            if (++time > 60) {
                skipped.add(target);
                target = null;
            }
        }
    }

    private void craft() {
        if (bot.stage == 0 && bot.logs >= 4) {
            bot.logs -= 3;
            bot.stage = 1;
            bot.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_PICKAXE));
        } else if (bot.stage == 1 && bot.stone >= 5 && bot.logs >= 1) {
            bot.stone -= 5;
            bot.logs--;
            bot.stage = 2;
            bot.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        }
    }

    private boolean matches(BlockState state, boolean wantStone) {
        return wantStone ? state.isOf(Blocks.STONE) : state.isIn(BlockTags.LOGS);
    }

    private BlockPos find(boolean wantStone) {
        BlockPos origin = bot.getBlockPos();
        BlockPos best = null;
        for (BlockPos pos : BlockPos.iterate(origin.add(-16, -4, -16), origin.add(16, 6, 16))) {
            if (skipped.contains(pos) || !matches(bot.world.getBlockState(pos), wantStone)) continue;
            if (best == null || pos.getSquaredDistance(origin) < best.getSquaredDistance(origin)) {
                best = pos.toImmutable();
            }
        }
        return best;
    }

    private void explore(boolean wantStone) {
        BlockPos below = bot.getBlockPos().down();
        BlockState state = bot.world.getBlockState(below);
        boolean safe = bot.world.getBlockState(below.down()).isOpaque();
        if (wantStone && safe && (state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK))) {
            bot.world.breakBlock(below, false);
        } else if (bot.getNavigation().isIdle()) {
            bot.getNavigation().startMovingTo(
                bot.getX() + bot.getRandom().nextInt(33) - 16, bot.getY(),
                bot.getZ() + bot.getRandom().nextInt(33) - 16, 1.0);
        }
    }
}
