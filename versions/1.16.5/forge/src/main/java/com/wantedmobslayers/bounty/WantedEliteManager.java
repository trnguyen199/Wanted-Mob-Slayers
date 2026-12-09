package com.wantedmobslayers.bounty;

import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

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

    public static void checkAndSpawnForPlayer(ServerPlayerEntity player) {
        if (!(player.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverWorld = (ServerWorld) player.level;
        WantedMobSlayersConfig config = ModConfigManager.get();
        double triggerDistSq = (double) config.eliteTriggerRadius * config.eliteTriggerRadius;

        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() != ModRegistries.BOUNTY_CONTRACT.get()) {
                continue;
            }
            BountyContractData data = BountyContractData.get(stack);
            if (data == null || data.claimed() || data.isCompleted()) {
                continue;
            }
            if (data.bountyType() != BountyType.WANTED_ELITE || data.eliteSpawned() || !data.hasLocationHint()) {
                continue;
            }

            double dx = player.getX() - (data.targetX() + 0.5);
            double dz = player.getZ() - (data.targetZ() + 0.5);
            if ((dx * dx + dz * dz) <= triggerDistSq) {
                MobEntity spawned = spawnEliteNear(serverWorld, data, data.targetX(), data.targetZ());
                if (spawned != null) {
                    BountyContractData.set(stack, data.withEliteSpawned(true));
                    player.displayClientMessage(
                            new TranslationTextComponent("message.wantedmobslayers.elite_appeared", data.wantedTitle())
                                    .withStyle(TextFormatting.RED, TextFormatting.BOLD),
                            false
                    );
                    if (config.enableSoundNotifications) {
                        serverWorld.playSound(
                                null,
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                SoundEvents.ENDER_DRAGON_GROWL,
                                SoundCategory.HOSTILE,
                                0.5F,
                                1.25F
                        );
                    }
                }
            }
        }
    }

    public static MobEntity spawnEliteNear(ServerWorld level, BountyContractData data, int centerX, int centerZ) {
        ResourceLocation entityIdent = ResourceLocation.tryParse(data.targetEntityId());
        if (entityIdent == null || !Registry.ENTITY_TYPE.containsKey(entityIdent)) {
            return null;
        }

        EntityType<?> type = Registry.ENTITY_TYPE.get(entityIdent);
        BlockPos spawnPos = findSafeSurfacePos(level, centerX, centerZ);
        if (spawnPos == null) {
            return null;
        }

        Entity created = type.create(level);
        if (!(created instanceof MobEntity)) {
            if (created != null) {
                created.remove();
            }
            return null;
        }
        MobEntity mob = (MobEntity) created;

        mob.moveTo(
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5,
                level.random.nextFloat() * 360.0F,
                0.0F
        );
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), SpawnReason.EVENT, null, null);

        applyEliteModifiers(mob, data.bountyId(), data.wantedTitle());
        level.addFreshEntityWithPassengers(mob);
        return mob;
    }

    public static void applyEliteModifiers(MobEntity mob, String bountyId, String wantedTitle) {
        WantedMobSlayersConfig config = ModConfigManager.get();

        String title = (wantedTitle == null || wantedTitle.trim().isEmpty()) ? "Wanted Outlaw" : wantedTitle;
        mob.setCustomName(new StringTextComponent("★ " + title).withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
        mob.setCustomNameVisible(true);
        mob.setPersistenceRequired();
        mob.addTag(ELITE_TAG);
        if (bountyId != null && !bountyId.isEmpty()) {
            mob.addTag(BOUNTY_PREFIX + bountyId);
        }

        ModifiableAttributeInstance healthAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null && config.eliteHealthMultiplier > 1.0) {
            healthAttr.removeModifier(ELITE_HEALTH_UUID);
            healthAttr.addPermanentModifier(new AttributeModifier(
                    ELITE_HEALTH_UUID,
                    "wms_elite_health",
                    config.eliteHealthMultiplier - 1.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            ));
            mob.setHealth(mob.getMaxHealth());
        }

        ModifiableAttributeInstance attackAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null && config.eliteDamageMultiplier > 1.0) {
            attackAttr.removeModifier(ELITE_DAMAGE_UUID);
            attackAttr.addPermanentModifier(new AttributeModifier(
                    ELITE_DAMAGE_UUID,
                    "wms_elite_damage",
                    config.eliteDamageMultiplier - 1.0,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            ));
        }

        if (config.eliteGlowingEffect) {
            mob.addEffect(new EffectInstance(Effects.GLOWING, 20 * 600, 0, false, false));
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

    private static BlockPos findSafeSurfacePos(ServerWorld level, int centerX, int centerZ) {
        for (int attempt = 0; attempt < 12; attempt++) {
            int offsetX = attempt == 0 ? 0 : (level.random.nextInt(13) - 6);
            int offsetZ = attempt == 0 ? 0 : (level.random.nextInt(13) - 6);
            int x = centerX + offsetX;
            int z = centerZ + offsetZ;
            int y = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockPos below = pos.below();
            if (level.getBlockState(below).isRedstoneConductor(level, below)
                    && level.isEmptyBlock(pos)
                    && level.isEmptyBlock(pos.above())) {
                return pos;
            }
        }
        int fallbackY = level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);
        return new BlockPos(centerX, fallbackY, centerZ);
    }
}
