package com.bettercontent.seasonaltrees.runtime;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** Remove vine attachments lost with a seasonal leaf, not all vines near the tree. */
final class CanopyVines {
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    // The pinned addon generates at most 20 vanilla segments. Leave unusually long
    // player-grown columns to native behavior rather than scanning them unboundedly.
    private static final int MAX_COLUMN = 26;

    record Edit(BlockPos pos, BlockState state) {}

    private CanopyVines() {}

    private static boolean hasHangingVines(ResourceLocation species) {
        if (species == null) return false;
        if (species.getNamespace().equals("dtru")) {
            return switch (species.getPath()) {
                case "kapok", "cypress", "mega_cypress" -> true;
                default -> false;
            };
        }
        return species.getNamespace().equals("dtnatures_spirit")
                && switch (species.getPath()) {
                    case "willow", "blue_wisteria", "pink_wisteria", "purple_wisteria", "white_wisteria" -> true;
                    default -> false;
                };
    }

    private static boolean hangingBlock(ResourceLocation species, ResourceLocation block) {
        if (block == null) return false;
        if (species.getNamespace().equals("dtru")) {
            String vine = species.getPath().equals("kapok") ? "kapok_vines" : "spanish_moss";
            return block.getNamespace().equals("regions_unexplored")
                    && (block.getPath().equals(vine) || block.getPath().equals(vine + "_plant"));
        }
        return block.getNamespace().equals("natures_spirit")
                && (block.getPath().equals(species.getPath() + "_vines")
                    || block.getPath().equals(species.getPath() + "_vines_plant"));
    }

    /** Plan before removing the leaf; null reads are unknown and never count as air. */
    static List<Edit> plan(ResourceLocation species, BlockPos leaf, Function<BlockPos, BlockState> read) {
        return plan(species, leaf, read, state -> ForgeRegistries.BLOCKS.getKey(state.getBlock()));
    }

    static List<Edit> plan(ResourceLocation species, BlockPos leaf, Function<BlockPos, BlockState> read,
                           Function<BlockState, ResourceLocation> blockId) {
        List<Edit> edits = new ArrayList<>();
        BlockPos below = leaf.below();
        BlockState first = read.apply(below);
        if (first != null && first.is(Blocks.VINE) && first.getValue(VineBlock.UP)) {
            edits.add(new Edit(below, withoutFace(first, Direction.UP)));
        } else if (first != null && hasHangingVines(species) && hangingBlock(species, blockId.apply(first))) {
            List<Edit> column = new ArrayList<>();
            BlockPos pos = below;
            BlockState state = first;
            while (state != null && hangingBlock(species, blockId.apply(state)) && column.size() <= MAX_COLUMN) {
                column.add(new Edit(pos, Blocks.AIR.defaultBlockState()));
                pos = pos.below();
                state = read.apply(pos);
            }
            if (state != null && column.size() <= MAX_COLUMN) edits.addAll(column);
        }
        for (Direction side : SIDES) {
            BlockPos pos = leaf.relative(side);
            Direction face = side.getOpposite();
            BlockState state = read.apply(pos);
            if (!hasFace(state, face)) continue;
            BlockState above = read.apply(pos.above());
            if (above == null || hasFace(above, face)) continue;
            // The first cell loses the leaf-facing side. Descendants only lose the
            // inherited side if they have no separate block next to that face.
            List<Edit> column = new ArrayList<>();
            do {
                column.add(new Edit(pos, withoutFace(state, face)));
                pos = pos.below();
                state = read.apply(pos);
                if (!hasFace(state, face)) break;
                BlockState otherSupport = read.apply(pos.relative(face));
                // Preserve potential alternate anchors (including neighboring foliage)
                // without querying arbitrary modded shapes. A vine beside it cannot
                // support a face; vanilla inherits faces only down the same column.
                if (otherSupport == null || (!otherSupport.isAir() && !otherSupport.is(Blocks.VINE))) break;
            } while (column.size() <= MAX_COLUMN);
            if (column.size() <= MAX_COLUMN) edits.addAll(column);
        }
        return edits;
    }

    private static boolean hasFace(BlockState state, Direction face) {
        return state != null && state.is(Blocks.VINE) && state.getValue(VineBlock.getPropertyForFace(face));
    }

    private static BlockState withoutFace(BlockState state, Direction face) {
        BlockState remaining = state.setValue(VineBlock.getPropertyForFace(face), false);
        return VineBlock.PROPERTY_BY_DIRECTION.values().stream().anyMatch(remaining::getValue)
                ? remaining : Blocks.AIR.defaultBlockState();
    }
}
