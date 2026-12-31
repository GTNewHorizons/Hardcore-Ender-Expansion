package chylex.hee.mechanics.charms.handler;

import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.tuple.Pair;

import chylex.hee.mechanics.charms.CharmPouchInfo;
import chylex.hee.mechanics.charms.CharmRecipe;
import chylex.hee.mechanics.charms.CharmType;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gnu.trove.list.array.TFloatArrayList;

public final class CharmEventsClient {

    private static float[] getProp(String prop) {
        CharmPouchInfo info = CharmPouchHandlerClient.getActivePouch();
        if (info == null) return ArrayUtils.EMPTY_FLOAT_ARRAY;

        TFloatArrayList values = new TFloatArrayList(5);
        for (Pair<CharmType, CharmRecipe> entry : info.charms) {
            float value = entry.getRight().getProp(prop);
            if (value != -1) values.add(value);
        }

        return values.toArray();
    }

    private static float getPropPercentIncrease(String prop, float baseValue) {
        float finalValue = 0;
        for (float propertyValue : getProp(prop)) finalValue += (propertyValue * baseValue) - baseValue;
        return finalValue;
    }

    CharmEventsClient() {}

    /**
     * HASTE (CLIENT)
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBreakSpeed(BreakSpeed e) {
        // HASTE
        if (e.entity.worldObj.isRemote) e.newSpeed += getPropPercentIncrease("breakspd", e.originalSpeed);
    }
}
