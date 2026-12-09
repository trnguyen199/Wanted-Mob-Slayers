package com.wantedmobslayers.bounty;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.UUID;

/**
 * Handles spawning and empowering Wanted Elite mobs for active WANTED_ELITE contracts.
 */
public final class WantedEliteManager {
    public static final String ELITE_TAG = "wms_elite";
    public static final String BOUNTY_PREFIX = "wms_bounty:";

    private static final UUID ELITE_HEALTH_UUID = UUID.fromString("9c8b4e32-1174-4f22-91a3-1e2f0a11b001");
    private static final UUID ELITE_DAMAGE_UUID = UUID.fromString("9c8b4e32-1174-4f22-91a3-1e2f0a11b002");

    private WantedEliteManager() {
    }

    public static void checkAndSpawnForPlayer(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        WantedMobSlayersConfig config = ModConfigManager.get();
        double triggerDistSq = (double) config.eliteTriggerRadius * config.eliteTriggerRadius;

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                continue;
            }
            BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
            if (data == null || data.claimed() || data.isCompleted()) {
                continue;
            }
            if (data.bountyType() != BountyType.WANTED_ELITE || data.eliteSpawned() || !data.hasLocationHint()) {
                continue;
            }

            double dx = player.getX() - (data.targetX() + 0.5);
            double dz = player.getZ() - (data.targetZ() + 0.5);
            if ((dx * dx + dz * dz) <= triggerDistSq) {
                Mob spawned = spawnEliteNear(serverLevel, data, data.targetX(), data.targetZ());
                if (spawned != null) {
                    stack.set(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get(), data.withEliteSpawned(true));
                    player.displayClientMessage(
                            Component.translatable("message.wantedmobslayers.elite_appeared", data.wantedTitle())
                                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                            false
                    );
                    if (config.enableSoundNotifications) {
                        serverLevel.playSound(
                                null,
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                SoundEvents.ENDER_DRAGON_GROWL,
                                SoundSource.HOSTILE,
                                0.5F,
                                1.25F
                        );
                    }
                }
            }
        }
    }

    public static Mob spawnEliteNear(ServerLevel level, BountyContractData data, int centerX, int centerZ) {
        ResourceLocation entityIdent = ResourceLocation.tryParse(data.targetEntityId());
        if (entityIdent == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(entityIdent)) {
            return null;
        }

        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entityIdent);
        BlockPos spawnPos = findSafeSurfacePos(level, centerX, centerZ);
        if (spawnPos == null) {
            return null;
        }

        Entity created = type.create(level);
        if (!(created instanceof Mob mob)) {
            if (created != null) {
                created.discard();
            }
            return null;
        }

        mob.moveTo(
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5,
                level.getRandom().nextFloat() * 360.0F,
                0.0F
        );
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null);

        applyEliteModifiers(mob, data.bountyId(), data.wantedTitle());
        level.addFreshEntityWithPassengers(mob);
        return mob;
    }

    public static void applyEliteModifiers(Mob mob, String bountyId, String wantedTitle) {
        WantedMobSlayersConfig config = ModConfigManager.get();

        String title = (wantedTitle == null || wantedTitle.isBlank()) ? "Wanted Outlaw" : wantedTitle;
        mob.setCustomName(Component.literal("★ " + title).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        mob.setCustomNameVisible(true);
        mob.setPersistenceRequired();
        mob.addTag(ELITE_TAG);
        if (bountyId != null && !bountyId.isEmpty()) {
            mob.addTag(BOUNTY_PREFIX + bountyId);
        }

        AttributeInstance healthAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null && config.eliteHealthMultiplier > 1.0) {
            healthAttr.removeModifier(ELITE_HEALTH_UUID);
            healthAttr.addPermanentModifier(new AttributeModifier(
                    ELITE_HEALTH_UUID,
                    "wms_elite_health",
                    config.eliteHealthMultiplier - 1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
            mob.setHealth(mob.getMaxHealth());
        }

        AttributeInstance attackAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null && config.eliteDamageMultiplier > 1.0) {
            attackAttr.removeModifier(ELITE_DAMAGE_UUID);
            attackAttr.addPermanentModifier(new AttributeModifier(
                    ELITE_DAMAGE_UUID,
                    "wms_elite_damage",
                    config.eliteDamageMultiplier - 1.0,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            ));
        }

        if (config.eliteGlowingEffect) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 600, 0, false, false));
        }
    }

    public static boolean isEliteMob(Entity entity) {
        return entity.getTags().contains(ELITE_TAG);
    }

    public static String getBountyIdTag(Entity entity) {
        for (String tag : entity.getTags()) {
            if (tag.startsWith(BOUNTY_PREFIX)) {
                return tag.substring(BOUNTY_PREFIX.length());
            }
        }
        return null;
    }

    private static BlockPos findSafeSurfacePos(ServerLevel level, int centerX, int centerZ) {
        for (int attempt = 0; attempt < 12; attempt++) {
            int offsetX = attempt == 0 ? 0 : level.getRandom().nextIntBetweenInclusive(-6, 6);
            int offsetZ = attempt == 0 ? 0 : level.getRandom().nextIntBetweenInclusive(-6, 6);
            int x = centerX + offsetX;
            int z = centerZ + offsetZ;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos below = pos.below();
            if (level.getBlockState(below).isRedstoneConductor(level, below)
                    && level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()) {
                return pos;
            }
        }
        int fallbackY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);
        return new BlockPos(centerX, fallbackY, centerZ);
    }
}
