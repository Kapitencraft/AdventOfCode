package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class A4B {

    static void main() throws IOException {
        String line = String.join("", Files.readAllLines(Path.of("assets/input4.txt")));

        String order = "roygbv";

        int count = 0;
        a: {
            int[] positions = new int[line.length()];
            for (int i = 0; i < positions.length; i++) {
                char c = line.charAt(i);
                if (c != '?')
                    positions[i] = order.indexOf(c) + 1;
            }

            b:
            for (int i = 1; i < positions.length; i++) {
                int[] instructions = new int[i];

                for (int p = 0; p < positions.length; p++) {
                    if (positions[p] > 0) {
                        int idx = p % i; //find idx in instruction set
                        if (instructions[idx] != 0 && instructions[idx] != positions[p]) {
                            continue b; //overlapping different values, not a solution
                        }
                        instructions[idx] = positions[p];
                    }
                }
                System.out.println(line + ": " + i);
                count += i;
                break a;
            }
            System.out.println(line + " (full): " + positions.length);
            count += positions.length;
        }
        System.out.println(count);
    }
}
