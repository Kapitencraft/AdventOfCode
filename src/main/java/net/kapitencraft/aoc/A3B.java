package net.kapitencraft.aoc;

import net.kapitencraft.util.Pair;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

public class A3B {

    public static void main(String[] args) throws IOException {
        File file = new File("assets/input3.txt");

        Stream<String> content = new BufferedReader(new FileReader(file)).lines();
        List<String> split = content.toList();
        long v = 0;
        for (String s : split) {
            int length = s.length();
            int sI = 0;
            long e = 0;
            for (int i = 0; i < 12; i++) {
                Pair<Integer, Integer> p = getNumber(sI, length - (11 - i), s);
                e *= 10;
                e += p.right();
                sI = p.left() + 1;
            }
            v += e;
        }
        System.out.println(v);
    }

    private static Pair<Integer, Integer> getNumber(int min, int max, String s) {
        int c = s.charAt(min);
        int idx = min;
        for (int i = min + 1; i < max; i++) {
            if (c < s.charAt(i)) {
                c = s.charAt(i);
                idx = i;
            }
        }
        return Pair.of(idx, c - 48);
    }
}
