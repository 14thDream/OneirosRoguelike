import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class Relic {
    public enum BoostedStat {
        HEALTH(5),
        ATTACK(1),
        DEFENCE(1);

        private int baseStat;

        BoostedStat(int baseStat) {
            this.baseStat = baseStat;
        }
    }

    private String name;

    private BoostedStat boostedStat;
    private int level;

    private Buff buff;

    public static List<Relic> reserved = new ArrayList<>();
    private static List<Supplier<Relic>> generalRelics;

    static {
        generalRelics = new ArrayList<>();
        generalRelics.add(FoolMask::new);
        generalRelics.add(AsuraGauntlet::new);
    }

    public Relic(String name, Buff buff) {
        this.boostedStat = BoostedStat.values()[Main.randomInt(0, BoostedStat.values().length)];
        this.level = 1;
        this.buff = buff;

        this.name = name;
    }

    public String getName() {
        return name;
    }

    public Buff getBuff() {
        return buff;
    }

    public int getLevel() {
        return level;
    }

    public void equip(PlayerCharacter user) {
        int statIncrease = level * boostedStat.baseStat;
        switch (boostedStat) {
            case HEALTH -> user.increaseDamageLimit(statIncrease);
            case ATTACK -> user.increaseAttack(statIncrease);
            case DEFENCE -> user.increaseDefence(statIncrease);
        }
    }

    public void unequip(PlayerCharacter user) {
        level *= -1;

        equip(user);

        level *= - 1;
    }

    @Override
    public String toString() {
        return String.format("%s: %s + %d. ", name, boostedStat, level * boostedStat.baseStat);
    }

    public static Relic chooseRelic(List<Relic> relics) {
        StringBuilder choices = new StringBuilder("0. Back\n");
        for (int i = 1; i <= relics.size(); ++i) {
            choices.append(String.format("%d. %s%n", i, relics.get(i - 1)));
        }

        int choice = Main.getChoice(choices.toString(), relics.size() + 1);

        if (choice == 0) {
            return null;
        } else {
            return relics.get(choice - 1);
        }
    }

    public static Relic generateRelic(Region region) {
        if (Math.random() <= 0.5) {
            int generatedRelicIndex = Main.randomInt(0, generalRelics.size());
            return generalRelics.get(generatedRelicIndex).get();
        } else {
            return region.getRelic().get();
        }
    }

    public static void acquireRelic(Relic relic) {
        System.out.printf("You received one %s.%n", relic.name);
        System.out.println();

        reserved.add(relic);
    }

    public void increaseLevel(int amount) {
        System.out.printf("%s has leveled up!%n%n", name);
        level += amount;
    }
}
