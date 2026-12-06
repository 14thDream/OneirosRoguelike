public enum TileType {
    Empty,
    Player,
    Shop,
    Elite,
    Dungeon;

    public char getSymbol() {
        return switch (this) {
            case Empty -> '·';
            case Player -> Map.playerDirection.getSymbol();
            case Shop -> '$';
            case Elite -> 'E';
            case Dungeon -> 'B';
        };
    }
}
