package chylex.hee.entity.boss.dragon.attacks.special;

import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

import chylex.hee.entity.boss.EntityBossDragon;
import chylex.hee.entity.boss.dragon.attacks.special.event.TargetPositionSetEvent;
import chylex.hee.entity.boss.dragon.attacks.special.event.TargetSetEvent;
import chylex.hee.entity.boss.dragon.managers.DragonShotManager.ShotType;
import chylex.hee.proxy.ModCommonProxy;
import chylex.hee.system.util.MathUtil;

public class DragonAttackFireburst extends DragonSpecialAttackBase {

    private static final double FIREBURST_APPROACH_THRESHOLD = 90D;
    private static final double STOP_SHOOTING_THRESHOLD = 30D;

    private static final int INITIAL_WAIT_DURATION = 60;
    private static final int MAX_SEARCH_ATTEMPTS = 10;
    private static final int FINAL_WAIT_DURATION = 110;

    private Entity target;
    private byte shootTimer;
    private byte shotAmount;
    private byte runCounter;
    private byte waitTimer;
    private boolean ended;

    public DragonAttackFireburst(EntityBossDragon dragon, int attackId, int weight) {
        super(dragon, attackId, weight);
    }

    @Override
    public void init() {
        super.init();
        target = null;
        shootTimer = shotAmount = runCounter = waitTimer = 0;
        ended = false;
        dragon.target = null;
    }

    @Override
    public void update() {
        super.update();

        if (target == null || target.isDead) {
            if (waitTimer <= 0 || --waitTimer <= 0) {
                if ((target = dragon.attacks.getRandomPlayer()) == null) {
                    ended = true;
                } else {
                    if (MathUtil.distance(dragon.targetX - dragon.posX, dragon.targetZ - dragon.posZ) < 60D) {
                        target = null;
                        waitTimer = INITIAL_WAIT_DURATION;

                        double dist = 10D;
                        Vec3 vec = Vec3.createVectorHelper(dragon.motionX, 0D, dragon.motionZ).normalize();

                        for (int attempt = 0; attempt < MAX_SEARCH_ATTEMPTS; attempt++) {
                            dragon.targetX = dragon.posX + vec.xCoord * dist + (rand.nextDouble() - 0.5D) * 4D;
                            dragon.targetZ = dragon.posZ + vec.zCoord * dist + (rand.nextDouble() - 0.5D) * 4D;

                            if (MathUtil.distance(dragon.targetX - dragon.posX, dragon.targetZ - dragon.posZ) > 65D)
                                break;
                            else dist += 5D;
                        }
                    } else waitTimer = 8;
                }
            }
        } else {
            dragon.targetX = target.posX;
            dragon.targetY = target.posY + 10D;
            dragon.targetZ = target.posZ;

            double dist = MathUtil.distance(dragon.targetX - dragon.posX, dragon.targetZ - dragon.posZ);
            boolean stopShooting = false;

            if (dist < FIREBURST_APPROACH_THRESHOLD && (waitTimer <= 0 || --waitTimer <= 0)) {
                if (dist < STOP_SHOOTING_THRESHOLD) stopShooting = true;
                else if (++shootTimer > 13 - getDifficulty() * 2 - (ModCommonProxy.opMobs ? 3 : 0)) {
                    dragon.shots.createNew(ShotType.FIREBALL).setTarget(target).setRandom().shoot();
                    shootTimer = 0;

                    if (++shotAmount > 7 + rand.nextInt(6) + getDifficulty()) stopShooting = true;
                }
            }

            if (stopShooting) {
                waitTimer = FINAL_WAIT_DURATION;
                shootTimer = shotAmount = 0;
                target = null;

                if (++runCounter > 3 + Math.min(4, dragon.attacks.getViablePlayers().size())) {
                    ended = true;
                }
            }
        }
    }

    @Override
    public boolean hasEnded() {
        return ended;
    }

    @Override
    public void onTargetSetEvent(TargetSetEvent event) {
        event.newTarget = null;
    }

    @Override
    public void onTargetPositionSetEvent(TargetPositionSetEvent event) {
        if (target != null) event.cancel();
    }
}
