package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.Block.box;

public class PowerHammerShapes {
    
    static final VoxelShape
            POWER_HAMMER_BOTTOM_SOUTH = Shapes.or(box(4, 2, 0, 12, 8, 13), box(2, 0, 0, 14, 2, 14), box(5.5, 8, 6.5, 10.5, 10, 11.5), box(4, 8, 0, 12, 16, 5)),
            POWER_HAMMER_BOTTOM_EAST = Shapes.or(box(0, 2, 4, 13, 8, 12), box(0, 0, 2, 14, 2, 14), box(6.5, 8, 5.5, 11.5, 10, 10.5), box(0, 8, 4, 5, 16, 12)),
            POWER_HAMMER_BOTTOM_NORTH = Shapes.or(box(4, 2, 3, 12, 8, 16), box(2, 0, 2, 14, 2, 16), box(5.5, 8, 4.5, 10.5, 10, 9.5), box(4, 8, 11, 12, 16, 16)),
            POWER_HAMMER_BOTTOM_WEST = Shapes.or(box(3, 2, 4, 16, 8, 12), box(2, 0, 2, 16, 2, 14), box(4.5, 8, 5.5, 9.5, 10, 10.5), box(11, 8, 4, 16, 16, 12)),

            POWER_HAMMER_TOP_SOUTH = Shapes.or(box(4, 0, 0, 12, 5, 5), box(6.5, 1, 7.5, 9.5, 12, 10.5), box(5, 5, 1, 11, 16, 12)),
            POWER_HAMMER_TOP_EAST = Shapes.or(box(0, 0, 4, 5, 5, 12), box(7.5, 1, 6.5, 10.5, 12, 9.5), box(1, 5, 5, 12, 16, 11)),
            POWER_HAMMER_TOP_NORTH = Shapes.or(box(4, 0, 11, 12, 5, 16), box(6.5, 1, 5.5, 9.5, 12, 8.5), box(5, 5, 4, 11, 16, 15)),
            POWER_HAMMER_TOP_WEST = Shapes.or(box(11, 0, 4, 16, 5, 12), box(5.5, 1, 6.5, 8.5, 12, 9.5), box(4, 5, 5, 15, 16, 11)),

            POWER_HAMMER_SOUTH = Shapes.or(POWER_HAMMER_BOTTOM_SOUTH, POWER_HAMMER_TOP_SOUTH.move(0, 1, 0)),
            POWER_HAMMER_EAST = Shapes.or(POWER_HAMMER_BOTTOM_EAST, POWER_HAMMER_TOP_EAST.move(0, 1, 0)),
            POWER_HAMMER_NORTH = Shapes.or(POWER_HAMMER_BOTTOM_NORTH, POWER_HAMMER_TOP_NORTH.move(0, 1, 0)),
            POWER_HAMMER_WEST = Shapes.or(POWER_HAMMER_BOTTOM_WEST, POWER_HAMMER_TOP_WEST.move(0, 1, 0));
    
    static VoxelShape getBottomShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> POWER_HAMMER_BOTTOM_SOUTH;
            case WEST -> POWER_HAMMER_BOTTOM_WEST;
            case NORTH -> POWER_HAMMER_BOTTOM_NORTH;
            case EAST -> POWER_HAMMER_BOTTOM_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    static VoxelShape getTopShape(Direction direction) {
        return switch (direction) {
            case SOUTH -> POWER_HAMMER_TOP_SOUTH;
            case WEST -> POWER_HAMMER_TOP_WEST;
            case NORTH -> POWER_HAMMER_TOP_NORTH;
            case EAST -> POWER_HAMMER_TOP_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }
    
    static final ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> FULL_SHAPES = buildFullShapes();

    private static ImmutableMap<Direction, ImmutableMap<Boolean, VoxelShape>> buildFullShapes() {
        ImmutableMap.Builder<Direction, ImmutableMap<Boolean, VoxelShape>> builder = ImmutableMap.builder();
        builder.put(Direction.SOUTH, getMovedFullShapesForFacing(POWER_HAMMER_SOUTH));
        builder.put(Direction.EAST, getMovedFullShapesForFacing(POWER_HAMMER_EAST));
        builder.put(Direction.NORTH, getMovedFullShapesForFacing(POWER_HAMMER_NORTH));
        builder.put(Direction.WEST, getMovedFullShapesForFacing(POWER_HAMMER_WEST));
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
