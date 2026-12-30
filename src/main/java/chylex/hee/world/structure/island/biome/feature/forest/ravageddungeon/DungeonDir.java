package chylex.hee.world.structure.island.biome.feature.forest.ravageddungeon;

import java.util.Random;

public enum DungeonDir {

    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    public static final DungeonDir[] values = values();

    public static DungeonDir random(Random rand) {
        return values[rand.nextInt(4)];
    }

    public final byte addX, addY;

    private DungeonDir(int addX, int addY) {
        this.addX = (byte) addX;
        this.addY = (byte) addY;
    }

    public DungeonDir reversed() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            default -> throw new IllegalStateException("Invalid Dir");
        };
    }

    public DungeonDir rotatedLeft() {
        return switch (this) {
            case UP -> LEFT;
            case LEFT -> DOWN;
            case DOWN -> RIGHT;
            case RIGHT -> UP;
            default -> throw new IllegalStateException("Invalid Dir");
        };
    }

    public DungeonDir rotatedRight() {
        return switch (this) {
            case UP -> RIGHT;
            case RIGHT -> DOWN;
            case DOWN -> LEFT;
            case LEFT -> UP;
            default -> throw new IllegalStateException("Invalid Dir");
        };
    }
}
