package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.bandsaw;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.Block.box;

public class BandsawShapes {
    
    static final VoxelShape
            BANDSAW_BOTTOM_SOUTH = Shapes.or(box(0, 0, 0, 16, 2, 13), box(2, 2, 0, 8, 14, 12), box(8, 3, 5, 14, 7, 9),  box(2, 14, 0, 8, 16, 3), box(2, 14, 3, 16, 16, 16), box(0, 14, 3, 2, 15, 16)),
            BANDSAW_BOTTOM_EAST = Shapes.or(box(0, 0, 0, 13, 2, 16), box(0, 2, 8, 12, 14, 14), box(5, 3, 2, 9, 7, 8), box(0, 14, 8, 3, 16, 14), box(3, 14, 0, 16, 16, 14), box(3, 14, 14, 16, 15, 16)),
            BANDSAW_BOTTOM_NORTH = Shapes.or(box(0, 0, 3, 16, 2, 16), box(8, 2, 4, 14, 14, 16), box(2, 3, 7, 8, 7, 11), box(8, 14, 13, 14, 16, 16), box(0, 14, 0, 14, 16, 13), box(14, 14, 0, 16, 15, 13)),
            BANDSAW_BOTTOM_WEST = Shapes.or(box(3, 0, 0, 16, 2, 16), box(4, 2, 2, 16, 14, 8), box(7, 3, 8, 11, 7, 14), box(13, 14, 2, 16, 16, 8), box(0, 14, 2, 13, 16, 16), box(0, 14, 0, 13, 15, 2)),

            BANDSAW_TOP_SOUTH = Shapes.or(box(2, 0, 3, 16, 3, 5), box(2, 0, 0, 8, 7, 3), box(2, 7, 0, 8, 16, 12)),
            BANDSAW_TOP_EAST = Shapes.or(box(3, 0, 0, 5, 3, 14), box(0, 0, 8, 3, 7, 14), box(0, 7, 8, 12, 16, 14)),
            BANDSAW_TOP_NORTH = Shapes.or(box(0, 0, 11, 14, 3, 13), box(8, 0, 13, 14, 7, 16), box(8, 7, 4, 14, 16, 16)),
            BANDSAW_TOP_WEST = Shapes.or(box(11, 0, 2, 13, 3, 16), box(13, 0, 2, 16, 7, 8), box(4, 7, 2, 16, 16, 8)),

            BANDSAW_SOUTH = Shapes.or(BANDSAW_BOTTOM_SOUTH, BANDSAW_TOP_SOUTH.move(0, 1, 0)),
            BANDSAW_EAST = Shapes.or(BANDSAW_BOTTOM_EAST, BANDSAW_TOP_EAST.move(0, 1, 0)),
            BANDSAW_NORTH = Shapes.or(BANDSAW_BOTTOM_NORTH, BANDSAW_TOP_NORTH.move(0, 1, 0)),
            BANDSAW_WEST = Shapes.or(BANDSAW_BOTTOM_WEST, BANDSAW_TOP_WEST.move(0, 1, 0));
    
    static VoxelShape getBottomShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> BANDSAW_BOTTOM_SOUTH;
            case WEST -> BANDSAW_BOTTOM_WEST;
            case NORTH -> BANDSAW_BOTTOM_NORTH;
            case EAST -> BANDSAW_BOTTOM_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    static VoxelShape getTopShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> BANDSAW_TOP_SOUTH;
            case WEST -> BANDSAW_TOP_WEST;
            case NORTH -> BANDSAW_TOP_NORTH;
            case EAST -> BANDSAW_TOP_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }
    
    static final ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> FULL_SHAPES = buildFullShapes();

    private static ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> buildFullShapes() {
        ImmutableMap.Builder<Direction, ImmutableMap<Boolean, VoxelShape>> builder = ImmutableMap.builder();
        builder.put(Direction.SOUTH, getMovedFullShapesForFacing(BANDSAW_SOUTH));
        builder.put(Direction.EAST, getMovedFullShapesForFacing(BANDSAW_EAST));
        builder.put(Direction.NORTH, getMovedFullShapesForFacing(BANDSAW_NORTH));
        builder.put(Direction.WEST, getMovedFullShapesForFacing(BANDSAW_WEST));
        return builder.build();
    }

    private static ImmutableMap<Boolean, VoxelShape> getMovedFullShapesForFacing(VoxelShape fullShape) {
        ImmutableMap.Builder<Boolean, VoxelShape> movedShapes = ImmutableMap.builder();
        for (boolean bottom : new boolean[]{true, false}) {
            int yOffset = bottom ? 0 : -1;
            VoxelShape movedShape = fullShape.move(0, yOffset, 0);
            movedShapes.put(bottom, movedShape);
        }
        return movedShapes.build();
    }

}
