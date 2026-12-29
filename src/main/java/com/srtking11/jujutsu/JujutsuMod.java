package com.srtking11.jujutsu;

import com.srtking11.jujutsu.item.SukunaFingerItem;
import com.srtking11.jujutsu.network.JujutsuPackets;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

public class JujutsuMod implements ModInitializer {
    public static final String MOD_ID = "jujutsu";

    public static final Item SUKUNA_FINGER = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "sukuna_finger"),
            new SukunaFingerItem(new Item.Settings()
                    .maxCount(20)
                    .food(new FoodComponent.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().build()))
    );

    @Override
    public void onInitialize() {
        JujutsuPackets.registerPayloadTypes();
        JujutsuPackets.registerServerReceivers();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = System.currentTimeMillis();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                var state = PlayerJujutsuState.get(player.getUuid());
                if (state.activeDomainUntilMs > now && player.getServerWorld() instanceof ServerWorld world) {
                    double radius = state.gojoDomainActive ? 14.0 : (12.0 + state.fingers * 0.6);
                    Box area = player.getBoundingBox().expand(radius);

                    if (state.gojoDomainActive) {
                        world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 12, radius * 0.4, 1.5, radius * 0.4, 0.01);
                        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 25, 4, true, false));
                            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 25, 2, true, false));
                        }
                    } else {
                        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0, player.getZ(), 16, radius * 0.45, 2.0, radius * 0.45, 0.05);
                        float damage = 2.0f + (state.fingers * 0.35f);
                        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                            target.damage(world.getDamageSources().playerAttack(player), damage);
                        }
                    }
                }
            }
        });
    }

    public static boolean isWearingGojoOutfit(ServerPlayerEntity player) {
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        ItemStack legs = player.getEquippedStack(EquipmentSlot.LEGS);
        ItemStack feet = player.getEquippedStack(EquipmentSlot.FEET);
        return !chest.isEmpty() && !legs.isEmpty() && !feet.isEmpty()
                && chest.getName().getString().toLowerCase().contains("gojo");
    }

    public static void handleToggleForm(ServerPlayerEntity player) {
        var state = PlayerJujutsuState.get(player.getUuid());
        state.toggleForm();
        player.sendMessage(Text.literal(state.sukunaForm ? "§cSukuna Form: ON" : "§aSukuna Form: OFF"), true);
        JujutsuPackets.syncState(player, state);
    }

    public static void handleDomain(ServerPlayerEntity player) {
        var state = PlayerJujutsuState.get(player.getUuid());
        long now = System.currentTimeMillis();
        if (now < state.domainCooldownUntilMs) {
            long sec = (state.domainCooldownUntilMs - now) / 1000L + 1L;
            player.sendMessage(Text.literal("§eDomain Cooldown: " + sec + "s"), true);
            return;
        }

        boolean gojo = isWearingGojoOutfit(player) && !state.sukunaForm;
        state.gojoDomainActive = gojo;
        state.activeDomainUntilMs = now + (gojo ? 7000L : (5000L + state.fingers * 250L));
        state.domainCooldownUntilMs = now + 22000L;

        player.sendMessage(Text.literal(gojo ? "§bUnlimited Void (Area)" : "§4Malevolent Shrine"), true);
        JujutsuPackets.syncState(player, state);
    }
}
