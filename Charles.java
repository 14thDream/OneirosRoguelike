import java.util.List;

public class Charles extends PlayerCharacter {
    public Charles() { // Todo!
        super("Charles", 15, 2, 1, 2, 4, TargetType.SINGLE, TargetType.SINGLE, false, false);
    }

    public void useSkill(List<Character> targets) {
        attack(targets.getFirst(), 2);
    }

    public void useUltimate(List<Character> targets) {
        attack(targets.getFirst(), 5);
    }
}
