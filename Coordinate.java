public class Coordinate {
    public int x;
    public int y;

    public Coordinate(int upperBound) {
        x = Main.randomInt(0, upperBound);
        y = Main.randomInt(0, upperBound);
    }

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean equals(Coordinate c) {
        return x == c.x && y == c.y;
    }

    public static int getEuclidianDistance(int x, int y) {
        return (int) Math.sqrt(x * x + y * y);
    }
}
