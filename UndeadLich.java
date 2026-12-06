public class UndeadLich extends Character {
    public UndeadLich() {
        super("Mors, Lich of Death", 100, 10, 1, 5, 100);
    }


    public void decideAction() {
        if (Main.randomInt(0, 101) >= getDamageTaken() * 1000 / getDamageLimit()) {
            System.out.println("Mors laughs maniacally at you!\n");
            return;
        }

        if (!hasBuff(Buff.BLESSING_OF_DEATH) && Main.randomInt(0, 3) == 0) {
            System.out.println("Streams of souls from all over the land flows into Mors' own.");
            System.out.println("He is emitting a vile aura of death!\n");

            gainBuff(Buff.BLESSING_OF_DEATH, 3);
            return;
        }

        int targetIndex = Main.randomInt(0, Combat.party.size());
        Character target = Combat.party.get(targetIndex);

        if (target.getDamageTaken() * 100 / getDamageLimit() < 50 && Main.randomInt(0, 2) == 0) {
            if (target.hasBuff(Buff.DEATHLY_MARK)) {
                System.out.printf("%s falls to the ground, lifelessly!%n%n", target.getName());
                takeDamagePure(getDamageLimit());
            } else {
                System.out.printf("Mors marks %s with death!%n%n", target.getName());
                target.gainBuff(Buff.DEATHLY_MARK, null);
            }

            return;
        }

        if (getDamageTaken() * 100 / getDamageLimit() > 0 && Main.randomInt(0, 2) == 0) {
            System.out.printf("%s is losing their soul!%n", target.getName());

            attack(target);
            healDamage(attack / 2);

            System.out.printf("Mors is strengthened as %s is weakened.%n%n", target.getName());
            gainBuff(Buff.SATIATED_SOUL, 3);
            target.gainBuff(Buff.EMPTY_SOUL, 3);
            return;
        }

        attack(target);
    }
}
