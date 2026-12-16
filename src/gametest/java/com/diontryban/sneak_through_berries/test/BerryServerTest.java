package com.diontryban.sneak_through_berries.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.phys.Vec3;

public class BerryServerTest {
    @GameTest
    public void sneakingPlayer(GameTestHelper helper) {
        check(helper, true, 3, 20.0F);
    }

    @GameTest
    public void standingPlayer(GameTestHelper helper) {
        check(helper, false, 3, 19.0F);
    }

    @GameTest
    public void youngBush(GameTestHelper helper) {
        check(helper, false, 0, 20.0F);
    }

    private void check(GameTestHelper helper, boolean sneak, int age, float expectedHealth) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        var state = Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, age);
        helper.getLevel().setBlockAndUpdate(pos.below(), Blocks.DIRT.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(pos, state);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(pos));
        player.setOldPosAndRot();
        player.setShiftKeyDown(sneak);
        player.move(MoverType.SELF, new Vec3(0.1, 0, 0));
        // Exercise the real placed block callback with actual horizontal displacement.
        state.entityInside(helper.getLevel(), pos, player, InsideBlockEffectApplier.NOOP, true);
        if (player.getHealth() != expectedHealth) {
            throw new AssertionError("sneak=" + sneak + ", age=" + age + ": expected health "
                    + expectedHealth + ", got " + player.getHealth());
        }
        double before = player.getX();
        player.move(MoverType.SELF, new Vec3(0.1, 0, 0));
        double moved = player.getX() - before;
        if (Math.abs(moved - 0.08) > 0.00001) {
            throw new AssertionError("Bush slowdown must remain unchanged: moved " + moved);
        }
        System.out.println("BERRY CHECK sneak=" + sneak + " age=" + age + " health="
                + player.getHealth() + " slowed displacement=" + moved);
        helper.succeed();
    }
}
