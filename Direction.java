public enum Direction {
    NORTH('W', '^', 0, -1),
    WEST('A', '<', -1, 0),
    SOUTH('S', 'v', 0, 1),
    EAST('D', '>', 1, 0);

    private char letter;
    private char symbol;

    private int x;
    private int y;

    Direction(char letter, char symbol, int x, int y) {
        this.letter = letter;
        this.symbol = symbol;

        this.x = x;
        this.y = y;
    }

    public static Direction valueOf(char direction) {
        return switch (direction) {
            case 'W' -> NORTH;
            case 'A' -> WEST;
            case 'S' -> SOUTH;
            case 'D' -> EAST;
            default -> throw new IllegalStateException("Unexpected value: " + direction);
        };
    }

    public char getLetter() {
        return letter;
    }

    public char getSymbol() {
        return symbol;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
