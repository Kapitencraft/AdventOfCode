package net.kapitencraft.util;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;

public record Vec2(int x, int y) {
    public static final Vec2
            NORTH = new Vec2(0, -1),
            SOUTH = new Vec2(0, 1),
            EAST = new Vec2(1, 0),
            WEST = new Vec2(-1, 0),
            NULL = new Vec2(0, 0);

    public static Vec2 getRotation(char c) {
        return rotations.get(c);
    }

    private static final Map<Character, Vec2> rotations = Map.of(
            '^', NORTH, '<', WEST, '>', EAST, 'v', SOUTH
    );

    public static Vec2 find(char[][] lines, char e) {
        for (int y = 0; y < lines.length; y++) {
            char[] line = lines[y];
            for (int x = 0; x < line.length; x++) {
                if (line[x] == e) return new Vec2(x, y);
            }
        }
        return null;
    }

    public static Collection<Vec2> allRotations() {
        return rotations.values();
    }

    public Vec2 rotateClockwise() {
        return new Vec2(-y, x);
    }

    public Vec2 subtract(Vec2 other) {
        return add(other.flip());
    }

    public Vec2 rotateCounterClockwise() {
        return new Vec2(y, -x);
    }

    public Vec2 flip() {
        return new Vec2(-x, -y);
    }

    public Vec2 add(int x, int y) {
        return new Vec2(this.x + x, this.y + y);
    }

    public Vec2 add(Vec2 other) {
        return add(other.x, other.y);
    }

    public boolean isX() {
        return x != 0;
    }

    public boolean isY() {
        return y != 0;
    }

    public boolean inBounds(int upperX, int upperY) {
        return y > 0 && y < upperY && x > 0 && x < upperX;
    }

    public boolean onField(int sizeX, int sizeY) {
        return y >= 0 && y < sizeY && x >= 0 && x < sizeX;
    }

    public boolean onField(char[][] field) {
        return onField(field[0].length, field.length);
    }

    public char pick(char[][] field) {
        return field[y][x];
    }

    public int pick(int[][] field) {
        return field[y][x];
    }

    public <T> T pickInverted(T[][] field) {
        return field[x][y];
    }

    public void set(char[][] field, char target) {
        field[y][x] = target;
    }

    public void set(int[][] field, int target) {
        field[y][x] = target;
    }

    public Vec2 scale(int factor) {
        return new Vec2(this.x * factor, this.y * factor);
    }

    public Vec2 div(int factor) {
        return new Vec2(this.x / factor, this.y / factor);
    }

    public String toShortString() {
        return "[" + this.x + "," + this.y + "]";
    }

    public static Vec2 sum(List<Vec2> list) {
        Vec2 v = Vec2.NULL;
        for (Vec2 vec2 : list) {
            v = v.add(vec2);
        }
        return v;
    }
}
