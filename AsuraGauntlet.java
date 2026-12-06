public class AsuraGauntlet extends Relic {

    public AsuraGauntlet() {
        super("Asura's Gauntlet", Buff.RETALIATION);
    }

    @Override
    public String toString() {
        return super.toString() + "The first time you take damage, deal 2 * POWER to all enemies.";
    }
}
