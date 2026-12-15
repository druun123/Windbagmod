package com.mysticalwindbag.mysticalwindbag;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FullWindBagItem extends Item {
    private static final String[] DIRECTIONS = {
            "south", "southwest", "west", "northwest",
            "north", "northeast", "east", "southeast"
    };
    private static final double[] DIR_X = {0.0, -0.707, -1.0, -0.707, 0.0, 0.707, 1.0, 0.707};
    private static final double[] DIR_Z = {1.0, 0.707, 0.0, -0.707, -1.0, -0.707, 0.0, 0.707};
    private static final String[] STORMS = {"rain", "thunder", "highwind", "hail", "F0", "F1", "F2", "F3"};

    public FullWindBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 30;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        level.playSound(null, player.blockPosition(), SoundEvents.BREEZE_INHALE, SoundSource.PLAYERS, 0.8f, 1.0f);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (level instanceof ServerLevel serverLevel && remainingUseDuration % 6 == 0) {
            serverLevel.playSound(null, living.blockPosition(), SoundEvents.BREEZE_INHALE, SoundSource.PLAYERS, 0.7f, 1.3f);
            serverLevel.sendParticles(ParticleTypes.SMALL_GUST, living.getX(), living.getY() + 1.0, living.getZ(),
                    8, 0.7, 0.7, 0.7, 0.05);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (level instanceof ServerLevel serverLevel && living instanceof Player player) {
            MinecraftServer server = serverLevel.getServer();
            CommandSourceStack console = server.createCommandSourceStack().withSuppressedOutput();
            String pName = player.getGameProfile().getName();

            int index = serverLevel.random.nextInt(8);
            int degree = index * 45;
            String dir = DIRECTIONS[index];
            int galeSpeed = 60 + serverLevel.random.nextInt(41);
            String storm = STORMS[serverLevel.random.nextInt(STORMS.length)];

            server.getCommands().performPrefixedCommand(console, "execute at " + pName + " run weather2 summon " + storm);
            server.getCommands().performPrefixedCommand(console, "livingwind day_mode stormy");
            server.getCommands().performPrefixedCommand(console, "livingwind direction " + degree + " 120");
            server.getCommands().performPrefixedCommand(console, "livingwind strength 2.5 120");
            server.getCommands().performPrefixedCommand(console, "livingwind gust");
            server.getCommands().performPrefixedCommand(console, "atmospherics wind " + dir + " " + galeSpeed);
            server.getCommands().performPrefixedCommand(console, "aeroweather wind " + dir + " 100");

            double blastPower = 3.5;
            Vec3 impulse = new Vec3(DIR_X[index] * blastPower, 0.25, DIR_Z[index] * blastPower);
            List<Entity> nearby = serverLevel.getEntities(player, new AABB(player.blockPosition()).inflate(32.0));
            for (Entity target : nearby) {
                target.setDeltaMovement(target.getDeltaMovement().add(impulse));
                target.hurtMarked = true;
            }

            serverLevel.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, player.getX(), player.getY() + 1.0, player.getZ(),
                    1, 0.2, 0.2, 0.2, 0.0);
            serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(),
                    40, 0.4, 2.5, 0.4, 0.15);

            for (int i = 0; i < 8; i++) {
                serverLevel.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0, player.getZ(),
                        0, DIR_X[i], 0.05, DIR_Z[i], 0.8);
                serverLevel.sendParticles(ParticleTypes.GUST, player.getX(), player.getY() + 1.2, player.getZ(),
                        0, DIR_X[i], 0.15, DIR_Z[i], 0.5);
            }

            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BREEZE_WIND_BURST.value(), SoundSource.PLAYERS, 1.0f, 0.5f);

            player.getCooldowns().addCooldown(MysticalWindBagMod.EMPTY_BAG.get(), 25);
            return new ItemStack(MysticalWindBagMod.EMPTY_BAG.get());
        }
        return stack;
    }
}
