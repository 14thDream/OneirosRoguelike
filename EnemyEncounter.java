import java.util.function.Supplier;

public class EnemyEncounter {
    private boolean isElite;
    private Supplier<Character>[] encounter;

    @SafeVarargs
    public EnemyEncounter(Supplier<Character>... enemyEncounter) {
        this.encounter = enemyEncounter;
    }

    @SafeVarargs
    public EnemyEncounter(boolean isElite, Supplier<Character>... enemyEncounter) {
        this.encounter = enemyEncounter;
        this.isElite = isElite;
    }


    public boolean isElite() {
        return isElite;
    }

    public Character[] createEncounter() {
        Character[] encounter = new Character[this.encounter.length];

        for (int i = 0; i < encounter.length; ++i) {
            encounter[i] = this.encounter[i].get();
        }

        return encounter;
    }
}
