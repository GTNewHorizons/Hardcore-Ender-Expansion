package chylex.hee.entity.boss;

enum AttackType {

    Poof(0, 35),
    Nausea(1, 32),
    LaserBeams(2, 104);

    private static final AttackType[] VALUES = values();
    static final int COUNT = VALUES.length;

    private final byte id, length;

    AttackType(int id, int length) {
        this.id = (byte) id;
        this.length = (byte) length;
    }

    public int getLength() {
        return length;
    }

    public static AttackType getById(int id) {
        for (AttackType attack : VALUES) {
            if (attack.id == id) return attack;
        }
        return null;
    }
}
