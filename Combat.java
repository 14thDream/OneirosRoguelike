import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

public class Combat {
    public static List<Character> party;
    public static List<Character> enemies;

    public static PriorityQueue<Character> waitingQueue;
    public static ArrayDeque<Character> actionQueue;

    public static void fight(EnemyEncounter encounter) {
        PlayerCharacter.resetSkillPoints();

        party = new ArrayList<>(PlayerCharacter.party.stream().filter(Character::isAlive).toList());
        Combat.enemies = new ArrayList<>(List.of(encounter.createEncounter()));

        ArrayList<Character> characters = new ArrayList<>(party.size() + Combat.enemies.size());
        characters.addAll(party);
        characters.addAll(Combat.enemies);

        waitingQueue = new PriorityQueue<>((first, second) -> second.getSpeed() - first.getSpeed());
        waitingQueue.addAll(characters);

        actionQueue = new ArrayDeque<>();

        for (PlayerCharacter character : PlayerCharacter.party) {
            character.gainRelicBuffs();
        }

        while (areAlive(party) && areAlive(Combat.enemies)) {
            if (actionQueue.isEmpty()) {
                while (!waitingQueue.isEmpty()) {
                    actionQueue.add(waitingQueue.poll());
                }
            }

            Character currentCharacter = actionQueue.pop();

            currentCharacter.getBuffsByTrigger(EffectTrigger.START_OF_TURN).forEach(buff -> buff.applyEffect(currentCharacter));
            Buff.removeBuffsToRemove(currentCharacter);

            if (!currentCharacter.isTurnSkipped()) {
                currentCharacter.decideAction();
            } else {
                System.out.printf("%s lost their turn.%n", currentCharacter.getName());
                System.out.println();
                Main.waitForAction();
            }

            if (currentCharacter.isAlive()) {
                waitingQueue.add(currentCharacter);
                currentCharacter.lowerBuffsDuration();
            }
        }

        party.forEach(Character::clearBuffs);
        party.clear();

        Combat.enemies.clear();
    }

    public static boolean areAlive(List<? extends Character> characters) {
        return characters.stream().anyMatch(Character::isAlive);
    }
}