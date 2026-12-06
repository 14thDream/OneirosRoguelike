public class Slime extends Character {
    public Slime() {
        super("Slime", 4, 1, 0, 1, 1);
    }

    @Override
    public void attack(Character target) {
        super.attack(target);
        target.gainBuff(Buff.SLIMED, 1);
    }

    public void decideAction() {
        int target = Main.randomInt(0, Combat.party.size());
        attack(Combat.party.get(target));
    }
}
