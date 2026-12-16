package com.diontryban.sneak_through_berries.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.core.BlockPos;

public class BerryClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("gamemode survival @a");
            world.getServer().runCommand("fill -3 99 -2 3 99 18 minecraft:dirt");
            world.getServer().runCommand("fill -3 100 -2 3 103 18 minecraft:air");
            world.getServer().runOnServer(server -> {
                for (int z = 2; z <= 15; z++) {
                    server.overworld().setBlockAndUpdate(new BlockPos(0, 100, z),
                            Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3));
                }
            });
            traverse(context, world, true);
            traverse(context, world, false);
        }
    }

    private void traverse(ClientGameTestContext context, TestSingleplayerContext world, boolean sneak) {
        world.getServer().runCommand("tp @a 0.5 100 1.5 0 20");
        world.getServer().runOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            player.setHealth(20);
        });
        context.waitTicks(10);
        if (sneak) context.getInput().holdKey(options -> options.keyShift);
        context.getInput().holdKey(options -> options.keyUp);
        context.waitTicks(80);
        context.getInput().releaseKey(options -> options.keyUp);
        float health = world.getServer().computeOnServer(server -> {
            var player = server.getPlayerList().getPlayers().getFirst();
            if (player.isSteppingCarefully() != sneak) throw new AssertionError("Unexpected sneaking state");
            if (player.getZ() <= 2.3) throw new AssertionError("Player did not enter the berry row");
            System.out.println("BERRY CLIENT sneak=" + sneak + " health=" + player.getHealth() + " z=" + player.getZ());
            return player.getHealth();
        });
        if (sneak ? health != 20 : health >= 20) {
            throw new AssertionError("sneak=" + sneak + ": unexpected health " + health);
        }
        context.waitTicks(2);
        context.takeScreenshot(sneak ? "sneaking-no-damage" : "standing-takes-damage");
        context.getInput().releaseKey(options -> options.keyShift);
    }
}
