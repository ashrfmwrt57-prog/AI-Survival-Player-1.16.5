package com.aiplayer;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class AiPlayerMod implements ModInitializer {
    public static final EntityType<AiPlayerEntity> AI_PLAYER = Registry.register(
        Registry.ENTITY_TYPE, new Identifier("aisurvivalplayer", "ai_player"),
        FabricEntityTypeBuilder.<AiPlayerEntity>create(SpawnGroup.CREATURE, AiPlayerEntity::new)
            .dimensions(EntityDimensions.fixed(0.6F, 1.8F)).build());

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(AI_PLAYER, AiPlayerEntity.createAttributes());
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> {
            dispatcher.register(CommandManager.literal("aiplayer")
                .executes(c -> spawn(c.getSource())));
            dispatcher.register(CommandManager.literal("spuudren")
                .executes(c -> chase(c.getSource(), true))
                .then(CommandManager.literal("stop")
                    .executes(c -> chase(c.getSource(), false))));
        });
    }

    private int spawn(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayer();
        AiPlayerEntity bot = new AiPlayerEntity(AI_PLAYER, player.getServerWorld());
        bot.refreshPositionAndAngles(player.getX() + 2, player.getY(), player.getZ(), 0, 0);
        bot.setCustomName(new LiteralText("AI"));
        bot.setCustomNameVisible(true);
        player.getServerWorld().spawnEntity(bot);
        return 1;
    }

    private int chase(ServerCommandSource source, boolean on) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayer();
        for (Entity e : player.getServerWorld().getEntitiesByType(AI_PLAYER, x -> true)) {
            ((AiPlayerEntity) e).hunter = on ? player.getUuid() : null;
        }
        source.sendFeedback(new LiteralText(on ? "Chase ON" : "Chase OFF"), false);
        return 1;
    }
}
