public class FoolMask extends Relic {
    public FoolMask() {
        super("A Fool's Mask", Buff.MASKED_FOOL);
    }

    @Override
    public String toString() {
        return super.toString() + "Gains two skill points at the start of battle.";
    }
}
