package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.ritchiesfirearmengine.foundation.content.CommonBlockShapes;

public class LatheShapes {
    
    static final VoxelShape
            LATHE_TOP_LEFT_SOUTH = Shapes.or(Block.box(1, 0, 4, 7, 11, 12), Block.box(7, 0, 4, 16, 2, 12), Block.box(7, 2, 6, 13, 4, 11), Block.box(13, 2, 5, 16, 5, 12), Block.box(7, 6, 6, 9, 10, 10)),
            LATHE_TOP_LEFT_EAST = Shapes.or(Block.box(4, 0, 9, 12, 11, 15), Block.box(4, 0, 0, 12, 2, 9), Block.box(6, 2, 3, 11, 4, 9), Block.box(5, 2, 0, 12, 5, 3), Block.box(6, 6, 7, 10, 10, 9)),
            LATHE_TOP_LEFT_NORTH = Shapes.or(Block.box(9, 0, 4, 15, 11, 12), Block.box(0, 0, 4, 9, 2, 12), Block.box(3, 2, 5, 9, 4, 10), Block.box(0, 2, 4, 3, 5, 11), Block.box(7, 6, 6, 9, 10, 10)),
            LATHE_TOP_LEFT_WEST = Shapes.or(Block.box(4, 0, 1, 12, 11, 7), Block.box(4, 0, 7, 12, 2, 16), Block.box(5, 2, 7, 10, 4, 13), Block.box(4, 2, 13, 11, 5, 16), Block.box(6, 6, 7, 10, 10, 9)),

            LATHE_TOP_RIGHT_SOUTH = Shapes.or(Block.box(0, 0, 4, 16, 2, 12), Block.box(0, 2, 5, 4, 5, 12), Block.box(4, 2, 6, 15, 4, 11), Block.box(9, 4, 7, 14, 9, 9)),
            LATHE_TOP_RIGHT_EAST = Shapes.or(Block.box(4, 0, 1, 12, 2, 16), Block.box(5, 2, 12, 12, 5, 16), Block.box(6, 2, 1, 11, 4, 12), Block.box(7, 4, 2, 9, 9, 7)),
            LATHE_TOP_RIGHT_NORTH = Shapes.or(Block.box(1, 0, 4, 16, 2, 12), Block.box(12, 2, 4, 16, 5, 11), Block.box(1, 2, 5, 12, 4, 10), Block.box(2, 4, 7, 7, 9, 9)),
            LATHE_TOP_RIGHT_WEST = Shapes.or(Block.box(4, 0, 0, 12, 2, 15), Block.box(4, 2, 0, 11, 5, 4), Block.box(5, 2, 4, 10, 4, 15), Block.box(7, 4, 9, 9, 9, 14)),

            LATHE_TOP_SOUTH = Shapes.or(LATHE_TOP_LEFT_SOUTH, LATHE_TOP_RIGHT_SOUTH.move(1, 0, 0)),
            LATHE_TOP_EAST = Shapes.or(LATHE_TOP_LEFT_EAST, LATHE_TOP_RIGHT_EAST.move(0, 0, -1)),
            LATHE_TOP_NORTH = Shapes.or(LATHE_TOP_LEFT_NORTH, LATHE_TOP_RIGHT_NORTH.move(-1, 0, 0)),
            LATHE_TOP_WEST = Shapes.or(LATHE_TOP_LEFT_WEST, LATHE_TOP_RIGHT_WEST.move(0, 0, 1));

    static final ImmutableMap<Direction, ImmutableMap<LathePart, VoxelShape>> FULL_SHAPES = buildFullShapes();

    private static ImmutableMap<Direction, ImmutableMap<LathePart, VoxelShape>> buildFullShapes() {
        ImmutableMap.Builder<Direction, ImmutableMap<LathePart, VoxelShape>> builder = ImmutableMap.builder();
        VoxelShape fullShapeSouth = joinLatheAndTable(LATHE_TOP_SOUTH, CommonBlockShapes.TABLE_TWO_WIDE_SOUTH);
        builder.put(Direction.SOUTH, getMovedFullShapesForFacing(fullShapeSouth, Direction.SOUTH));
        VoxelShape fullShapeEast = joinLatheAndTable(LATHE_TOP_EAST, CommonBlockShapes.TABLE_TWO_WIDE_EAST);
        builder.put(Direction.EAST, getMovedFullShapesForFacing(fullShapeEast, Direction.EAST));
        VoxelShape fullShapeNorth = joinLatheAndTable(LATHE_TOP_NORTH, CommonBlockShapes.TABLE_TWO_WIDE_NORTH);
        builder.put(Direction.NORTH, getMovedFullShapesForFacing(fullShapeNorth, Direction.NORTH));
        VoxelShape fullShapeWest = joinLatheAndTable(LATHE_TOP_WEST, CommonBlockShapes.TABLE_TWO_WIDE_WEST);
        builder.put(Direction.WEST, getMovedFullShapesForFacing(fullShapeWest, Direction.WEST));
        return builder.build();
    }

    private static VoxelShape joinLatheAndTable(VoxelShape lathe, VoxelShape table) {
        return Shapes.or(lathe.move(0, 1, 0), table);
    }

    private static ImmutableMap<LathePart, VoxelShape> getMovedFullShapesForFacing(VoxelShape fullShape, Direction facing) {
        ImmutableMap.Builder<LathePart, VoxelShape> movedShapes = ImmutableMap.builder();
        for (LathePart part : LathePart.values()) {
            Vec3i offset = LathePart.BOTTOM_LEFT.getOffsetFrom(part, facing);
            VoxelShape movedShape = fullShape.move(offset.getX(), offset.getY(), offset.getZ());
            movedShapes.put(part, movedShape);
        }
        return movedShapes.build();
    }

}
