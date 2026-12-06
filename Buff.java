import java.util.LinkedList;
import java.util.Queue;

public enum Buff {
    SLIMED(EffectTrigger.ONCE),
    HOWL(EffectTrigger.ONCE),
    STAGGERED(EffectTrigger.ONCE),
    IMMUNITY_SLIMED(EffectTrigger.ONCE),
    REGENERATION(EffectTrigger.START_OF_TURN),
    MASKED_FOOL(EffectTrigger.ONCE),
    RETALIATION(EffectTrigger.AFTER_TAKE_DAMAGE),
    BLESSING_OF_DEATH(EffectTrigger.ONCE),
    DEATHLY_MARK(EffectTrigger.ONCE),
    EMPTY_SOUL(EffectTrigger.ONCE),
    SATIATED_SOUL(EffectTrigger.ONCE);

    private static Queue<Buff> buffsToRemove = new LinkedList<>();

    private EffectTrigger trigger;

    Buff(EffectTrigger trigger) {
        this.trigger = trigger;
    }

    public EffectTrigger getTrigger() {
        return trigger;
    }

    public void applyEffect(Character target) {
        switch (this) {
            case SLIMED -> target.decreaseSpeed(1);
            case HOWL -> target.increaseAttack(1);
            case STAGGERED -> target.setTurnSkipped(true);
            case IMMUNITY_SLIMED -> target.gainImmunity(SLIMED);
            case REGENERATION -> target.healDamage(1);
            case MASKED_FOOL -> {
                PlayerCharacter.addSkillPoints(2);
                addBuffToRemove(MASKED_FOOL);
            }
            case RETALIATION -> {
                target.attackMultiple(Combat.enemies, 2);
                addBuffToRemove(RETALIATION);
            }
            case BLESSING_OF_DEATH -> target.increaseAttack(10);
            case EMPTY_SOUL -> {
                target.decreaseAttack(3);
                target.decreaseDefence(3);
                target.decreaseSpeed(3);
            }
            case SATIATED_SOUL -> {
                target.increaseAttack(3);
                target.increaseDefence(3);
                target.increaseSpeed(3);
            }
        }
    }

    public void onRemove(Character target) {
        switch (this) {
            case SLIMED -> target.increaseSpeed(1);
            case HOWL -> target.decreaseAttack(1);
            case STAGGERED -> target.setTurnSkipped(false);
            case IMMUNITY_SLIMED -> target.loseImmunity(SLIMED);
            case BLESSING_OF_DEATH -> target.decreaseAttack(10);
            case EMPTY_SOUL -> {
                target.increaseAttack(3);
                target.increaseDefence(3);
                target.increaseSpeed(3);
            }
            case SATIATED_SOUL -> {
                target.decreaseAttack(3);
                target.decreaseDefence(3);
                target.decreaseSpeed(3);
            }
        }
    }

    private static void addBuffToRemove(Buff buff) {
        buffsToRemove.add(buff);
    }

    public static void removeBuffsToRemove(Character target) {
        while (!buffsToRemove.isEmpty()) {
            target.removeBuff(buffsToRemove.poll());
        }
    }
}
