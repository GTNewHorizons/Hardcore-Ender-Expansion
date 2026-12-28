package chylex.hee.system.collections.weight;

public class ObjectWeightPair<T> implements IWeightProvider {

    public static <T> ObjectWeightPair<T> of(T object, int weight) {
        return new ObjectWeightPair<>(object, weight);
    }

    private final T object;
    private final int weight;

    private ObjectWeightPair(T object, int weight) {
        this.object = object;
        this.weight = weight;
    }

    public T getObject() {
        return object;
    }

    @Override
    public int getWeight() {
        return weight;
    }
}
