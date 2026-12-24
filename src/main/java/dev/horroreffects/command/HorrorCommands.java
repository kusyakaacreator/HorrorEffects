package dev.horroreffects.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.horroreffects.HorrorEffects;
import dev.horroreffects.entity.HorrorNpcEntity;
import dev.horroreffects.entity.ModEntities;
import dev.horroreffects.network.HorrorNetwork;
import dev.horroreffects.network.StartScenePacket;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HorrorEffects.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HorrorCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("horroreffect")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("effect", StringArgumentType.word())
                                .then(Commands.literal("start").executes(context -> start(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "effect")
                                ))))
        );
    }

    private static int start(CommandSourceStack source, String effectName) {
        ServerPlayer initiator = source.getEntity() instanceof ServerPlayer player ? player : null;
        int started = 0;

        for (ServerPlayer target : source.getServer().getPlayerList().getPlayers()) {
            // The command initiator deliberately does not receive the scene or its NPC.
            if (initiator != null && target.getUUID().equals(initiator.getUUID())) {
                continue;
            }

            HorrorNpcEntity npc = ModEntities.HORROR_NPC.get().create(target.serverLevel());
            if (npc == null) {
                continue;
            }

            double yawRadians = Math.toRadians(target.getYRot());
            Vec3 forward = new Vec3(-Math.sin(yawRadians), 0.0D, Math.cos(yawRadians));
            Vec3 spawn = target.position().add(forward.scale(4.2D)).add(0.0D, 0.02D, 0.0D);
            float npcYaw = target.getYRot() + 180.0F;

            npc.moveTo(spawn.x, spawn.y, spawn.z, npcYaw, 0.0F);
            npc.setYRot(npcYaw);
            npc.setYHeadRot(npcYaw);
            npc.setYBodyRot(npcYaw);
            npc.setSceneViewer(target.getUUID());
            npc.setNoAi(true);
            npc.setNoGravity(true);
            npc.setInvulnerable(true);
            npc.setSilent(true);

            if (target.serverLevel().addFreshEntity(npc)) {
                HorrorNetwork.sendTo(target, new StartScenePacket(npc.getId(), effectName));
                started++;
            }
        }

        final int count = started;
        if (count == 0) {
            source.sendSuccess(() -> Component.literal(
                    "HorrorEffects: нет других игроков онлайн, которым можно показать сцену."
            ), false);
        } else {
            source.sendSuccess(() -> Component.literal(
                    "HorrorEffects: эффект '" + effectName + "' запущен для игроков: " + count
                            + ". Инициатор команды сцену не видит."
            ), true);
        }
        return started;
    }

    private HorrorCommands() {}
}
