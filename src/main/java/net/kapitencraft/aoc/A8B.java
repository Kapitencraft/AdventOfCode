package net.kapitencraft.aoc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class A8B {
    //abcdefgacbedcgfedcagfe = dcgfedcagf

    static void main() throws IOException, InterruptedException {
        String[] lines = Files.readAllLines(Path.of("assets/input8.txt")).toArray(String[]::new);

        String seed = lines[0].substring(6);

        long start = Integer.parseInt(lines[1].substring(16)) + 100000000000000L;
        int width = Integer.parseInt(lines[2].substring(17));

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < width; i++) {
            long searchValue = start + i; //index to look for (base 1)
            //v = n * (n + 1) / 2
            //2v = n * (n + 1)
            //n^2 + n - 2v = 0
            //n = -.5 +- sqrt(.25 + 2v)
            //n = sqrt(.25 + 2v) - .5
            result.append(seed.charAt((int) findPosition(searchValue - seed.length(), seed))); //searchValue: relative positon to look for (base1)
        }
        System.out.println(result);
    }

    private static long findPosition(long searchValue, String seed) {
        long n = (long) Math.ceil(-0.5 + Math.sqrt(.25 + 2 * searchValue));
        //abcdefg a cb edc gfed cagfe
        long section = (n - 1) * n / 2;
        long relativeSearchValue = searchValue - section - 1; // the position inside the last iteration. need to find the position
        long invertedRelativeSearchValue = n - relativeSearchValue - 1;
        long originalPos = n + invertedRelativeSearchValue - 1;
        if (originalPos >= seed.length()) {
            return findPosition(originalPos + 1 - seed.length(), seed);
        }
        return originalPos;
    }
}
