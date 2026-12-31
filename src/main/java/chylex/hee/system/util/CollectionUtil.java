package chylex.hee.system.util;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedSet;
import java.util.TreeSet;

public final class CollectionUtil {

    public static <K, V extends Comparable<? super V>> SortedSet<Entry<K, V>> sortMapByValueAsc(Map<K, V> map) {
        SortedSet<Entry<K, V>> sorted = new TreeSet<>((e1, e2) -> {
            int comparison = e1.getValue().compareTo(e2.getValue());
            return comparison == 0 ? 1 : comparison;
        });

        for (Entry<K, V> entry : map.entrySet()) sorted.add(new SimpleEntry<>(entry));
        return sorted;
    }

    public static <K, V extends Comparable<? super V>> SortedSet<Entry<K, V>> sortMapByValueDesc(Map<K, V> map) {
        SortedSet<Entry<K, V>> sorted = new TreeSet<>((e1, e2) -> {
            int comparison = e2.getValue().compareTo(e1.getValue());
            return comparison == 0 ? 1 : comparison;
        });

        for (Entry<K, V> entry : map.entrySet()) sorted.add(new SimpleEntry<>(entry));
        return sorted;
    }

    @SafeVarargs
    public static <T> ArrayList<T> newList(T... elements) {
        ArrayList<T> list = new ArrayList<>(elements.length);
        Collections.addAll(list, elements);
        return list;
    }

    @SafeVarargs
    public static <T> ArrayList<T> newList(int capacity, T... elements) {
        ArrayList<T> list = new ArrayList<>(capacity);
        Collections.addAll(list, elements);
        return list;
    }

    private CollectionUtil() {}
}
