package chylex.hee.packets.server;

import net.minecraft.entity.player.EntityPlayerMP;

import chylex.hee.mechanics.compendium.events.CompendiumEvents;
import chylex.hee.packets.AbstractServerPacket;
import chylex.hee.system.achievements.AchievementManager;
import io.netty.buffer.ByteBuf;

public class S03SimpleEvent extends AbstractServerPacket {

    public enum EventType {
        OPEN_COMPENDIUM,
        OPEN_COMPENDIUM_HELP
    }

    private static final EventType[] EVENT_TYPES = EventType.values();

    private EventType type;

    public S03SimpleEvent() {}

    public S03SimpleEvent(EventType type) {
        this.type = type;
    }

    @Override
    public void write(ByteBuf buffer) {
        buffer.writeByte(type.ordinal());
    }

    @Override
    public void read(ByteBuf buffer) {
        byte typeId = buffer.readByte();
        if (typeId >= 0 && typeId < EVENT_TYPES.length) type = EVENT_TYPES[typeId];
    }

    @Override
    protected void handle(EntityPlayerMP player) {
        if (type == null) return;

        switch (type) {
            case OPEN_COMPENDIUM:
                player.addStat(AchievementManager.ENDER_COMPENDIUM, 1);
                break;
            case OPEN_COMPENDIUM_HELP:
                CompendiumEvents.getPlayerData(player).setSeenHelp();
                break;
        }
    }
}
