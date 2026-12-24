package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.Optional;

public enum LathePart implements StringRepresentable {
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    TOP_LEFT,
    TOP_RIGHT;

    public static final LathePart[] BOTTOM_LEFT_NEIGHBORS = new LathePart[]{BOTTOM_RIGHT, TOP_LEFT, TOP_RIGHT};

    private final String name = this.name().toLowerCase(Locale.ROOT);

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public boolean isBottom() {
        return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
    }

    public boolean isLeft() {
        return this == BOTTOM_LEFT || this == TOP_LEFT;
    }

    public BlockPos getOffsetBlockPosFrom(BlockPos pos, LathePart fromLathePart, Direction facingDirection) {
        Vec3i offset = this.getOffsetFrom(fromLathePart, facingDirection);
        return pos.offset(offset);
    }

    public Vec3i getOffsetFrom(LathePart fromLathePart, Direction facingDirection) {
        if (this == fromLathePart)
            return Vec3i.ZERO;
        Vec3i totalOffset = this.getVerticalOffsetFrom(fromLathePart);
        return totalOffset.offset(this.getHorizontalOffsetFrom(fromLathePart, facingDirection));
    }

    public Vec3i getVerticalOffsetFrom(LathePart fromLathePart) {
        return this.getVerticalDirectionFrom(fromLathePart).map(Direction::getNormal).orElse(Vec3i.ZERO);
    }

    public Optional<Direction> getVerticalDirectionFrom(LathePart fromLathePart) {
        if (this.isBottom() == fromLathePart.isBottom())
            return Optional.empty();
        Direction dir = fromLathePart.getNaturalVerticalNeighborDirection();
        return Optional.of(dir);
    }

    public Vec3i getHorizontalOffsetFrom(LathePart fromLathePart, Direction facingDirection) {
        return this.getHorizontalDirectionFrom(fromLathePart, facingDirection).map(Direction::getNormal).orElse(Vec3i.ZERO);
    }

    public Optional<Direction> getHorizontalDirectionFrom(LathePart fromLathePart, Direction facingDirection) {
        if (this.isLeft() == fromLathePart.isLeft())
            return Optional.empty();
        Direction dir = fromLathePart.getNaturalHorizontalNeighborDirection(facingDirection);
        return Optional.of(dir);
    }

    public Direction getNaturalVerticalNeighborDirection() {
        return this.isBottom() ? Direction.UP : Direction.DOWN;
    }

    public Direction getNaturalHorizontalNeighborDirection(Direction facingDirection) {
        return this.isLeft() ? facingDirection.getCounterClockWise() : facingDirection.getClockWise();
    }
}
