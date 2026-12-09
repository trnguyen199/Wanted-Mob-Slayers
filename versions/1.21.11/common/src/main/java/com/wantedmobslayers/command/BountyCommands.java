package com.wantedmobslayers.command;

import com.mojang.brigadier.CommandDispatcher;
import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyTier;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.bounty.WantedEliteManager;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Registers /bounty commands for players and modpack administrators.
 */
public final class BountyCommands {
    private BountyCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("bounty")
                .then(Commands.literal("list")
                        .executes(ctx -> listActiveBounties(ctx.getSource())))
                .then(Commands.literal("reload")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            ModConfigManager.reload();
                            ctx.getSource().sendSuccess(() ->
                                    Component.translatable("command.wantedmobslayers.reloaded").withStyle(ChatFormatting.GREEN), true);
                            return 1;
                        }))
                .then(Commands.literal("refresh")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> refreshNearestBoard(ctx.getSource())))
                .then(Commands.literal("spawn_elite")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.argument("entity", IdentifierArgument.id())
                                .executes(ctx -> spawnTestElite(
                                        ctx.getSource(),
                                        IdentifierArgument.getId(ctx, "entity")
                                ))))
        );
    }

    private static int listActiveBounties(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command must be run by a player."));
            return 0;
        }
        int found = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                continue;
            }
            BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
            if (data == null || data.claimed()) {
                continue;
            }
            found++;
            Component name = data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty()
                    ? Component.literal(data.wantedTitle())
                    : BountyContractItem.getTargetDisplayName(data.targetEntityId());
            player.displayClientMessage(
                    Component.literal("• ").append(name)
                            .append(Component.literal(" [" + data.currentCount() + "/" + data.requiredCount() + "]"))
                            .withStyle(data.isCompleted() ? ChatFormatting.GREEN : ChatFormatting.YELLOW),
                    false
            );
        }
        if (found == 0) {
            player.displayClientMessage(Component.translatable("command.wantedmobslayers.no_active").withStyle(ChatFormatting.GRAY), false);
        }
        return found;
    }

    private static int refreshNearestBoard(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Player required."));
            return 0;
        }
        ServerLevel level = player.level();
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -6, -16), origin.offset(16, 6, 16))) {
            if (level.getBlockState(pos).is(ModRegistries.BOUNTY_BOARD_BLOCK.get())
                    && level.getBlockEntity(pos) instanceof BountyBoardBlockEntity board) {
                board.refreshOffers(level);
                source.sendSuccess(() ->
                        Component.translatable("message.wantedmobslayers.board_refreshed").withStyle(ChatFormatting.AQUA), true);
                return 1;
            }
        }
        source.sendFailure(Component.translatable("command.wantedmobslayers.no_board_nearby"));
        return 0;
    }

    private static int spawnTestElite(CommandSourceStack source, Identifier entityId) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Player required."));
            return 0;
        }
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(entityId)) {
            source.sendFailure(Component.literal("Unknown entity: " + entityId));
            return 0;
        }
        String bountyId = UUID.randomUUID().toString();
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
                player.getBlockX() + 6,
                player.getBlockZ(),
                true,
                false
        );
        ItemStack stack = new ItemStack(ModRegistries.BOUNTY_CONTRACT.get());
        stack.set(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get(), data);
        BountyRewardHelper.giveOrDrop(player, stack);
        WantedEliteManager.spawnEliteNear(player.level(), data, player.getBlockX() + 6, player.getBlockZ());
        return 1;
    }
}
