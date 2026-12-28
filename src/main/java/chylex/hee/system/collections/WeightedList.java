package chylex.hee.system.collections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Random;

import chylex.hee.HardcoreEnderExpansion;
import chylex.hee.system.collections.weight.IWeightProvider;
import chylex.hee.system.collections.weight.ObjectWeightPair;
import chylex.hee.system.commands.HeeDebugCommand.HeeTest;
import gnu.trove.map.hash.TObjectIntHashMap;

public class WeightedList<T extends IWeightProvider> extends ArrayList<T> {

    private static final long serialVersionUID = -382485527777212023L;

    protected int totalWeight;

    public WeightedList(T... weightedItems) {
        addAll(weightedItems);
    }

    public WeightedList(WeightedList<T> weightedItemCollection) {
        this.addAll(weightedItemCollection);
    }

    @Override
    public boolean add(T element) {
        totalWeight += element.getWeight();
        return super.add(element);
    }

    public WeightedList<T> addAll(T[] objArray) {
        for (T element : objArray) super.add(element);
        recalculateWeight();
        return this;
    }

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        boolean changed = super.addAll(collection);
        recalculateWeight();
        return changed;
    }

    @Override
    public T remove(int index) {
        T is = super.remove(index);
        totalWeight -= is.getWeight();
        return is;
    }

    @Override
    public boolean remove(Object o) {
        boolean changed = super.remove(o);
        if (changed) {
            totalWeight -= ((IWeightProvider) o).getWeight();
        }
        return changed;
    }

    public void recalculateWeight() {
        totalWeight = 0;
        for (T element : this) totalWeight += element.getWeight();
    }

    public T getRandomItem(Random rand) {
        if (totalWeight == 0) return null;
        int i = rand.nextInt(totalWeight);

        for (T element : this) {
            i -= element.getWeight();
            if (i < 0) return element;
        }

        return null;
    }

    public T removeRandomItem(Random rand) {
        T item = getRandomItem(rand);
        this.remove(item);
        return item;
    }

    public static final HeeTest $debugTest = new HeeTest() {

        @Override
        public void run(String... args) {
            WeightedList<ObjectWeightPair<String>> list = new WeightedList<>();
            list.addAll(
                    Arrays.asList(
                            ObjectWeightPair.of("A", 50),
                            ObjectWeightPair.of("B", 25),
                            ObjectWeightPair.of("C", 10),
                            ObjectWeightPair.of("D", 5),
                            ObjectWeightPair.of("E", 5),
                            ObjectWeightPair.of("F", 1)));

            TObjectIntHashMap<String> freq = new TObjectIntHashMap<>();
            for (int a = 0; a < 5000; a++) freq.adjustOrPutValue(list.getRandomItem(world.rand).getObject(), 1, 1);

            for (String key : freq.keySet()) HardcoreEnderExpansion.notifications.report(key + " ... " + freq.get(key));
        }
    };
}
