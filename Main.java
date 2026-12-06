import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_WHITE = "\u001B[37m";
    public static final String ANSI_CYAN = "\u001B[36m";

    public static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        String mainMenuString = """
                Oneiros: Tales of the Forgotten
                
                0. New Game
                1. Tutorial
                2. Exit
                """;

        int choice;
        do {
            clearConsole();
            choice = getChoice(mainMenuString, 3);

            switch (choice) {
                case 0:
                    gameLoop();
                    break;
                case 1:
                    tutorial();
                    break;
                case 2:
                    break;
            }
        } while (choice != 2);
    }

    public static void gameLoop() {
        Map map = new Map();

        Relic.reserved.clear();
        Relic.acquireRelic(Relic.generateRelic(Region.FOREST)); // TODO: Add overload for no region.

        PlayerCharacter.party.clear();
        PlayerCharacter.party.add(new Charles());
        PlayerCharacter.party.add(new Vache());

        while (true) {
            clearConsole();
            map.decideAction();

            if (!Combat.areAlive(PlayerCharacter.party)) {
                gameOverScreen();
                break;
            }

            if (Map.hasWon) {
                System.out.println("Congratulations! You beat the final boss and won the game!\n");
                waitForAction();
                break;
            }

            map.decideEliteMovement();
        }
    }

    public static void tutorial() {
        System.out.print("""
                Welcome to Oneiros!
                Press new game to start a new game.
                
                In the map, your character is represented as an arrow (^).
                Similar to most games, you can use WASD to move your character.
                Here, they are used to turn your character to their corresponding directions.
                You can press enter to move in the same direction that your character is pointing to.
                
                While moving in the map, you have a chance to encounter an enemy.
                Enter the numbers next to the options to select that option.
                Use skill points to cast skills and attack to gain skill points.
                If a battle lasts long enough, you can use your characters' ultimate to turn the tide of battle.
                
                If you see the letter 'E' in the map, they are an elite.
                Defeat them to gain relics.
                
                Press 'R' while in the map to equip and unequip relics.
                Relics boost one of your character's stats and grant them a buff at the start of battle.
                
                Survive as long as you can until you can do no more.
                Then, start over in an entirely new run where you can explore different choices.
                """);

        waitForAction();
    }

    public static void clearConsole() {
        System.out.println("\033[H\033[2J");
    }

    public static void waitForAction() {
        System.out.println("Press enter to continue...");
        input.nextLine();
    }

    public static int getInt(String prompt) {
        int x;

        while (true) {
            try {
                System.out.printf("Input %s: ", prompt);
                x = input.nextInt();
                input.nextLine();
                break;
            } catch (InputMismatchException e) {
                System.out.println();
                System.out.println("Received invalid input. Please try again.");
                System.out.println();

                input.nextLine();
            }
        }

        return x;
    }

    public static String getString(String prompt) {
        System.out.printf("Input %s: ", prompt);
        return input.nextLine();
    }

    public static int getChoice(String choices, int upperBound) {
        int choice;

        while (true) {
            System.out.println(choices);

            choice = getInt("choice");

            if (choice < upperBound) {
                break;
            } else {
                System.out.println("Choice outside of bounds. Please try again.");
                System.out.println();
            }
        }

        System.out.println();
        return choice;
    }

    public static int randomInt(int lowerBound, int upperBound) {
        return (int)(Math.random() * (upperBound - lowerBound)) + lowerBound;
    }

    public static<T> boolean contains(T[] list, T element) {
        for (T e : list) {
            if (e == null) {
                continue;
            }

            if (e.equals(element)) {
                return true;
            }
        }

        return false;
    }

    public static void gameOverScreen() {
        System.out.println("Game Over!");

        PlayerCharacter.party.clear();

        waitForAction();
    }
}