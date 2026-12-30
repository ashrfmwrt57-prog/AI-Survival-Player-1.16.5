package com.aiplayer;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.Hand;

import java.util.List;

public class CombatSystem {
    private final AiPlayerEntity bot;

    CombatSystem(AiPlayerEntity bot) {
        this.bot = bot;
    }

    boolean tick() {
        List<HostileEntity> monsters = bot.world.getEntitiesByClass(
            HostileEntity.class, bot.getBoundingBox().expand(10),
            m -> m.isAlive() && bot.canSee(m));
        if (!monsters.isEmpty()) {
            HostileEntity m = monsters.get(0);
            m.setTarget(bot);
            if (m instanceof CreeperEntity || bot.getHealth() < 7) {
                bot.getNavigation().startMovingTo(
                    bot.getX() * 2 - m.getX(), bot.getY(),
                    bot.getZ() * 2 - m.getZ(), 1.35);
            } else {
                attack(m);
            }
            return true;
        }
        if (bot.food >= 3) return false;
        List<AnimalEntity> animals = bot.world.getEntitiesByClass(
            AnimalEntity.class, bot.getBoundingBox().expand(12),
            a -> a.isAlive() && !a.isBaby() && (a instanceof CowEntity
                || a instanceof PigEntity || a instanceof ChickenEntity));
        if (animals.isEmpty()) return false;
        AnimalEntity animal = animals.get(0);
        attack(animal);
        if (!animal.isAlive()) bot.food += 2;
        return true;
    }

    private void attack(LivingEntity enemy) {
        bot.getLookControl().lookAt(enemy, 30, 30);
        if (bot.squaredDistanceTo(enemy) > 5) {
            bot.getNavigation().startMovingTo(enemy, 1.2);
        } else if (bot.age % 15 == 0) {
            bot.swingHand(Hand.MAIN_HAND);
            bot.tryAttack(enemy);
        }
    }
}
