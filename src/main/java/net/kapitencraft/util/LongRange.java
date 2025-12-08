package net.kapitencraft.util;

import java.util.function.Consumer;

/**
 * a simple inclusive long range
 * @param min min value
 * @param max max value
 */
public record LongRange(long min, long max) {
    public boolean intersects(LongRange other) {
        return this.min <= other.min && this.max >= other.min ||
                this.min >= other.min && this.min <= other.max;
    }

    public LongRange merge(LongRange other) {
        long min = Math.min(other.min, this.min);
        long max = Math.max(other.max, this.max);
        return new LongRange(min, max);
    }

    public static LongRange parse(String line) {
        String[] split = line.split("-");
        return new LongRange(Long.parseLong(split[0]), Long.parseLong(split[1]));
    }

    @Override
    public String toString() {
        return "LongRange{" + min + "-" + max + "}";
    }

    public boolean contains(long i) {
        return i >= this.min && i <= this.max;
    }

    public long entryCount() {
        return this.max - this.min + 1;
    }

    public void forValues(Consumer<Long> consumer) {
        for (long l = this.min; l <= this.max; l++) {
            consumer.accept(l);
        }
    }
}
