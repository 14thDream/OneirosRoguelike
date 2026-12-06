import java.util.function.Supplier;

public enum Region {
    FOREST(WorldTreeBranch::new, new EnemyEncounter(SlimeKing::new), new EnemyEncounter(Slime::new), new EnemyEncounter(Wolf::new), new EnemyEncounter(Slime::new, Slime::new, Wolf::new)),
    CITY(WorldTreeBranch::new, new EnemyEncounter(SlimeKing::new), new EnemyEncounter(Slime::new)), // TODO
    ASHLAND(WorldTreeBranch::new, new EnemyEncounter(SlimeKing::new), new EnemyEncounter(Slime::new)); // TODO

    private EnemyEncounter eliteEncounter;
    private EnemyEncounter[] enemyEncounters;

    Supplier<Relic> relic;

    Region(Supplier<Relic> relic, EnemyEncounter eliteEncounter, EnemyEncounter... enemyEncounter) {
        this.eliteEncounter = eliteEncounter;
        this.enemyEncounters = enemyEncounter;

        this.relic = relic;
    }

    public EnemyEncounter getEliteEncounter() {
        return eliteEncounter;
    }

    public EnemyEncounter getEnemyEncounter() {
        return enemyEncounters[Main.randomInt(0, enemyEncounters.length)];
    }

    public Supplier<Relic> getRelic() {
        return relic;
    }
}
