package chylex.hee.entity.boss.dragon.attacks.special;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import chylex.hee.entity.boss.EntityBossDragon;
import chylex.hee.entity.boss.dragon.attacks.special.event.DamageTakenEvent;
import chylex.hee.entity.boss.dragon.attacks.special.event.TargetPositionSetEvent;
import chylex.hee.entity.boss.dragon.attacks.special.event.TargetSetEvent;
import chylex.hee.proxy.ModCommonProxy;
import chylex.hee.system.commands.DebugBoard;
import chylex.hee.system.util.DragonUtil;
import gnu.trove.map.hash.TObjectByteHashMap;

public class DragonAttackDefault extends DragonSpecialAttackBase {

    private static final double OVERRIDE_TARGET_REACHED_DISTANCE_SQ = 27D;

    private static final int INITIAL_TARGET_COOLDOWN = 70;
    private static final int TARGET_CHANCE_BASE = 260;
    private static final int STEALTH_CHECK_INTERVAL = 20;

    private static final int INITIAL_TARGET_TIMER = 100;
    private static final int BASE_TARGET_TIMER = 150;
    private static final int TARGET_TIMER_VARIANCE = 40;

    private byte targetCooldown;
    private int nextTargetTimer = INITIAL_TARGET_TIMER;
    private EntityPlayer overrideTarget;
    private boolean isOverriding;

    private final TObjectByteHashMap<UUID> seesDragon = new TObjectByteHashMap<>();
    private byte seesCheck;
    private boolean stealthInProgress;

    public DragonAttackDefault(EntityBossDragon dragon, int attackId) {
        super(dragon, attackId, -1);
    }

    @Override
    public void init() {
        super.init();
        targetCooldown = INITIAL_TARGET_COOLDOWN;
    }

    @Override
    public void update() {
        tick++;

        /*
         * TARGET PICKING
         */

        if (!stealthInProgress && dragon.target == null && (targetCooldown == 0 || --targetCooldown == 0)) {
            int healthPerc = dragon.attacks.getHealthPercentage();
            int viablePlayers = dragon.attacks.getViablePlayers().size();
            int attackChance = Math.min(
                    170,
                    (dragon.angryStatus ? 45 : 5) + getDifficulty() * 5
                            + Math.min(viablePlayers, 5) * 14
                            + (ModCommonProxy.opMobs ? 10 : 0)
                            + (50 - (healthPerc >> 1)));

            if ((nextTargetTimer < 80 && rand.nextInt(TARGET_CHANCE_BASE - attackChance) == 0) || nextTargetTimer <= 0
                    || --nextTargetTimer <= 0) {
                nextTargetTimer = BASE_TARGET_TIMER + rand.nextInt(TARGET_TIMER_VARIANCE)
                        + (healthPerc >> 2)
                        + (dragon.angryStatus ? 0 : 35)
                        - getDifficulty() * 6
                        - Math.min(dragon.worldObj.playerEntities.size(), 5) * 5;
                dragon.trySetTarget(dragon.attacks.getRandomPlayer());
            }

            DebugBoard.updateValue("TargetChance", TARGET_CHANCE_BASE - attackChance);
            DebugBoard.updateValue("NextTargetTimer", nextTargetTimer);
        }

        /*
         * STEALTH
         */

        if (!dragon.angryStatus) {
            if (!stealthInProgress && ++seesCheck > STEALTH_CHECK_INTERVAL && dragon.target == null) {
                for (EntityPlayer player : (List<EntityPlayer>) dragon.worldObj.playerEntities) {
                    UUID id = player.getUniqueID();

                    if (isTargetPositionVisible(dragon, player)
                            && seesDragon.adjustOrPutValue(id, (byte) 1, (byte) 1) > 4 + (getDifficulty() >> 1)) {
                        overrideTarget = player;
                        isOverriding = stealthInProgress = true;
                        seesDragon.clear();
                        break;
                    } else seesDragon.remove(id);
                }

                seesCheck = 0;
            } else if (stealthInProgress && overrideTarget != null
                    && seesCheck % 3 == 0
                    && dragon.dragonPartHead.getDistanceSqToEntity(overrideTarget)
                            < OVERRIDE_TARGET_REACHED_DISTANCE_SQ) {
                                dragon.attacks.biteClosePlayers();
                                isOverriding = stealthInProgress = false;
                                overrideTarget = null;
                                dragon.rewards.addHandicap(0.3F, false);
                            }
        } else stealthInProgress = false;

        if (stealthInProgress && !isPassiveAttackDisabled(EntityBossDragon.ATTACK_FIREBALL))
            setDisabledPassiveAttacks(EntityBossDragon.ATTACK_FIREBALL);
        else if (!stealthInProgress && isPassiveAttackDisabled(EntityBossDragon.ATTACK_FIREBALL))
            setDisabledPassiveAttacks();
    }

    @Override
    public boolean canStart() {
        return false;
    }

    private boolean isTargetPositionVisible(EntityLivingBase target, EntityLivingBase vision) {
        return DragonUtil.canEntitySeePoint(vision, target.posX, target.posY, target.posZ, 16F);
    }

    @Override
    public boolean hasEnded() {
        return true;
    }

    @Override
    public void onDamageTakenEvent(DamageTakenEvent event) {
        super.onDamageTakenEvent(event);
        nextTargetTimer -= event.damage;
    }

    @Override
    public int getNextAttackTimer() {
        return (220 + rand.nextInt(70) + ((4 - getDifficulty()) * 15));
    }

    @Override
    public float overrideMovementSpeed() {
        return dragon.target != null ? 1.5F : 1F;
    }

    @Override
    public float overrideWingSpeed() {
        return 1F;
    }

    @Override
    public void onTargetSetEvent(TargetSetEvent event) {
        if (isOverriding) event.newTarget = overrideTarget;
    }

    @Override
    public void onTargetPositionSetEvent(TargetPositionSetEvent event) {
        if (isOverriding) event.cancel();
    }
}
