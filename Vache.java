import java.util.List;

public class Vache extends PlayerCharacter {
    public Vache() {
        super("Doctor Vache", 10, 1, 0, 3, 3, TargetType.SINGLE, TargetType.SINGLE, true, true);
    }

    public void useSkill(List<Character> targets) {
        targets.getFirst().healDamage(attack * 2);
    }

    public void useUltimate(List<Character> targets) {
        targets.getFirst().healDamage(attack * 4);
    }
}
