import java.util.Arrays;
import java.util.Optional;

public class Map {
    private static final int ENCOUNTER_CHANCE = 20;
    private static final int ELITE_CHANCE = 100;

    private static final int MAP_SIZE = 10;
    private static final int SCREEN_RADIUS = 2;
    private static final int DESPAWN_DISTANCE = 4;

    public static Coordinate playerPosition;
    public static Direction playerDirection = Direction.NORTH;

    public static Optional<Coordinate> elitePosition = Optional.empty();

    private Tile[][] map;
    private Coordinate[] regionCenters = new Coordinate[Region.values().length];

    private static boolean[] shopsFirstEncountered;
    private static int essenceCount;

    public static boolean hasWon;

    public Map() {
        map = new Tile[MAP_SIZE][MAP_SIZE];
        playerPosition = new Coordinate(MAP_SIZE);
        Coordinate bossPosition = new Coordinate(MAP_SIZE);

        shopsFirstEncountered = new boolean[Region.values().length];
        essenceCount = 0;

        hasWon = false;

        for (int i = 0; i < Region.values().length; ++i) {
            Coordinate c;
            do {
                c = new Coordinate(MAP_SIZE);
            } while (c.equals(playerPosition) || Main.contains(regionCenters, c));

            regionCenters[i] = c;
        }

        Arrays.sort(regionCenters,
                (a, b) -> Coordinate.getEuclidianDistance(a.x - playerPosition.x, a.y - playerPosition.y)
                        - Coordinate.getEuclidianDistance(b.x - playerPosition.x, b.y - playerPosition.y));

        Region[] regions = Region.values();

        regionFill(regions[0]);
        for (int i = 1; i < regions.length; ++i) {
            Coordinate center = regionCenters[i];
            regionFill(regions[i], center.x, center.y);
        }

        map[playerPosition.x][playerPosition.y].content = TileType.Player;
        map[bossPosition.x][bossPosition.y].content = TileType.Dungeon;

        for (Coordinate center : regionCenters) {
            map[center.x][center.y].content = TileType.Shop;
        }

    }

    private void regionFill(Region region) {;
        for (int i = 0; i < MAP_SIZE; ++i) {
            for (int j = 0; j < MAP_SIZE; ++j) {
                map[i][j] = new Tile(region, TileType.Empty);
            }
        }
    }

    private void regionFill(Region region, int x, int y) {
        boolean outOfBounds = x < 0 || x >= MAP_SIZE || y < 0 || y >= MAP_SIZE;

        if (outOfBounds) {
            return;
        }

        if (map[x][y].region.equals(region)) {
            return;
        }

        Coordinate currentRegion = regionCenters[map[x][y].region.ordinal()];
        Coordinate newRegion = regionCenters[region.ordinal()];
        if (Coordinate.getEuclidianDistance(x - currentRegion.x, y - currentRegion.y)
                <= Coordinate.getEuclidianDistance(x - newRegion.x, y - newRegion.y)) {
            return;
        }

        map[x][y].region = region;

        regionFill(region, x + 1, y);
        regionFill(region, x - 1, y);
        regionFill(region, x, y + 1);
        regionFill(region, x, y - 1);
    }

    public void render() {
        for (int y = playerPosition.y - SCREEN_RADIUS; y <= playerPosition.y + SCREEN_RADIUS; ++y) {
            for (int x = playerPosition.x - SCREEN_RADIUS; x <= playerPosition.x + SCREEN_RADIUS; ++x) {
                boolean outOfBounds = x < 0 || x >= MAP_SIZE || y < 0 || y >= MAP_SIZE;

                if (outOfBounds) {
                    System.out.print(' ');
                    continue;
                }

                switch (map[x][y].region) {
                    case FOREST -> System.out.print(Main.ANSI_GREEN);
                    case CITY -> System.out.print(Main.ANSI_WHITE);
                    case ASHLAND -> System.out.print(Main.ANSI_RED);
                }

                System.out.print(map[x][y].content.getSymbol());
                System.out.print(Main.ANSI_RESET);
            }

            System.out.println();
        }

        System.out.println();
    }

    public void spawnElite() {
        int x, y;

        if (playerDirection.getX() != 0) {
            x = playerPosition.x + playerDirection.getX() * SCREEN_RADIUS;
            y = Main.randomInt(playerPosition.y - SCREEN_RADIUS, playerPosition.y + SCREEN_RADIUS + 1);
        } else {
            x = Main.randomInt(playerPosition.x - SCREEN_RADIUS, playerPosition.x + SCREEN_RADIUS + 1);
            y = playerPosition.y + playerDirection.getY() * SCREEN_RADIUS;
        }

        boolean outOfBounds = x < 0 || x >= MAP_SIZE || y < 0 || y >= MAP_SIZE;

        if (outOfBounds || map[x][y].content != TileType.Empty) {
            return;
        }

        elitePosition = Optional.of(new Coordinate(x, y));
        map[x][y].content = TileType.Elite;
    }

    public void move(Coordinate position, Direction direction) {
        int newX = position.x + direction.getX();
        int newY = position.y + direction.getY();

        if (newX < 0 || newX >= MAP_SIZE || newY < 0 || newY >= MAP_SIZE) {
            return;
        }

        CollisionResult result = checkCollision(map[position.x][position.y].content, map[newX][newY].content);

        switch (result) {
            case Combat:
                Coordinate elitePosition;

                if (map[position.x][position.y].content.equals(TileType.Player)) {
                    elitePosition = new Coordinate(newX, newY);
                } else {
                    elitePosition = new Coordinate(position.x, position.y);
                }

                Region eliteRegion = map[elitePosition.x][elitePosition.y].region;

                Combat.fight(eliteRegion.getEliteEncounter());

                if (!Combat.areAlive(PlayerCharacter.party)) {
                    return;
                }

                removeTileContent(elitePosition.x, elitePosition.y);
                Map.elitePosition = Optional.empty();

                Relic.acquireRelic(Relic.generateRelic(eliteRegion));
                return;
            case Shop:
                openShopMenu();
                return;
            case Boss:
                Combat.fight(new EnemyEncounter(UndeadLich::new));

                if (Combat.areAlive(PlayerCharacter.party)) {
                    hasWon = true;
                }

                break;
            case None:
                break;
            case Todo:
                return;
        }

        if (!map[newX][newY].content.equals(TileType.Empty)) {
            return;
        }

        map[newX][newY].content = map[position.x][position.y].content;
        map[position.x][position.y].content = TileType.Empty;

        position.x = newX;
        position.y = newY;

        if (map[newX][newY].content.equals(TileType.Player)) {
            rollForEncounter(map[newX][newY].region);

            if (Main.randomInt(0, 101) <= ELITE_CHANCE && elitePosition.isEmpty()) {
                spawnElite();
            }
        }
    }

    public static void turn(Direction direction) {
        playerDirection = direction;
    }

    public void decidePlayerMovement(char direction) {
        Direction newDirection = Direction.valueOf(direction);

        if (newDirection.equals(playerDirection)) {
            move(playerPosition, newDirection);
        } else {
            turn(newDirection);
        }
    }

    public void rollForEncounter(Region region) {
        double roll = Math.random();

        if (roll > ENCOUNTER_CHANCE / 100.0) {
            return;
        }

        roll = Math.random();

        if (roll <= 0.5) {
            // Todo!
        } else {
            Combat.fight(region.getEnemyEncounter());
        }
    }

    public void decideAction() {
        render();

        System.out.printf("""
                _____ ____________
                | W | |C%sHARACTERS%s|
                |ASD| |  R%sELICS%s  |
                ‾‾‾‾‾ ‾‾‾‾‾‾‾‾‾‾‾‾
                
                """, Main.ANSI_WHITE, Main.ANSI_RESET, Main.ANSI_WHITE, Main.ANSI_RESET);

        String choice = Main.getString("choice").toUpperCase();

        if (choice.isBlank()) {
            move(playerPosition, playerDirection);
            return;
        }

        switch (choice.charAt(0)) {
            case 'W': case 'A': case 'S': case 'D':
                decidePlayerMovement(choice.charAt(0));
                break;
            case 'C':
                break;
            case 'R':
                PlayerCharacter.relicMenu();
                break;
            default:
                System.out.println();
                System.out.println("Choice not identified.");
        }

        System.out.println();
    }

    public void decideEliteMovement() {
        if (elitePosition.isEmpty()) {
            return;
        }

        Direction direction = Direction.values()[Main.randomInt(0, Direction.values().length)];

        int x = elitePosition.get().x;
        int y = elitePosition.get().y;

        if (Coordinate.getEuclidianDistance(x, y) - Coordinate.getEuclidianDistance(playerPosition.x, playerPosition.y) > DESPAWN_DISTANCE) {
            removeTileContent(x, y);
            elitePosition = Optional.empty();
            return;
        }

        x += direction.getX();
        y += direction.getY();

        boolean outOfBounds = x < 0 || x >= MAP_SIZE || y < 0 || y >= MAP_SIZE;
        if (outOfBounds || map[x][y].content != TileType.Empty && map[x][y].content != TileType.Player) {
            return;
        }

        if (map[elitePosition.get().x][elitePosition.get().y].region != map[x][y].region) {
            return;
        }

        move(elitePosition.get(), direction);
    }

    private void removeTileContent(int x, int y) {
        map[x][y].content = TileType.Empty;
    }

    public static CollisionResult checkCollision(TileType... tiles) {
        if (Main.contains(tiles, TileType.Empty)) {
            return CollisionResult.None;
        }

        if (Main.contains(tiles, TileType.Player) && Main.contains(tiles, TileType.Elite)) {
            return CollisionResult.Combat;
        }

        if (Main.contains(tiles, TileType.Player) && Main.contains(tiles, TileType.Shop)) {
            return CollisionResult.Shop;
        }

        if (Main.contains(tiles, TileType.Player) && Main.contains(tiles, TileType.Dungeon)) {
            return CollisionResult.Boss;
        }

        return CollisionResult.Todo;
    }

    public static void gainEssence(int amount) {
        essenceCount += amount;
    }

    private boolean payEssence(int amount) {
        if (essenceCount < amount) {
            System.out.println("You do not have enough essence!\n");
            return true;
        }

        essenceCount -= amount;
        return false;
    }

    public void openShopMenu() {
        Region region = map[playerPosition.x][playerPosition.y].region;

        if (!shopsFirstEncountered[region.ordinal()]) {
            Relic.acquireRelic(Relic.generateRelic(region));
            shopsFirstEncountered[region.ordinal()] = true;
        }

        System.out.println("Essence: " + essenceCount);
        int choice = Main.getChoice("""
                0. Back
                1. Rest
                2. Upgrade Relic
                """, 3);

        switch (choice) {
            case 0:
                break;
            case 1:
                if (payEssence(5)) {
                    return;
                }

                System.out.println("You take a well-deserved rest.\n");

                for (PlayerCharacter player : PlayerCharacter.party) {
                    player.loseAllDamageTaken();
                }

                break;
            case 2:
                Relic relic = Relic.chooseRelic(Relic.reserved);

                if (relic == null) {
                    return;
                }

                if (payEssence((int) Math.pow(relic.getLevel() + 2, 2))) {
                    return;
                }

                relic.increaseLevel(1);
                break;
        }
    }
}
