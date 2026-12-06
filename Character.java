import java.util.*;
import java.util.stream.Stream;

public abstract class Character {
    private static final char DAMAGE_BAR_CHARACTER = '♥';
    private static final int DAMAGE_BAR_LENGTH = 10;

    private String name;

    private int damageTaken;
    private int damageLimit;

    protected int attack;
    private int defence;

    private int speed;

    private int essenceDrop;

    private boolean isTurnSkipped;

    private HashMap<Buff, Integer> buffs;
    private Set<Buff> immunities;

    public Character(String name, int damageLimit, int attack, int defence, int speed, int essenceDrop) {
        this.name = name;

        damageTaken = 0;
        this.damageLimit = damageLimit;

        this.attack = attack;
        this.defence = defence;

        this.speed = speed;

        this.essenceDrop = essenceDrop;

        isTurnSkipped = false;

        buffs = new HashMap<>();
        immunities = new HashSet<>();
    }

    public String getName() {
        return name;
    }

    public int getDamageTaken() {
        return damageTaken;
    }

    public int getDamageLimit() {
        return damageLimit;
    }

    public void increaseAttack(int amount) {
        attack += amount;
    }

    public void decreaseAttack(int amount) {
        attack = Math.max(attack - amount, 0);
    }

    public void increaseDefence(int amount) {
        defence += amount;
    }

    public void decreaseDefence(int amount) {
        defence -= amount;
    }

    public void increaseDamageLimit(int amount) {
        damageLimit += amount;
    }

    public int getSpeed() {
        return speed;
    }

    public void increaseSpeed(int amount) {
        speed += amount;
    }

    public void decreaseSpeed(int amount) {
        speed -= amount;
    }

    public boolean isTurnSkipped() {
        return isTurnSkipped;
    }

    public void setTurnSkipped(boolean isTurnSkipped) {
        this.isTurnSkipped = isTurnSkipped;
    }

    public Stream<Buff> getBuffsByTrigger(EffectTrigger trigger) {
        return buffs.keySet().stream().filter(buff -> buff.getTrigger() == trigger);
    }

    public boolean hasBuff(Buff buff) {
        return buffs.containsKey(buff);
    }

    public int getBuffDuration(Buff buff) {
        return buffs.get(buff);
    }

    public void gainBuff(Buff buff, Integer duration) {
        if (buffs.containsKey(buff) && buffs.get(buff) == null) {
            return;
        }

        if (immunities.contains(buff)) {
            return;
        }

        if (!buffs.containsKey(buff) && buff.getTrigger() == EffectTrigger.ONCE) {
            buff.applyEffect(this);
        }

        if (duration == null) {
            buffs.put(buff, null);
        } else {
            buffs.merge(buff, duration, (currentDuration, _duration) -> currentDuration + duration);
        }
    }

    public void removeBuff(Buff buff) {
        buff.onRemove(this);
        buffs.remove(buff);
    }

    public void clearBuffs() {
        for (Buff buff : buffs.keySet()) {
            buff.onRemove(this);
        }

        buffs.clear();
    }

    public void lowerBuffsDuration() {
        List<Buff> removedBuffs = new ArrayList<>(buffs.size());

        for (Buff buff : buffs.keySet()) {
            Integer duration = buffs.get(buff);

            if (duration == null) {
                continue;
            }

            buffs.put(buff, duration - 1);

            if (buffs.get(buff) == 0) {
                removedBuffs.add(buff);
            }
        }

        for (Buff buff : removedBuffs) {
            removeBuff(buff);
        }
    }

    public void gainImmunity(Buff immunity) {
        immunities.add(immunity);
    }

    public void loseImmunity(Buff immunity) {
        immunities.remove(immunity);
    }

    private static String getDamageBar(int healthLeft) {
        StringBuilder bar = new StringBuilder(DAMAGE_BAR_LENGTH + 2);

        for (int i = 0; i < healthLeft; ++i) {
            bar.append(DAMAGE_BAR_CHARACTER);
        }

        bar.append(Main.ANSI_WHITE);

        for (int i = healthLeft; i < DAMAGE_BAR_LENGTH; ++i) {
            bar.append(DAMAGE_BAR_CHARACTER);
        }

        bar.append(Main.ANSI_RESET);
        return bar.toString();
    }

    private String getDamageFraction() {
        StringBuilder fraction = new StringBuilder(7);

        if (damageTaken <= damageLimit / 2.0) {
            fraction.append(Main.ANSI_GREEN);
        } else {
            fraction.append(Main.ANSI_RED);
        }

        fraction.append(String.format("%d / %d WOUNDS", damageTaken, damageLimit));

        fraction.append(Main.ANSI_RESET);
        return fraction.toString();
    }

    public void displayStatus() {
        int healthLeft = DAMAGE_BAR_LENGTH - DAMAGE_BAR_LENGTH * this.damageTaken / damageLimit;

        System.out.println(getStats());
        System.out.printf("%s %s%n", getDamageBar(healthLeft), getDamageFraction());

        System.out.println();
    }

    public String getStats() {
        return String.format("%s |ATK: %d| |DEF: %d| |SPD: %d|", name, attack, defence, speed);
    }

    public String getStatus() {
        int healthLeft = DAMAGE_BAR_LENGTH - DAMAGE_BAR_LENGTH * this.damageTaken / damageLimit;
        return String.format("%s: %s %s", name, getDamageBar(healthLeft), getDamageFraction());
    }

    public boolean isAlive() {
        return damageTaken < damageLimit;
    }

    public void attack(Character target) {
        attack(target, 1);
    }

    public void attack(Character target, double multiplier) {
        System.out.printf("%s attacked %s.%n", name, target.name);
        target.takeDamage((int) (attack * multiplier));

        if (!target.isAlive()) {
            Combat.actionQueue.remove(target);
            Combat.party.remove(target);
            Combat.enemies.remove(target);
            Map.gainEssence(essenceDrop);
        }
    }

    public void attackMultiple(List<Character> targets, double multiplier) {
        List<Character> deadCharacters = new ArrayList<>();

        for (Character target : new ArrayList<>(targets)) {
            target.takeDamage((int) (attack * multiplier));

            if (!target.isAlive()) {
                deadCharacters.add(target);
                Map.gainEssence(essenceDrop);
            }
        }

        for (Character deadCharacter : deadCharacters) {
            Combat.actionQueue.remove(deadCharacter);
            Combat.party.remove(deadCharacter);
            Combat.enemies.remove(deadCharacter);
        }
    }

    public void takeDamage(int amount) {
        amount = Math.max(amount - defence, 0);

        System.out.printf("%s took %d damage!%n", name, amount);
        System.out.println();

        takeDamagePure(amount);
    }

    public void takeDamagePure(int amount) {
        damageTaken = Math.min(damageTaken + amount, damageLimit);

        if (!isAlive()) {
            return;
        }

        buffs.keySet().stream()
                .filter(buffs -> buffs.getTrigger().equals(EffectTrigger.AFTER_TAKE_DAMAGE))
                .forEach(buff -> buff.applyEffect(this));

        Buff.removeBuffsToRemove(this);
    }

    public void healDamage(int amount) {
        System.out.printf("%s healed %d damage!%n", name, amount);
        System.out.println();

        damageTaken = Math.max(damageTaken - amount, 0);
    }

    public void loseAllDamageTaken() {
        damageTaken = 0;
    }

    public abstract void decideAction();
}
