package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class A1 {

    static void main() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("assets/input1.txt"));

        Map<Integer, Integer> frequency = new HashMap<>();

        for (String line : lines) {
            frequency.compute(Integer.valueOf(line), (k, v) -> v != null ? v + 1 : 1);
        }

        List<Integer> sorted = new ArrayList<>(frequency.keySet());
        sorted.sort(Comparator.comparingInt(frequency::get));
        System.out.println(sorted.getFirst());
        System.out.println(sorted.get(1));
        System.out.println(sorted.get(2));
        System.out.println(sorted.getFirst() * sorted.get(1) * sorted.get(2));
    }
}
