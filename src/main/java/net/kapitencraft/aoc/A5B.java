package net.kapitencraft.aoc;

import net.kapitencraft.util.LongRange;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class A5B {

    public static void main(String[] args) throws IOException {
        File file = new File("assets/input5.txt");

        BufferedReader content = new BufferedReader(new FileReader(file));

        List<LongRange> ranges = new ArrayList<>();
        String l;
        while (!(l = content.readLine()).isEmpty()) {
            LongRange range = LongRange.parse(l);
            for (int i = 0; i < ranges.size(); i++) {
                LongRange o = ranges.get(i);
                if (o.intersects(range)) {
                    range = range.merge(o);
                    ranges.remove(i);
                    i--; //reduce list entry with size reduction
                }
            }
            ranges.add(range);
        }
        System.out.println(ranges);
        System.out.println(ranges.stream().mapToLong(LongRange::entryCount).sum());
    }
}
