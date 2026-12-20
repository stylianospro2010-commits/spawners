package com.pickle.spawners;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.component.DataComponentTypes;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public class PickleSpawnersClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Item name (hotbar popup, inventory) = pink-purple "Spawner"
        DefaultItemComponentEvents.MODIFY.register(context ->
            context.modify(Items.SEA_PICKLE, builder ->
                builder.add(DataComponentTypes.ITEM_NAME, Text.literal("Spawner").formatted(Formatting.LIGHT_PURPLE))));

        // Tooltip: Spawner / Skeleton / ~$ 64K / Interact with Spawn Egg
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!stack.isOf(Items.SEA_PICKLE)) return;
            lines.clear();
            lines.add(Text.literal("Spawner").formatted(Formatting.LIGHT_PURPLE));
            lines.add(Text.literal("Skeleton").formatted(Formatting.YELLOW));
            lines.add(Text.literal("~$ 64K").formatted(Formatting.GREEN));
            lines.add(Text.empty());
            lines.add(Text.literal("Interact with Spawn Egg:").formatted(Formatting.WHITE));
            lines.add(Text.literal(" Sets Mob Type").formatted(Formatting.BLUE));
        });

        // Right-click a PLACED pickle (spawner) -> open the panel.
        // Hold SHIFT while right-clicking to place another block against it instead.
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient() || hand != Hand.MAIN_HAND || player.isSneaking()) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (world.getBlockState(pos).isOf(Blocks.SEA_PICKLE)) {
                MinecraftClient.getInstance().setScreen(new SpawnerScreen(pos, 64));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        // Sneak + right-click in the air holding a pickle also opens the panel.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack s = player.getStackInHand(hand);
            if (world.isClient() && player.isSneaking() && s.isOf(Items.SEA_PICKLE)) {
                MinecraftClient.getInstance().setScreen(new SpawnerScreen(null, s.getCount()));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
