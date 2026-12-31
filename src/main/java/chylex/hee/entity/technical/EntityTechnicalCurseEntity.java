package chylex.hee.entity.technical;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import chylex.hee.HardcoreEnderExpansion;
import chylex.hee.mechanics.curse.CurseEvents;
import chylex.hee.mechanics.curse.CurseType;
import chylex.hee.mechanics.curse.CurseType.EnumCurseUse;
import chylex.hee.mechanics.curse.ICurseCaller;
import chylex.hee.system.util.MathUtil;

public class EntityTechnicalCurseEntity extends EntityTechnicalBase implements ICurseCaller {

    private static final double MAX_PARTICLE_DISTANCE = 32D;
    private static final double PARTICLE_DENSITY_THRESHOLD = 16D;

    private static final int CURSE_TYPE_WATCHER_ID = 16;
    private static final int TARGET_WIDTH_WATCHER_ID = 17;
    private static final int TARGET_HEIGHT_WATCHER_ID = 18;

    private static final int INITIAL_UPDATE_DURATION = 20;

    private CurseType curseType;
    private boolean eternal;
    private byte usesLeft;
    private UUID targetID;
    private EntityLivingBase target;
    private float targetWidth, targetHeight;

    public EntityTechnicalCurseEntity(World world) {
        super(world);
    }

    public EntityTechnicalCurseEntity(World world, EntityLivingBase target, CurseType type, boolean eternal) {
        super(world);
        setPosition(target.posX, target.posY, target.posZ);
        this.curseType = type;
        this.eternal = eternal;
        this.usesLeft = (byte) (target instanceof EntityPlayer
                ? ((eternal ? 2 : 1) * type.getUses(EnumCurseUse.PLAYER, rand))
                : (eternal ? -1 : type.getUses(EnumCurseUse.ENTITY, rand)));
        this.targetID = target.getUniqueID();
        this.target = target;
    }

    @Override
    protected void entityInit() {
        dataWatcher.addObject(CURSE_TYPE_WATCHER_ID, Byte.valueOf((byte) 0));
        dataWatcher.addObject(TARGET_WIDTH_WATCHER_ID, 0F);
        dataWatcher.addObject(TARGET_HEIGHT_WATCHER_ID, 0F);
    }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) {
            updateClientEffects();
            return;
        } else if (ticksExisted == 1) dataWatcher.updateObject(CURSE_TYPE_WATCHER_ID, (byte) (curseType.damage + 1));

        if (target != null) {
            if (MathUtil.floatEquals(targetWidth, 0F)) {
                dataWatcher.updateObject(TARGET_WIDTH_WATCHER_ID, targetWidth = target.width);
                dataWatcher.updateObject(TARGET_HEIGHT_WATCHER_ID, targetHeight = target.height);
            }

            if (target.dimension != dimension) {
                setPosition(target.posX, target.posY, target.posZ);
                travelToDimension(target.dimension);
                return;
            } else if (target.isDead) setDead();

            setPosition(target.posX, target.posY, target.posZ);

            if (curseType.handler.tickEntity(target, this) && usesLeft != -1
                    && (--usesLeft <= 0 || (CurseEvents.hasAmulet(target) && --usesLeft <= 0))) {
                curseType.handler.end(target, this);
                setDead();
            }
        } else if (ticksExisted < INITIAL_UPDATE_DURATION) {
            for (Entity entity : (List<Entity>) worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox)) {
                if (entity.getUniqueID().equals(targetID) && entity instanceof EntityLivingBase) {
                    target = (EntityLivingBase) entity;
                    break;
                }
            }
        } else setDead();
    }

    private void updateClientEffects() {
        if (curseType == null) {
            curseType = CurseType.getFromDamage(dataWatcher.getWatchableObjectByte(CURSE_TYPE_WATCHER_ID) - 1);

            if (curseType != null) {
                targetWidth = dataWatcher.getWatchableObjectFloat(TARGET_WIDTH_WATCHER_ID);
                targetHeight = dataWatcher.getWatchableObjectFloat(TARGET_HEIGHT_WATCHER_ID);
            }
        }

        if (curseType != null) {
            double dist = HardcoreEnderExpansion.proxy.getClientSidePlayer().getDistanceToEntity(this);
            if (dist > MAX_PARTICLE_DISTANCE) return;

            if (rand.nextInt(dist > PARTICLE_DENSITY_THRESHOLD ? 3 : 2) == 0) HardcoreEnderExpansion.fx.curse(
                    worldObj,
                    posX + (rand.nextDouble() - 0.5D) * targetWidth * 1.5D,
                    posY + rand.nextDouble() * targetHeight,
                    posZ + (rand.nextDouble() - 0.5D) * targetWidth * 1.5D,
                    curseType);
        }
    }

    public boolean compareTarget(EntityLivingBase entity) {
        return entity == target;
    }

    @Override
    public void onPurify() {
        if (curseType != null && target != null) curseType.handler.end(target, this);
    }

    @Override
    public Entity getEntity() {
        return this;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setByte("curse", curseType.damage);
        nbt.setBoolean("eternal", eternal);
        nbt.setByte("usesLeft", usesLeft);
        nbt.setLong("targ1", targetID.getLeastSignificantBits());
        nbt.setLong("targ2", targetID.getMostSignificantBits());
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        if ((curseType = CurseType.getFromDamage(nbt.getByte("curse"))) == null) setDead();
        eternal = nbt.getBoolean("eternal");
        usesLeft = nbt.getByte("usesLeft");
        targetID = new UUID(nbt.getLong("targ2"), nbt.getLong("targ1"));
    }
}
