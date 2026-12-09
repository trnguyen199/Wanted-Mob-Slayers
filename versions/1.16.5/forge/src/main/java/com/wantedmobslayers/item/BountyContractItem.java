package com.wantedmobslayers.item;

import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Scroll/poster item tracking a player's active or completed bounty contract.
 */
public class BountyContractItem extends Item {
    public BountyContractItem(Properties properties) {
        super(properties);
    }

    @Override
    public ITextComponent getName(ItemStack stack) {
        BountyContractData data = BountyContractData.get(stack);
        if (data == null) {
            return super.getName(stack);
        }
        if (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()) {
            return new TranslationTextComponent("item.wantedmobslayers.bounty_contract.wanted_name", data.wantedTitle())
                    .withStyle(data.tier().getFormatting());
        }
        return new TranslationTextComponent("item.wantedmobslayers.bounty_contract.hunt_name", getTargetDisplayName(data.targetEntityId()))
                .withStyle(data.tier().getFormatting());
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BountyContractData data = BountyContractData.get(stack);
        if (data == null) {
            return ActionResult.pass(stack);
        }

        if (!level.isClientSide && player instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            if (data.canClaim()) {
                if (ModConfigManager.get().allowInstantClaimFromHand) {
                    BountyRewardHelper.claimContract(serverPlayer, stack);
                    return ActionResult.success(stack);
                } else {
                    serverPlayer.displayClientMessage(
                            new TranslationTextComponent("message.wantedmobslayers.return_to_board").withStyle(TextFormatting.GOLD),
                            true
                    );
                    return ActionResult.success(stack);
                }
            }

            if (data.bountyType() == BountyType.WANTED_ELITE && data.hasLocationHint() && !data.isCompleted()) {
                double dx = data.targetX() - player.getX();
                double dz = data.targetZ() - player.getZ();
                int dist = (int) Math.round(Math.hypot(dx, dz));
                String direction = getCompassDirection(dx, dz);
                serverPlayer.displayClientMessage(
                        new TranslationTextComponent(
                                "message.wantedmobslayers.elite_tracker",
                                data.wantedTitle(),
                                dist,
                                direction
                        ).withStyle(TextFormatting.YELLOW),
                        true
                );
                return ActionResult.success(stack);
            }
        }

        return ActionResult.pass(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        BountyContractData data = BountyContractData.get(stack);
        return data != null && data.isCompleted();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        BountyContractData data = BountyContractData.get(stack);
        if (data == null) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.empty").withStyle(TextFormatting.GRAY));
            return;
        }

        tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.tier",
                new TranslationTextComponent(data.tier().getTranslationKey()).withStyle(data.tier().getFormatting()))
                .withStyle(TextFormatting.GRAY));

        ITextComponent targetName = getTargetDisplayName(data.targetEntityId());
        if (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.wanted_target",
                    data.wantedTitle(), targetName).withStyle(TextFormatting.RED));
        } else {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.target", targetName)
                    .withStyle(TextFormatting.WHITE));
        }

        TextFormatting progressColor = data.isCompleted() ? TextFormatting.GREEN : TextFormatting.YELLOW;
        tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.progress",
                data.currentCount(), data.requiredCount()).withStyle(progressColor));

        if (data.hasLocationHint() && !data.isCompleted()) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.location",
                    data.targetX(), data.targetZ()).withStyle(TextFormatting.AQUA));
        }

        IFormattableTextComponent rewardLine = new TranslationTextComponent("tooltip.wantedmobslayers.contract.reward",
                data.rewardCoins(), data.rewardXp()).withStyle(TextFormatting.GOLD);
        tooltip.add(rewardLine);

        if (!data.bonusItemId().isEmpty() && data.bonusItemCount() > 0) {
            ResourceLocation itemIdent = ResourceLocation.tryParse(data.bonusItemId());
            if (itemIdent != null && Registry.ITEM.containsKey(itemIdent)) {
                ITextComponent bonusName = Registry.ITEM.get(itemIdent).getDescription();
                tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.bonus",
                        data.bonusItemCount(), bonusName).withStyle(TextFormatting.LIGHT_PURPLE));
            }
        }

        if (data.claimed()) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.claimed").withStyle(TextFormatting.DARK_GRAY));
        } else if (data.isCompleted()) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.ready_to_claim").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
        } else if (data.bountyType() == BountyType.WANTED_ELITE) {
            tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.contract.hint_use").withStyle(TextFormatting.DARK_AQUA));
        }
    }

    public static ITextComponent getTargetDisplayName(String entityId) {
        ResourceLocation ident = ResourceLocation.tryParse(entityId);
        if (ident != null && Registry.ENTITY_TYPE.containsKey(ident)) {
            EntityType<?> entityType = Registry.ENTITY_TYPE.get(ident);
            return entityType.getDescription();
        }
        return new StringTextComponent(entityId);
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
