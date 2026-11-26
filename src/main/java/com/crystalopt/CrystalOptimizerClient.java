package com.crystalopt;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Crystal optimizer client-only (nessun sideclient, nessun mixin).
 *
 * Quando colpisci un end crystal, l'attacco parte normalmente verso il server,
 * ma il cristallo viene rimosso subito anche sul client. Cosi' puoi piazzare il
 * cristallo successivo senza aspettare il round-trip di rete.
 */
public class CrystalOptimizerClient implements ClientModInitializer {

    private static boolean enabled = true;

    /** ID dei cristalli colpiti, da rimuovere a fine tick (stesso tick, prima del piazzamento successivo). */
    private static final List<Integer> pending = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (enabled
                    && world instanceof ClientWorld
                    && entity instanceof EndCrystalEntity crystal
                    && !crystal.isInvulnerable()
                    && !player.isSpectator()) {
                pending.add(crystal.getId());
            }
            // PASS: l'attacco continua normalmente e il pacchetto viene inviato al server.
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pending.isEmpty()) {
                return;
            }
            ClientWorld world = client.world;
            if (world != null) {
                for (int id : pending) {
                    Entity e = world.getEntityById(id);
                    if (e instanceof EndCrystalEntity) {
                        world.removeEntity(id, Entity.RemovalReason.KILLED);
                    }
                }
            }
            pending.clear();
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("crystalopt")
                        .executes(ctx -> {
                            toggle(MinecraftClient.getInstance());
                            return 1;
                        })
                        .then(ClientCommandManager.literal("toggle").executes(ctx -> {
                            toggle(MinecraftClient.getInstance());
                            return 1;
                        }))));
    }

    private static void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client.player != null) {
            client.player.sendMessage(
                    Text.literal("Crystal Optimizer: " + (enabled ? "ON" : "OFF")), true);
        }
    }
}
