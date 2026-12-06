package com.bettercontent.seasonaltrees.runtime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.bettercontent.seasonaltrees.BetterSeasonalTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(BetterSeasonalTrees.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CanopyVinesGameTests {
    private static final BlockPos LEAF = new BlockPos(15, 76, 8);
    private static final ResourceLocation MAHOGANY = new ResourceLocation("dtnatures_spirit", "mahogany");

    /** Exercises native block states; the optional NS blocks are represented by matching tip/body IDs. */
    @GameTest(template = "empty", batch = "seasonal_vines")
    public static void vineEditsFollowOnlyLostCanopySupport(GameTestHelper h) {
        for (String name : List.of("willow", "blue_wisteria", "pink_wisteria", "purple_wisteria", "white_wisteria")) {
            var species = new ResourceLocation("dtnatures_spirit", name);
            BlockState body = Blocks.WEEPING_VINES_PLANT.defaultBlockState();
            BlockState tip = Blocks.WEEPING_VINES.defaultBlockState();
            BlockState unrelated = Blocks.TWISTING_VINES.defaultBlockState();
            Function<BlockState, ResourceLocation> ids = state -> state == body
                    ? new ResourceLocation("natures_spirit", name + "_vines_plant")
                    : state == tip ? new ResourceLocation("natures_spirit", name + "_vines") : null;
            Map<BlockPos, BlockState> blocks = Map.of(LEAF.below(), body, LEAF.below(2), tip, LEAF.below(3), unrelated);
            var edits = CanopyVines.plan(species, LEAF, pos -> blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState()), ids);
            h.assertTrue(edits.stream().map(CanopyVines.Edit::pos).toList().equals(List.of(LEAF.below(), LEAF.below(2)))
                    && edits.stream().allMatch(edit -> edit.state().isAir()), "Expected to shed body and tip only for " + name);
        }

        BlockState west = Blocks.VINE.defaultBlockState().setValue(VineBlock.WEST, true);
        BlockState westAndSouth = west.setValue(VineBlock.SOUTH, true);
        BlockPos top = LEAF.east();
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        blocks.put(top, westAndSouth);
        blocks.put(top.below(), west);
        blocks.put(top.below(2), west);
        blocks.put(top.below(2).west(), Blocks.STONE.defaultBlockState());
        blocks.put(top.south(), Blocks.STONE.defaultBlockState());
        BlockPos ceilingVine = LEAF.below();
        blocks.put(ceilingVine, Blocks.VINE.defaultBlockState().setValue(VineBlock.UP, true));
        var edits = CanopyVines.plan(MAHOGANY, LEAF, pos -> blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState()), unused -> null);
        h.assertTrue(edits.stream().map(CanopyVines.Edit::pos).toList().equals(List.of(ceilingVine, top, top.below())),
                "Mahogany's vanilla vines should stop shedding at an independent anchor");
        h.assertTrue(edits.get(0).state().isAir() && edits.get(2).state().isAir()
                && edits.get(1).state().getValue(VineBlock.SOUTH) && !edits.get(1).state().getValue(VineBlock.WEST),
                "Mixed-face vines should keep their independently supported face");
        var swampOak = new ResourceLocation("dynamictrees", "swamp_oak");
        h.assertTrue(CanopyVines.plan(swampOak, LEAF, pos -> blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState()))
                .equals(edits), "Swamp oak should lose the same vanilla vine faces and keep the same anchors as mahogany");
        var otherWillow = new ResourceLocation("better_hexerei_dynamic_trees", "willow");
        h.assertTrue(CanopyVines.plan(otherWillow, LEAF,
                pos -> pos.equals(LEAF.below()) ? Blocks.WEEPING_VINES.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                unused -> new ResourceLocation("natures_spirit", "willow_vines")).isEmpty(),
                "Nature's Spirit hanging vines must still match the tree's species, not just its path");
        h.assertTrue(CanopyVines.plan(MAHOGANY, LEAF, pos -> pos.getX() > 15 ? null : Blocks.AIR.defaultBlockState(), unused -> null).isEmpty(),
                "Do not sweep an unpublished neighboring chunk");
        h.assertTrue(CanopyVines.plan(MAHOGANY, LEAF, pos -> pos.equals(top) || pos.equals(top.above())
                ? west : Blocks.AIR.defaultBlockState(), unused -> null).isEmpty(), "Keep a face inherited from a vine above");
        h.succeed();
    }
}
