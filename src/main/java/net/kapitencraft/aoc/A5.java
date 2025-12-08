package net.kapitencraft.aoc;

import net.kapitencraft.util.LongRange;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class A5 {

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

        long fresh = 0;
        while ((l = content.readLine()) != null) {
            long id = Integer.parseInt(l);
            for (LongRange range : ranges) {
                if (range.contains(id)) {
                    fresh++;
                    break;
                }
            }
        }
        System.out.println(fresh);
    }
}
