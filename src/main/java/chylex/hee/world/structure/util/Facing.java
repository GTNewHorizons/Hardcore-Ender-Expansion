package chylex.hee.world.structure.util;

public enum Facing {

    DOWN,
    UP,
    NORTH_NEGZ,
    SOUTH_POSZ,
    WEST_NEGX,
    EAST_POSX;

    public int get4Directional() {
        return this == SOUTH_POSZ ? 0 : this == WEST_NEGX ? 1 : this == NORTH_NEGZ ? 2 : this == EAST_POSX ? 3 : -1;
    }

    public int get6Directional() {
        return this == DOWN ? 0
                : this == UP ? 1 : this == NORTH_NEGZ ? 2 : this == SOUTH_POSZ ? 3 : this == WEST_NEGX ? 4 : 5;
    }

    public int getStairs() {
        return this == EAST_POSX ? 0 : this == WEST_NEGX ? 1 : this == SOUTH_POSZ ? 2 : 3;
    }

    public int getSkull() {
        return this == NORTH_NEGZ ? 2 : this == SOUTH_POSZ ? 3 : this == EAST_POSX ? 4 : 5;
    }

    public int getAnvil() {
        return this == NORTH_NEGZ || this == SOUTH_POSZ ? 0 : 1;
    }

    public Facing getRotatedLeft() {
        return switch (this) {
            case NORTH_NEGZ -> EAST_POSX;
            case EAST_POSX -> SOUTH_POSZ;
            case SOUTH_POSZ -> WEST_NEGX;
            case WEST_NEGX -> NORTH_NEGZ;
            default -> this;
        };
    }

    public Facing getRotatedRight() {
        return switch (this) {
            case NORTH_NEGZ -> WEST_NEGX;
            case WEST_NEGX -> SOUTH_POSZ;
            case SOUTH_POSZ -> EAST_POSX;
            case EAST_POSX -> NORTH_NEGZ;
            default -> this;
        };
    }

    public Facing getReversed() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH_NEGZ -> SOUTH_POSZ;
            case SOUTH_POSZ -> NORTH_NEGZ;
            case WEST_NEGX -> EAST_POSX;
            case EAST_POSX -> WEST_NEGX;
            default -> this;
        };
    }

    public static Facing from4Directional(int index) {
        return index == 0 ? SOUTH_POSZ
                : index == 1 ? WEST_NEGX : index == 2 ? NORTH_NEGZ : index == 3 ? EAST_POSX : null;
    }
}
