package com.wantedmobslayers.item;

import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Scroll/poster item tracking a player's active or completed bounty contract.
 */
public class BountyContractItem extends Item {
    public BountyContractItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
        if (data == null) {
            return super.getName(stack);
        }
        if (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()) {
            return Component.translatable("item.wantedmobslayers.bounty_contract.wanted_name", data.wantedTitle())
                    .withStyle(data.tier().getFormatting());
        }
        return Component.translatable("item.wantedmobslayers.bounty_contract.hunt_name", getTargetDisplayName(data.targetEntityId()))
                .withStyle(data.tier().getFormatting());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
        if (data == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (data.canClaim()) {
                if (ModConfigManager.get().allowInstantClaimFromHand) {
                    BountyRewardHelper.claimContract(serverPlayer, stack);
                    return InteractionResult.SUCCESS;
                } else {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.wantedmobslayers.return_to_board").withStyle(ChatFormatting.GOLD),
                            true
                    );
                    return InteractionResult.SUCCESS;
                }
            }

            if (data.bountyType() == BountyType.WANTED_ELITE && data.hasLocationHint() && !data.isCompleted()) {
                double dx = data.targetX() - player.getX();
                double dz = data.targetZ() - player.getZ();
                int dist = (int) Math.round(Math.hypot(dx, dz));
                String direction = getCompassDirection(dx, dz);
                serverPlayer.displayClientMessage(
                        Component.translatable(
                                "message.wantedmobslayers.elite_tracker",
                                data.wantedTitle(),
                                dist,
                                direction
                        ).withStyle(ChatFormatting.YELLOW),
                        true
                );
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
        return data != null && data.isCompleted();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
        if (data == null) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.tier",
                Component.translatable(data.tier().getTranslationKey()).withStyle(data.tier().getFormatting()))
                .withStyle(ChatFormatting.GRAY));

        Component targetName = getTargetDisplayName(data.targetEntityId());
        if (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.wanted_target",
                    data.wantedTitle(), targetName).withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.target", targetName)
                    .withStyle(ChatFormatting.WHITE));
        }

        ChatFormatting progressColor = data.isCompleted() ? ChatFormatting.GREEN : ChatFormatting.YELLOW;
        tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.progress",
                data.currentCount(), data.requiredCount()).withStyle(progressColor));

        if (data.hasLocationHint() && !data.isCompleted()) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.location",
                    data.targetX(), data.targetZ()).withStyle(ChatFormatting.AQUA));
        }

        MutableComponent rewardLine = Component.translatable("tooltip.wantedmobslayers.contract.reward",
                data.rewardCoins(), data.rewardXp()).withStyle(ChatFormatting.GOLD);
        tooltip.accept(rewardLine);

        if (!data.bonusItemId().isEmpty() && data.bonusItemCount() > 0) {
            ResourceLocation itemIdent = ResourceLocation.tryParse(data.bonusItemId());
            if (itemIdent != null && BuiltInRegistries.ITEM.containsKey(itemIdent)) {
                Component bonusName = BuiltInRegistries.ITEM.getValue(itemIdent).getName();
                tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.bonus",
                        data.bonusItemCount(), bonusName).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }

        if (data.claimed()) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.claimed").withStyle(ChatFormatting.DARK_GRAY));
        } else if (data.isCompleted()) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.ready_to_claim").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        } else if (data.bountyType() == BountyType.WANTED_ELITE) {
            tooltip.accept(Component.translatable("tooltip.wantedmobslayers.contract.hint_use").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    public static Component getTargetDisplayName(String entityId) {
        ResourceLocation ident = ResourceLocation.tryParse(entityId);
        if (ident != null && BuiltInRegistries.ENTITY_TYPE.containsKey(ident)) {
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(ident);
            return entityType.getDescription();
        }
        return Component.literal(entityId);
    }

    private static String getCompassDirection(double dx, double dz) {
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        if (angle >= -22.5 && angle < 22.5) return "E";
        if (angle >= 22.5 && angle < 67.5) return "SE";
        if (angle >= 67.5 && angle < 112.5) return "S";
        if (angle >= 112.5 && angle < 157.5) return "SW";
        if (angle >= 157.5 || angle < -157.5) return "W";
        if (angle >= -157.5 && angle < -112.5) return "NW";
        if (angle >= -112.5 && angle < -67.5) return "N";
        return "NE";
    }
}
