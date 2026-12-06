import java.util.List;

public class Wolf extends Character {
    public Wolf() {
        super("Wolf", 5, 2, 0, 3, 2);
    }

    @Override
    public void attack(Character target) {
        int damageBonus = Math.max(getSpeed() - target.getSpeed(), 0);

        attack += damageBonus;

        super.attack(target);

        attack -= damageBonus;
    }

    public void decideAction() {
        if (!hasBuff(Buff.HOWL) && Combat.enemies.size() >= 3) {
            System.out.println("You hear the sounds of a wolf's howl.");
            System.out.println();

            for (Character enemy : Combat.enemies) {
                System.out.printf("%s's attack increased by 1.%n", enemy.getName());
                enemy.gainBuff(Buff.HOWL, 2);
            }

            System.out.println();
            return;
        }

        List<Character> targets = Combat.party.stream()
                .filter(c -> getSpeed() > c.getSpeed()).toList();
        if (targets.isEmpty()) {
            targets = Combat.party;
        }

        int target = Main.randomInt(0, targets.size());
        attack(Combat.party.get(target));
    }
}
