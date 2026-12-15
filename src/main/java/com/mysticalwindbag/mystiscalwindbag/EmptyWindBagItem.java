package com.mysticalwindbag.mysticalwindbag;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EmptyWindBagItem extends Item {
    public EmptyWindBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            MinecraftServer server = serverLevel.getServer();
            CommandSourceStack console = server.createCommandSourceStack().withSuppressedOutput();

            server.getCommands().performPrefixedCommand(console, "livingwind day_mode calm");
            server.getCommands().performPrefixedCommand(console, "livingwind strength 0 120");
            server.getCommands().performPrefixedCommand(console, "atmospherics wind reset");
            server.getCommands().performPrefixedCommand(console, "aeroweather wind reset");

            server.getCommands().performPrefixedCommand(console, "weather2 kill_all_storms");
            server.getCommands().performPrefixedCommand(console, "weather2 storm killall");
            server.getCommands().performPrefixedCommand(console, "weather2 wind_event clear");
            server.getCommands().performPrefixedCommand(console, "weather2 wind_speed 0");

            serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(),
                    25, 1.5, 1.5, 1.5, 0.05);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 1.0f, 0.8f);

            player.getCooldowns().addCooldown(MysticalWindBagMod.FULL_BAG.get(), 20);
            return InteractionResultHolder.sidedSuccess(new ItemStack(MysticalWindBagMod.FULL_BAG.get()), false);
        }
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
