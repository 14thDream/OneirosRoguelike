public class WorldTreeBranch extends Relic {
    public WorldTreeBranch() {
        super("Branch from the World Tree", Buff.REGENERATION);
    }

    @Override
    public String toString() {
        return super.toString() + "Recovers one wound at the start of the turn.";
    }
}
