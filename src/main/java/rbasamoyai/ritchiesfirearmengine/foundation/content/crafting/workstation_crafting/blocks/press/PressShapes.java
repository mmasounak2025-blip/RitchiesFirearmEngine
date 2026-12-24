package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.press;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.Block.box;

public class PressShapes {
    
    static final VoxelShape
            PRESS_BOTTOM_NORTH_SOUTH = Shapes.or(box(0, 0, 4, 16, 8, 12), box(14, 8, 4, 16, 16, 12), box(0, 8, 4, 2, 16, 12), box(2, 15, 4, 14, 16, 12)),
            PRESS_BOTTOM_EAST_WEST = Shapes.or(box(4, 0, 0, 12, 8, 16), box(4, 8, 0, 12, 16, 2), box(4, 8, 14, 12, 16, 16), box(4, 15, 2, 12, 16, 14)),

            PRESS_TOP_NORTH_SOUTH = Shapes.or(box(0, 0, 4, 16, 8, 12), box(6, 8, 6, 10, 12, 10)),
            PRESS_TOP_EAST_WEST = Shapes.or(box(4, 0, 0, 12, 8, 16), box(6, 8, 6, 10, 12, 10)),

            PRESS_NORTH_SOUTH = Shapes.or(PRESS_BOTTOM_NORTH_SOUTH, PRESS_TOP_NORTH_SOUTH.move(0, 1, 0)),
            PRESS_EAST_WEST = Shapes.or(PRESS_BOTTOM_EAST_WEST, PRESS_TOP_EAST_WEST.move(0, 1, 0));
    
    static VoxelShape getBottomShape(Direction direction) {
        Direction.Axis axis = direction.getAxis();
        return switch (axis) {
            case X -> PRESS_BOTTOM_EAST_WEST;
            case Z -> PRESS_BOTTOM_NORTH_SOUTH;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    static VoxelShape getTopShape(Direction direction) {
        Direction.Axis axis = direction.getAxis();
        return switch (axis) {
            case X -> PRESS_TOP_EAST_WEST;
            case Z -> PRESS_TOP_NORTH_SOUTH;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }
    
    static final ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> FULL_SHAPES = buildFullShapes();

    private static ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> buildFullShapes() {
        ImmutableMap.Builder<Direction, ImmutableMap<Boolean, VoxelShape>> builder = ImmutableMap.builder();
        builder.put(Direction.SOUTH, getMovedFullShapesForFacing(PRESS_NORTH_SOUTH));
        builder.put(Direction.EAST, getMovedFullShapesForFacing(PRESS_EAST_WEST));
        builder.put(Direction.NORTH, getMovedFullShapesForFacing(PRESS_NORTH_SOUTH));
        builder.put(Direction.WEST, getMovedFullShapesForFacing(PRESS_EAST_WEST));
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
