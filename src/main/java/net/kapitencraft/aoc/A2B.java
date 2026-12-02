package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class A2B {

    static void main(String[] args) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("assets/input2.txt"));

        String program = lines.getFirst();

        String order = "roygbv";

        int[] counts = new int[6];

        for (int p = 0; p < program.length(); p++) {
            counts[order.indexOf(program.charAt(p))]++;
        }
        int sum = 0;
        for (int i = 0; i < counts.length; i++) {
            sum += counts[i] * 6;
            if (i < counts.length - 1) {
                counts[i + 1]--;
                sum += 5;
            }
        }

        System.out.println(sum);
    }
}
