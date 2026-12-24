package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.Block.box;

public class MillShapes {
    
    static final VoxelShape
            MILL_BOTTOM_SOUTH = Shapes.or(box(2, 0, 0, 14, 2, 14), box(6, 2, 0, 10, 16, 4), box(7, 2, 9, 9, 9, 11), box(6, 7, 4, 10, 12, 16), box(5, 12, 7, 11, 14, 13), box(0, 14, 7, 16, 16, 13)),
            MILL_BOTTOM_EAST = Shapes.or(box(0, 0, 2, 14, 2, 14), box(0, 2, 6, 4, 16, 10), box(9, 2, 7, 11, 9, 9), box(4, 7, 6, 16, 12, 10), box(7, 12, 5, 13, 14, 11), box(7, 14, 0, 13, 16, 16)),
            MILL_BOTTOM_NORTH = Shapes.or(box(2, 0, 2, 14, 2, 16), box(6, 2, 12, 10, 16, 16), box(7, 2, 5, 9, 9, 7), box(6, 7, 0, 10, 12, 12), box(5, 12, 3, 11, 14, 9), box(0, 14, 3, 16, 16, 9)),
            MILL_BOTTOM_WEST = Shapes.or(box(2, 0, 2, 16, 2, 14), box(12, 2, 6, 16, 16, 10), box(5, 2, 7, 7, 9, 9), box(0, 7, 6, 12, 12, 10), box(3, 12, 5, 9, 14, 11), box(3, 14, 0, 9, 16, 16)),

            MILL_TOP_SOUTH = Shapes.or(box(6, 0, 0, 10, 5, 4), box(6.5, 5, 0, 9.5, 8, 11), box(6, 8, 8, 10, 10, 12), box(6, 10, 4, 10, 12, 12), box(6.5, 12, 4.5, 9.5, 16, 7.5)),
            MILL_TOP_EAST = Shapes.or(box(0, 0, 6, 4, 5, 10), box(0, 5, 6.5, 11, 8, 9.5), box(8, 8, 6, 12, 10, 10), box(4, 10, 6, 12, 12, 10), box(4.5, 12, 6.5, 7.5, 16, 9.5)),
            MILL_TOP_NORTH = Shapes.or(box(6, 0, 12, 10, 5, 16), box(6.5, 5, 5, 9.5, 8, 16), box(6, 8, 4, 10, 10, 8), box(6, 10, 4, 10, 12, 12), box(6.5, 12, 8.5, 9.5, 16, 11.5)),
            MILL_TOP_WEST = Shapes.or(box(12, 0, 6, 16, 5, 10), box(5, 5, 6.5, 16, 8, 9.5), box(4, 8, 6, 8, 10, 10), box(4, 10, 6, 12, 12, 10), box(8.5, 12, 6.5, 11.5, 16, 9.5)),

            MILL_SOUTH = Shapes.or(MILL_BOTTOM_SOUTH, MILL_TOP_SOUTH.move(0, 1, 0)),
            MILL_EAST = Shapes.or(MILL_BOTTOM_EAST, MILL_TOP_EAST.move(0, 1, 0)),
            MILL_NORTH = Shapes.or(MILL_BOTTOM_NORTH, MILL_TOP_NORTH.move(0, 1, 0)),
            MILL_WEST = Shapes.or(MILL_BOTTOM_WEST, MILL_TOP_WEST.move(0, 1, 0));
    
    static VoxelShape getBottomShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> MILL_BOTTOM_SOUTH;
            case WEST -> MILL_BOTTOM_WEST;
            case NORTH -> MILL_BOTTOM_NORTH;
            case EAST -> MILL_BOTTOM_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    static VoxelShape getTopShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> MILL_TOP_SOUTH;
            case WEST -> MILL_TOP_WEST;
            case NORTH -> MILL_TOP_NORTH;
            case EAST -> MILL_TOP_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }
    
    static final ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> FULL_SHAPES = buildFullShapes();

    private static ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> buildFullShapes() {
        ImmutableMap.Builder<Direction, ImmutableMap<Boolean, VoxelShape>> builder = ImmutableMap.builder();
        builder.put(Direction.SOUTH, getMovedFullShapesForFacing(MILL_SOUTH));
        builder.put(Direction.EAST, getMovedFullShapesForFacing(MILL_EAST));
        builder.put(Direction.NORTH, getMovedFullShapesForFacing(MILL_NORTH));
        builder.put(Direction.WEST, getMovedFullShapesForFacing(MILL_WEST));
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
