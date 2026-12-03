package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class A3 {

    static void main() throws IOException {
        String[] lines = Files.readAllLines(Path.of("assets/input3.txt")).toArray(String[]::new);

        int count = 0;
        for (int y = 0; y < lines.length; y++) {
            String line = lines[y];
            for (int x = 0; x < line.length(); x++) {
                if (line.charAt(x) == '#') {
                    for (int xP = x + 1; xP < line.length(); xP++) {
                        if (line.charAt(xP) == '#') {
                            int diff = xP - x;
                            if (y + diff < lines.length && lines[y + diff].charAt(x) == '#' && lines[y + diff].charAt(xP) == '#') {
                                count++;
                            }
                        }
                    }
                }
            }
        }
        System.out.println(count);
    }
}
