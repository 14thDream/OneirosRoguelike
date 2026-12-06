import java.util.List;

public class SlimeKing extends Character {
    private boolean willSplit;

    public SlimeKing() {
        super("The Slime King", 25, 2, 0, 1, 10);
        this.willSplit = true;
    }

    @Override
    public void takeDamage(int amount) {
        super.takeDamage(amount);

        if (isAlive() && willSplit) {
            System.out.println("A slime has split from the king.");

            Slime s = new Slime();
            Combat.enemies.add(s);
            Combat.waitingQueue.add(s);

            willSplit = false;
        }
    }

    public void decideAction() {
        willSplit = true;

        List<Character> targets = Combat.party.stream().filter(c -> c.hasBuff(Buff.SLIMED)).filter(c -> c.getBuffDuration(Buff.SLIMED) > 4).toList();

        if (!targets.isEmpty()) {
            int targetIndex = Main.randomInt(0, targets.size());
            Character target = targets.get(targetIndex);

            System.out.printf("The Slime King consumed %s%n", target.getName());
            System.out.println();

            attack(target, 3);
            target.gainBuff(Buff.STAGGERED, 1);
            target.gainBuff(Buff.IMMUNITY_SLIMED, 1);
            target.removeBuff(Buff.SLIMED);
        } else if (Combat.enemies.size() == 1) {
            System.out.println("Left alone, The Slime King angrily stomps the ground.");

            for (Character target : Combat.party) {
                attack(target, 2);
            }
        } else {
            System.out.println("The Slime King rained down slime.");
            System.out.println();

            for (Character target : Combat.party) {
                target.gainBuff(Buff.SLIMED, 2);
            }
        }
    }
}
