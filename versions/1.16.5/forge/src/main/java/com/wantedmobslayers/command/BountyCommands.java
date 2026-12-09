package com.wantedmobslayers.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.wantedmobslayers.block.BountyBoardTileEntity;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyTier;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.bounty.WantedEliteManager;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.UUID;

/**
 * Registers /bounty commands for players and modpack administrators (1.16.5).
 */
public final class BountyCommands {
    private BountyCommands() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("bounty")
                .then(Commands.literal("list")
                        .executes(ctx -> listActiveBounties(ctx.getSource())))
                .then(Commands.literal("reload")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            ModConfigManager.reload();
                            ctx.getSource().sendSuccess(
                                    new TranslationTextComponent("command.wantedmobslayers.reloaded").withStyle(TextFormatting.GREEN),
                                    true
                            );
                            return 1;
                        }))
                .then(Commands.literal("refresh")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> refreshNearestBoard(ctx.getSource())))
                .then(Commands.literal("spawn_elite")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("entity", ResourceLocationArgument.id())
                                .executes(ctx -> spawnTestElite(
                                        ctx.getSource(),
                                        ResourceLocationArgument.getId(ctx, "entity")
                                ))))
        );
    }

    private static int listActiveBounties(CommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        int found = 0;
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() != ModRegistries.BOUNTY_CONTRACT.get()) {
                continue;
            }
            BountyContractData data = BountyContractData.get(stack);
            if (data == null || data.claimed()) {
                continue;
            }
            found++;
            ITextComponent name = data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()
                    ? new StringTextComponent(data.wantedTitle())
                    : BountyContractItem.getTargetDisplayName(data.targetEntityId());
            player.displayClientMessage(
                    new StringTextComponent("• ").append(name)
                            .append(new StringTextComponent(" [" + data.currentCount() + "/" + data.requiredCount() + "]"))
                            .withStyle(data.isCompleted() ? TextFormatting.GREEN : TextFormatting.YELLOW),
                    false
            );
        }
        if (found == 0) {
            player.displayClientMessage(
                    new TranslationTextComponent("command.wantedmobslayers.no_active").withStyle(TextFormatting.GRAY),
                    false
            );
        }
        return found;
    }

    private static int refreshNearestBoard(CommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        ServerWorld level = player.getLevel();
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -6, -16), origin.offset(16, 6, 16))) {
            TileEntity te = level.getBlockEntity(pos);
            if (level.getBlockState(pos).is(ModRegistries.BOUNTY_BOARD_BLOCK.get())
                    && te instanceof BountyBoardTileEntity) {
                ((BountyBoardTileEntity) te).refreshOffers(level);
                source.sendSuccess(
                        new TranslationTextComponent("message.wantedmobslayers.board_refreshed").withStyle(TextFormatting.AQUA),
                        true
                );
                return 1;
            }
        }
        source.sendFailure(new TranslationTextComponent("command.wantedmobslayers.no_board_nearby"));
        return 0;
    }

    private static int spawnTestElite(CommandSource source, ResourceLocation entityId) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        if (!Registry.ENTITY_TYPE.containsKey(entityId)) {
            source.sendFailure(new StringTextComponent("Unknown entity: " + entityId));
            return 0;
        }
        String bountyId = UUID.randomUUID().toString();
        BlockPos playerPos = player.blockPosition();
        BountyContractData data = new BountyContractData(
                bountyId,
                BountyType.WANTED_ELITE,
                BountyTier.LEGENDARY,
                entityId.toString(),
                "Test Wanted Outlaw",
                1,
                0,
                15,
                50,
                "",
                0,
                true,
                playerPos.getX() + 6,
                playerPos.getZ(),
                true,
                false
        );
        ItemStack stack = new ItemStack(ModRegistries.BOUNTY_CONTRACT.get());
        BountyContractData.set(stack, data);
        BountyRewardHelper.giveOrDrop(player, stack);
        WantedEliteManager.spawnEliteNear(player.getLevel(), data, playerPos.getX() + 6, playerPos.getZ());
        return 1;
    }
}
