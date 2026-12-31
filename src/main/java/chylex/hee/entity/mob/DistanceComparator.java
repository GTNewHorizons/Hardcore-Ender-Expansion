package chylex.hee.entity.mob;

import java.util.Comparator;

import net.minecraft.entity.Entity;

class DistanceComparator<T extends Entity> implements Comparator<T> {

    private final Entity source;

    public DistanceComparator(Entity source) {
        this.source = source;
    }

    @Override
    public int compare(T e1, T e2) {
        return ((Float) e1.getDistanceToEntity(source)).compareTo(e2.getDistanceToEntity(source));
    }
}
