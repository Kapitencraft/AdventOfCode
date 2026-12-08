package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class A8 {

    static void main() throws IOException, InterruptedException {
        String[] lines = Files.readAllLines(Path.of("assets/input8t1.txt")).toArray(String[]::new);

        StringBuilder seed = new StringBuilder(lines[0].substring(6));

        int start = Integer.parseInt(lines[1].substring(16));
        int width = Integer.parseInt(lines[2].substring(17));

        int n = 1;
        while (seed.length() < start + width) {
            System.out.println(seed);
            for (int i = n + n - 2; i >= n - 1; i--) {
                seed.append(seed.charAt(i));
            }

            n++;
        }
        System.out.println(seed);
        System.out.println(seed.substring(start - 1, start + width - 1));
    }
}
