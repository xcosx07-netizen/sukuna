package com.srtking11.jujutsu.item;

import com.srtking11.jujutsu.network.JujutsuPackets;
import com.srtking11.jujutsu.state.PlayerJujutsuState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class SukunaFingerItem extends Item {
    public SukunaFingerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            var state = PlayerJujutsuState.get(player.getUuid());
            state.addFinger();

            player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 20, Math.min(3, state.fingers / 5)));
            player.sendMessage(Text.literal("§cSukuna Finger absorbed (" + state.fingers + "/20)"), true);

            JujutsuPackets.syncState(player, state);
        }
        return result;
    }
}
