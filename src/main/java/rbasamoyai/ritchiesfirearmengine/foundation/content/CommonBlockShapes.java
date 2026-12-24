package rbasamoyai.ritchiesfirearmengine.foundation.content;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CommonBlockShapes {

    public static final VoxelShape
            TABLE_TOP = Block.box(0, 12, 0, 16, 16, 16),
            TABLE_LEG_NW = Block.box(1, 0, 1, 5, 12, 5),
            TABLE_LEG_SW = Block.box(1, 0, 11, 5, 12, 15),
            TABLE_LEG_SE = Block.box(11, 0, 11, 15, 12, 15),
            TABLE_LEG_NE = Block.box(11, 0, 1, 15, 12, 5),
            TABLE_LEFT_SOUTH = Shapes.or(TABLE_TOP, TABLE_LEG_SW, TABLE_LEG_NW),
            TABLE_LEFT_EAST = Shapes.or(TABLE_TOP, TABLE_LEG_SE, TABLE_LEG_SW),
            TABLE_LEFT_NORTH = Shapes.or(TABLE_TOP, TABLE_LEG_NE, TABLE_LEG_SE),
            TABLE_LEFT_WEST = Shapes.or(TABLE_TOP, TABLE_LEG_NW, TABLE_LEG_NE);

    public static VoxelShape getTwoWideTableHalfShape(Direction direction, boolean left) {
        direction = getTableHalfDirectionForShape(direction, left);
        return switch (direction) {
            case SOUTH -> TABLE_LEFT_SOUTH;
            case WEST -> TABLE_LEFT_WEST;
            case NORTH -> TABLE_LEFT_NORTH;
            case EAST -> TABLE_LEFT_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    private static Direction getTableHalfDirectionForShape(Direction direction, boolean left) {
        return left ? direction : direction.getOpposite();
    }

    public static final VoxelShape
            TABLE_TWO_WIDE_SOUTH = Shapes.or(TABLE_LEFT_SOUTH, TABLE_LEFT_NORTH.move(1, 0, 0)),
            TABLE_TWO_WIDE_EAST = Shapes.or(TABLE_LEFT_EAST, TABLE_LEFT_WEST.move(0, 0, -1)),
            TABLE_TWO_WIDE_NORTH = Shapes.or(TABLE_LEFT_NORTH, TABLE_LEFT_SOUTH.move(-1, 0, 0)),
            TABLE_TWO_WIDE_WEST = Shapes.or(TABLE_LEFT_WEST, TABLE_LEFT_EAST.move(0, 0, 1));

    public static VoxelShape getTwoWideTableShape(Direction direction, boolean left) {
        direction = getTableHalfDirectionForShape(direction, left);
        return switch (direction) {
            case SOUTH -> TABLE_TWO_WIDE_SOUTH;
            case WEST -> TABLE_TWO_WIDE_WEST;
            case NORTH -> TABLE_TWO_WIDE_NORTH;
            case EAST -> TABLE_TWO_WIDE_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

}
