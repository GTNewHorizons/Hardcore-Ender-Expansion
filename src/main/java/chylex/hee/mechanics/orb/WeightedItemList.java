package chylex.hee.mechanics.orb;

import chylex.hee.system.collections.WeightedList;

public class WeightedItemList extends WeightedList<WeightedItem> {

    private static final long serialVersionUID = -5274470224046379374L;

    @Override
    public boolean add(WeightedItem weightedItem) {
        for (int a = 0, size = size(); a < size; a++) {
            WeightedItem item = get(a);

            if (item.getItem() == weightedItem.getItem()) {
                remove(a);

                if (item.getWeight() > weightedItem.getWeight()) weightedItem.setWeight(item.getWeight());
                weightedItem.combineDamageValues(item);

                break;
            }
        }

        boolean added = super.add(weightedItem);
        recalculateWeight();
        return added;
    }
}
