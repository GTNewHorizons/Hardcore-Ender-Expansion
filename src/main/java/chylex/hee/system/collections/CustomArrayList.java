package chylex.hee.system.collections;

import java.util.ArrayList;

public class CustomArrayList<T> extends ArrayList<T> {

    public boolean addAll(T[] objArray) {
        for (T element : objArray) super.add(element);
        return true;
    }
}
