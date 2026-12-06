import java.util.ArrayList;
import java.util.List;

public abstract class PlayerCharacter extends Character {
    public static ArrayList<PlayerCharacter> party = new ArrayList<>();

    private static final String actions = """
                0. Give Up
                1. Use Attack
                2. Use Skill
                3. Use Ultimate
                """;

    private static final char SKILL_POINT_CHARACTER = '◇';
    private static final int MAX_SKILL_POINTS = 5;

    private static final char ENERGY_CHARACTER = 'ϟ';

    private static final int RELIC_LIMIT = 2;

    private static int skillPoints = 3;
    private int skillCost;
    private TargetType skillType;

    private boolean skillTargetsAllies;
    private boolean ultTargetAllies;

    private int energy;
    private int energyCost;
    private TargetType ultimateType;

    private List<Relic> equippedRelics;

    public PlayerCharacter(String name, int damageLimit, int attack, int defence, int speed, int energyCost,
                           TargetType skillType, TargetType ultimateType, boolean skillTargetsAllies, boolean ultTargetAllies) {
        super(name, damageLimit, attack, defence, speed, 0);

        this.skillCost = 1;

        this.energy = 0;
        this.energyCost = energyCost;

        this.skillType = skillType;
        this.ultimateType = ultimateType;

        this.skillTargetsAllies = skillTargetsAllies;
        this.ultTargetAllies = ultTargetAllies;

        this.equippedRelics = new ArrayList<>(RELIC_LIMIT);
    }

    public static int getSkillPoints() {
        return skillPoints;
    }

    public static void addSkillPoints(int amount) {
        skillPoints = Math.min(skillPoints + amount, MAX_SKILL_POINTS);
    }

    public static void resetSkillPoints() {
        skillPoints = 3;
    }

    public void gainEnergy(int amount) {
        energy = Math.min(energy + amount, energyCost);
    }

    private static String getSkillPointsBar() {
        StringBuilder bar = new StringBuilder(MAX_SKILL_POINTS + 2);

        bar.append(Main.ANSI_CYAN);

        for (int i = 0; i < skillPoints; ++i) {
            bar.append(SKILL_POINT_CHARACTER);
        }

        bar.append(Main.ANSI_RESET);

        for (int i = skillPoints; i < MAX_SKILL_POINTS; ++i) {
            bar.append(SKILL_POINT_CHARACTER);
        }

        return bar.toString();
    }

    private String getEnergyBar() {
        StringBuilder bar = new StringBuilder(energyCost + 2);

        bar.append(Main.ANSI_CYAN);

        for (int i = 0; i < energy; ++i) {
            bar.append(ENERGY_CHARACTER);
        }

        bar.append(Main.ANSI_RESET);

        for (int i = energy; i < energyCost; ++i) {
            bar.append(ENERGY_CHARACTER);
        }

        return bar.toString();
    }

    private String getEnergyStatus() {
        return String.format("%s: %s", getName(), getEnergyBar());
    }

    public static PlayerCharacter chooseCharacter() {
        StringBuilder choices = new StringBuilder("0. Back\n");
        for (int i = 1; i <= party.size(); ++i) {
            choices.append(String.format("%d. %s%n", i, party.get(i - 1).getStats()));
        }

        int choice = Main.getChoice(choices.toString(), party.size() + 1);

        if (choice == 0) {
            return null;
        } else {
            return party.get(choice - 1);
        }
    }

    public Relic chooseRelic() {
        return Relic.chooseRelic(equippedRelics);
    }

    public static List<Character> decideTargets(List<Character> targets, TargetType type) {
        ArrayList<Character> chosenTargets = new ArrayList<>();

        StringBuilder targetString = new StringBuilder("0. Back\n");
        for (int i = 1; i <= targets.size(); ++i) {
            targetString.append(String.format("%d. %s%n", i, targets.get(i - 1).getStatus()));
        }

        int choice = Main.getChoice(targetString.toString(), targets.size() + 1);
        if (choice == 0) {
            return chosenTargets;
        }

        chosenTargets.add(targets.get(choice - 1));

        if (type.equals(TargetType.BLAST)) {
            if (choice - 2 >= 0 ) {
                chosenTargets.add(targets.get(choice - 2));
            }

            if (choice < targets.size()) {
                chosenTargets.add(targets.get(choice));
            }
        }

        return chosenTargets;
    }

    private static PlayerCharacter decideUltimate() {
        StringBuilder characters = new StringBuilder("0. Back\n");
        for (int i = 1; i <= party.size(); ++i) {
            characters.append(String.format("%d. %s%n", i, party.get(i - 1).getEnergyStatus()));
        }

        int choice = Main.getChoice(characters.toString(), party.size() + 1);
        if (choice == 0) {
            return null;
        }

        return party.get(choice - 1);
    }

    public void decideAction() {
        boolean shouldEndTurn;
        do {
            displayStatus();

            shouldEndTurn = true;

            int choice = Main.getChoice(String.format("%s %s%n", getSkillPointsBar(), getEnergyBar()) +
                    actions, 4);

            switch (choice) {
                case 0: //Todo
                    break;
                case 1: {
                    List<Character> targets = decideTargets(Combat.enemies, TargetType.SINGLE);
                    if (targets.isEmpty()) {
                        shouldEndTurn = false;
                    } else {
                        attack(targets.getFirst());
                        skillPoints = Math.min(skillPoints + 1, MAX_SKILL_POINTS);
                    }
                }

                    break;
                case 2: {
                    if (skillPoints - skillCost < 0) {
                        System.out.println("You cannot use that skill right now.");
                        System.out.println();
                        shouldEndTurn = false;
                        break;
                    }

                    List<Character> targets;
                    if (skillTargetsAllies) {
                        targets = decideTargets(Combat.party, skillType);
                    } else {
                        targets = decideTargets(Combat.enemies, skillType);
                    }

                    if (targets.isEmpty()) {
                        shouldEndTurn = false;
                    } else {
                        skillPoints -= skillCost;
                        useSkill(targets);
                    }
                }

                    break;
                case 3:
                    shouldEndTurn = false;
                    PlayerCharacter character = decideUltimate();

                    if (character == null) {
                        break;
                    }

                    if (character.energy != character.energyCost) {
                        System.out.printf("%s cannot use their ultimate.%n", getName());
                        System.out.println();
                        break;
                    }

                    List<Character> targets;
                    if (character.ultTargetAllies) {
                        targets = decideTargets(Combat.party, skillType);
                    } else {
                        targets = decideTargets(Combat.enemies, skillType);
                    }

                    if (!targets.isEmpty()) {
                        useUltimate(targets);
                        energy = 0;
                    }

                    if (!Combat.areAlive(Combat.enemies)) {
                        shouldEndTurn = true;
                    }

                    break;
            }

            Main.clearConsole();
        } while (!shouldEndTurn);

        gainEnergy(1);
    }

    public static void relicMenu() {
        int choice = Main.getChoice("""
                0. Back
                1. Equip Relic
                2. Unequip Relic
                """, 3);

        switch (choice) {
            case 0:
                break;
            case 1: {
                Relic chosenRelic = Relic.chooseRelic(Relic.reserved);

                if (chosenRelic == null) {
                    return;
                }

                PlayerCharacter chosenCharacter = chooseCharacter();

                if (chosenCharacter == null) {
                    return;
                }

                if (chosenCharacter.equippedRelics.size() == RELIC_LIMIT) {
                    System.out.printf("%s cannot equip any more relics.%n", chosenCharacter.getName());
                    System.out.println();
                    return;
                }

                chosenCharacter.equippedRelics.add(chosenRelic);
                chosenRelic.equip(chosenCharacter);
                Relic.reserved.remove(chosenRelic);

                break;
            }
            case 2: {
                PlayerCharacter chosenCharacter = chooseCharacter();

                if (chosenCharacter == null) {
                    return;
                }

                Relic chosenRelic = chosenCharacter.chooseRelic();

                if (chosenRelic == null) {
                    return;
                }

                chosenCharacter.equippedRelics.remove(chosenRelic);
                chosenRelic.unequip(chosenCharacter);
                Relic.reserved.add(chosenRelic);

                System.out.printf("Unequipped %s.%n", chosenRelic.getName());
                System.out.println();

                break;
            }
        }
    }

    public void gainRelicBuffs() {
        for (Relic relic : equippedRelics) {
            gainBuff(relic.getBuff(), null);
        }
    }

    public abstract void useSkill(List<Character> targets);
    public abstract void useUltimate(List<Character> targets);
}
