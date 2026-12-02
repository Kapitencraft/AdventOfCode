package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class A2 {

    static void main(String[] args) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("assets/input2.txt"));

        String program = lines.getFirst();

        String order = "roygbv";

        int cIndex = 0;
        int sum = 0;

        int p = 0;
        while (p < program.length()) {


            int i = order.indexOf(program.charAt(p));
            int diff = i - cIndex;
            cIndex = i;
            if (diff <= 0)
                diff += 6;

            sum += diff;

            p++;
        }
        System.out.println(sum);
    }
}
