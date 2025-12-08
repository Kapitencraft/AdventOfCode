package net.kapitencraft.util;

public record LVec2(long x, long y) {

    public LVec2 rotateClockwise() {
        return new LVec2(-y, x);
    }

    public LVec2 subtract(LVec2 other) {
        return add(other.flip());
    }

    public LVec2 rotateCounterClockwise() {
        return new LVec2(y, -x);
    }

    public LVec2 flip() {
        return new LVec2(-x, -y);
    }

    public LVec2 add(long x, long y) {
        return new LVec2(this.x + x, this.y + y);
    }

    public LVec2 add(LVec2 other) {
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
}
